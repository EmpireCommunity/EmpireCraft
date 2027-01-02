#!/usr/bin/env python3
"""Starts real servers with the built files, checks the line of EmpireCraft and stops them.

Running this accepts the Minecraft EULA (https://aka.ms/MinecraftEULA) for the test servers it creates.

    python3 testing/servers.py NAME...      # or: --java 17, or --list

Needs Python 3.10+ and a JDK for each Java in JAVA17_HOME (or JAVA_HOME_17_X64), and so on.
"""

import argparse
import hashlib
import json
import os
import queue
import re
import shutil
import subprocess
import sys
import threading
import time
import urllib.request
from dataclasses import dataclass
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PINNED = json.loads((ROOT / "testing/downloads.json").read_text())
CACHE = Path(os.environ.get("EMPIRECRAFT_TESTING", Path.home() / ".cache/empirecraft-testing"))
QUILT_LOADER = "0.30.2"


@dataclass(frozen=True)
class Target:
    java: int
    server: str  # how the server is made: jar, forge, quilt, buildtools, velocity or bungee
    download: str
    folders: tuple  # where the file goes: mods, plugins or both
    platform: str  # the platform named in the line of EmpireCraft
    minecraft: str  # empty on a proxy
    adapter: str = ""  # the adapter named in that line; empty when the file cannot start there
    hybrid: str = ""
    file: int = 0  # the java of the file, when it is not the one the server runs on
    refused_plugin: bool = False  # a known problem: the server refuses the copy in plugins with an error

    @property
    def jar_java(self):
        return self.file or self.java

    @property
    def rolling(self):
        """Made from a download that its publisher replaces with each new build, so its pin goes stale."""
        return self.download in ("bungeecord", "buildtools")


def mod(java, server, download, platform, minecraft, **other):
    other.setdefault("adapter", f"{platform.lower().replace('quilt', 'fabric')} {minecraft}")
    return Target(java, server, download, ("mods",), platform, minecraft, **other)


def plugin(java, server, download, platform, minecraft, adapter):
    return Target(java, server, download, ("plugins",), platform, minecraft, adapter)


def arclight(folders, platform, adapter, **known):
    return Target(17, "jar", "arclight-1.20.1", folders, platform, "1.20.1", adapter, "Arclight", **known)


def bungee(java):
    return plugin(java, "bungee", "bungeecord", "BungeeCord", "", "bungeecord 26")


# Every server of box A4 of the roadmap (issue #9).
TARGETS = {
    # Java 17
    "forge-1.20.1": mod(17, "forge", "forge-1.20.1", "Forge", "1.20.1"),
    "fabric-1.20.1": mod(17, "jar", "fabric-1.20.1", "Fabric", "1.20.1"),
    "paper-1.20.1": plugin(17, "jar", "paper-1.20.1", "Paper", "1.20.1", "paper 1.20.1"),
    "arclight-mods": arclight(("mods",), "Forge", "forge 1.20.1"),
    "arclight-plugins": arclight(("plugins",), "Arclight", "spigot 1.20.1"),
    "arclight-both": arclight(("mods", "plugins"), "Forge", "forge 1.20.1", refused_plugin=True),
    "bungeecord-java17": bungee(17),
    # Java 21
    "neoforge-1.21.1": mod(21, "forge", "neoforge-1.21.1", "NeoForge", "1.21.1"),
    "fabric-1.21.1": mod(21, "jar", "fabric-1.21.1", "Fabric", "1.21.1"),
    "quilt-1.21.1": mod(21, "quilt", "quilt-installer", "Quilt", "1.21.1"),
    "paper-1.21.11": plugin(21, "jar", "paper-1.21.11", "Paper", "1.21.11", "paper 1.21.11"),
    "spigot-1.21.11": plugin(21, "buildtools", "buildtools", "CraftBukkit", "1.21.11", "spigot 1.21.11"),
    "folia-1.21.11": plugin(21, "jar", "folia-1.21.11", "Folia", "1.21.11", "folia 1.21.11"),
    "bungeecord-java21": bungee(21),
    # Java 25
    "neoforge-26.3": mod(25, "forge", "neoforge-26.3", "NeoForge", "26.3"),
    "forge-26.3": mod(25, "forge", "forge-26.3", "Forge", "26.3"),
    "fabric-26.4.1": mod(25, "jar", "fabric-26.4.1", "Fabric", "26.4.1"),
    "paper-26.4.1": plugin(25, "jar", "paper-26.4.1", "Paper", "26.4.1", "paper 26.4.1"),
    "velocity-4": plugin(25, "velocity", "velocity-4.4.2", "Velocity", "", "velocity 4"),
    "bungeecord-java25": bungee(25),
    # A file made for a newer Java than the server runs on: it warns, and the server goes on.
    "fabric-1.20.1-java25-file": mod(17, "jar", "fabric-1.20.1", "Fabric", "1.20.1", adapter="", file=25),
    "neoforge-1.21.1-java25-file": mod(21, "forge", "neoforge-1.21.1", "NeoForge", "1.21.1", adapter="", file=25),
}

# What each kind of platform writes when it is asked to stop.
STOPPING = {"velocity": "Shutting down the proxy", "bungee": "Closing listener"}


def java_home(version):
    for name in (f"JAVA{version}_HOME", f"JAVA_HOME_{version}_X64"):
        if os.environ.get(name):
            return Path(os.environ[name])
    sys.exit(f"set JAVA{version}_HOME to a JDK {version}")


def sha256(data):
    return hashlib.sha256(data).hexdigest()


def fetch(name):
    """The pinned download of this name; nothing with another checksum is ever used."""
    pinned = PINNED[name]
    path = CACHE / "downloads" / pinned["sha256"]
    if path.exists() and sha256(path.read_bytes()) == pinned["sha256"]:
        return path
    path.parent.mkdir(parents=True, exist_ok=True)
    request = urllib.request.Request(pinned["url"], headers={"User-Agent": "empirecraft-testing"})
    with urllib.request.urlopen(request, timeout=300) as response:
        data = response.read()
    if sha256(data) != pinned["sha256"]:
        sys.exit(f"{name}: {pinned['url']} has sha256 {sha256(data)}, not the pinned one")
    part = path.with_suffix(".part")
    part.write_bytes(data)
    part.replace(path)
    return path


def environment(java):
    """What third-party code is given: nothing else of this machine's environment, which may hold tokens."""
    home = Path(java).parent.parent
    kept = {name: os.environ[name] for name in ("HOME", "LANG", "TMPDIR") if name in os.environ}
    return {**kept, "JAVA_HOME": str(home), "PATH": f"{home / 'bin'}{os.pathsep}{os.environ['PATH']}"}


def build_spigot(build_tools, java, revision="1.21.11"):
    """Spigot publishes no server file: BuildTools makes it on this machine, once."""
    folder = CACHE / "buildtools"
    built = folder / f"spigot-{revision}.jar"
    if not built.exists():
        folder.mkdir(parents=True, exist_ok=True)
        shutil.copy(build_tools, folder / "BuildTools.jar")
        with (folder / "build.log").open("w") as log:
            subprocess.run([java, "-jar", "BuildTools.jar", "--rev", revision], cwd=folder, env=environment(java),
                           check=True, stdout=log, stderr=subprocess.STDOUT, timeout=1800)
    return built


def prepare(target, home, java):
    """Makes the server in its folder and returns the command that starts it."""
    home.mkdir(parents=True)
    (home / "eula.txt").write_text("eula=true\n")
    (home / "server.properties").write_text(
        "online-mode=false\nserver-ip=127.0.0.1\nserver-port=0\nlevel-type=minecraft\\:flat\n"
        "view-distance=2\nsimulation-distance=2\nmax-players=1\n"
    )
    download = fetch(target.download)
    if target.server == "buildtools":
        download = build_spigot(download, java)
    memory = ["-Xmx2G"]
    if target.server == "forge":
        shutil.copy(download, home / "installer.jar")
        subprocess.run([java, "-jar", "installer.jar", "--installServer"], cwd=home, check=True, env=environment(java),
                       stdout=subprocess.DEVNULL, timeout=900)
        (home / "user_jvm_args.txt").write_text("-Xmx2G\n")
        args = next(home.glob("libraries/net/*/*/*/unix_args.txt"))
        return [java, "@user_jvm_args.txt", f"@{args.relative_to(home)}", "nogui"]
    if target.server == "quilt":
        minecraft = target.minecraft
        shutil.copy(download, home / "installer.jar")
        subprocess.run([java, "-jar", "installer.jar", "install", "server", minecraft, QUILT_LOADER,
                        "--download-server", "--install-dir=."], cwd=home, check=True, env=environment(java),
                       stdout=subprocess.DEVNULL, timeout=900)
        return [java, *memory, "-jar", "quilt-server-launch.jar", "nogui"]
    shutil.copy(download, home / "server.jar")
    if target.server == "velocity":
        (home / "velocity.toml").write_text('config-version = "2.7"\nbind = "127.0.0.1:0"\nonline-mode = false\n')
        return [java, *memory, "-jar", "server.jar"]
    if target.server == "bungee":
        (home / "config.yml").write_text("online_mode: false\nlisteners:\n- host: 127.0.0.1:25599\n")
        return [java, *memory, "-jar", "server.jar"]
    return [java, *memory, "-jar", "server.jar", "nogui"]


def start_and_stop(command, home, ready, stop, timeout=420):
    """Runs the server until it is ready, asks it to stop and returns its lines and exit code."""
    process = subprocess.Popen(command, cwd=home, stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                               stderr=subprocess.STDOUT, text=True, errors="replace", env=environment(command[0]))
    lines, incoming = [], queue.Queue()
    reader = threading.Thread(target=lambda: [incoming.put(line) for line in process.stdout] and None, daemon=True)
    reader.start()
    deadline, asked = time.monotonic() + timeout, False
    log = (home / "test.log").open("w")
    while time.monotonic() < deadline and (reader.is_alive() or not incoming.empty()):
        try:
            line = re.sub(r"\x1b\[[0-9;]*m", "", incoming.get(timeout=0.5)).rstrip()
        except queue.Empty:
            continue
        lines.append(line)
        log.write(line + "\n")
        log.flush()
        if not asked and re.search(ready, line):
            process.stdin.write(stop + "\n")
            process.stdin.flush()
            asked = True
    try:
        code = process.wait(timeout=max(1.0, deadline - time.monotonic()))
    except subprocess.TimeoutExpired:
        process.kill()
        code = "killed after the time limit"
    log.close()
    return lines, asked, code


def check(target, version, lines, ready_seen, code, crashes=()):
    """Everything wrong with what the server said and how it ended."""
    problems = []
    if not ready_seen:
        problems.append("the server did not become ready")
    if code != 0:
        problems.append(f"exit code {code}")
    stopping = STOPPING.get(target.server, r"Stopping (the )?server")
    if not any(re.search(stopping, line) for line in lines):
        problems.append(f"the server did not say that it was stopping ({stopping})")
    if crashes or any(re.search(r"Encountered an unexpected exception|Crash Report", line) for line in lines):
        problems.append("the server crashed")

    ours = [line for line in lines if "empirecraft" in line.lower()]
    if target.refused_plugin:
        # Only the lines of the known refusal are let through. Fails when the server stops refusing the copy.
        known = [line for line in ours if "Could not load 'plugins/empirecraft" in line
                 or "at org.empirecommunity.empirecraft.family.bukkit.BukkitEntry.<init>" in line]
        if not known or not any("requires org.bukkit.plugin.java.PluginClassLoader" in line for line in lines):
            problems.append("the copy in plugins was not refused as it is known to be")
        ours = [line for line in ours if line not in known]

    started = [line for line in ours if f"EmpireCraft {version} on " in line]
    warned = [line for line in ours if "EmpireCraft did not start" in line]
    if target.adapter:
        hybrid = re.escape(f" (hybrid: {target.hybrid})") if target.hybrid else ""
        minecraft = re.escape(f", Minecraft {target.minecraft}") if target.minecraft else ""
        expected = (re.escape(f"EmpireCraft {version} on {target.platform} ") + r"(?:(?!\(hybrid:|Minecraft ).)+"
                    + hybrid + minecraft + re.escape(f", Java {target.java}: adapter {target.adapter}") + "$")
        if len(started) != 1 or not re.search(expected, started[0]):
            problems.append(f"expected one line matching: {expected}")
            problems += started
    elif started or len(warned) != 1:
        problems.append("expected only the warning that this file did not start")
    copies = 0 if target.refused_plugin else len(target.folders) - 1
    again = [line for line in ours if "is already started here" in line]
    if len(again) != copies:
        problems.append(f"{len(again)} 'already started' lines, expected {copies}")
    problems += [line for line in ours if re.search(r"at org\.empirecommunity\.|does not support|could not start"
                 r"|Exception|Error\b|\bERROR\b|\bSEVERE\b", line) and not (not target.adapter and line in warned)]
    if target.adapter:
        problems += warned
    return problems


def run(name, version):
    target = TARGETS[name]
    jar = ROOT / f"bundle/build/libs/empirecraft-{version}-java{target.jar_java}.jar"
    if not jar.exists():
        sys.exit(f"{jar} is missing: run ./gradlew build first")
    home = CACHE / "servers" / name
    shutil.rmtree(home, ignore_errors=True)
    command = prepare(target, home, str(java_home(target.java) / "bin/java"))
    for folder in target.folders:
        (home / folder).mkdir(exist_ok=True)
        shutil.copy(jar, home / folder / jar.name)

    proxy = target.server in ("velocity", "bungee")
    ready = r"Listening on " if target.server == "bungee" else r"Done \("
    stop = "end" if proxy else "stop"
    lines, ready_seen, code = start_and_stop(command, home, ready, stop)

    crashes = list((home / "crash-reports").glob("*"))
    problems = check(target, version, lines, ready_seen, code, crashes)
    ours = [line for line in lines if "empirecraft" in line.lower()]
    started = [line for line in ours if f"EmpireCraft {version} on " in line]
    again = [line for line in ours if "is already started here" in line]

    known = " (known problem: the server refuses the copy in plugins)" if target.refused_plugin else ""
    print(f"{'FAIL' if problems else 'ok  '} {name}{known}")
    for line in started + again + ([] if target.adapter else [l for l in ours if "did not start" in l]):
        print("     " + line)
    for problem in problems:
        print("     ! " + problem)
    if problems:
        print(f"     log: {home / 'test.log'}")
        for line in (ours or lines)[-15:]:
            print("     | " + line[:300])
    return not problems


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("names", nargs="*")
    parser.add_argument("--java", type=int, help="every target that runs on this Java")
    parser.add_argument("--rolling", action=argparse.BooleanOptionalAction,
                        help="with --java: only the targets whose pin goes stale, or none of them")
    parser.add_argument("--fetch", nargs=2, metavar=("DOWNLOAD", "PATH"), help="copy one pinned download to PATH")
    parser.add_argument("--list", action="store_true")
    options = parser.parse_args()
    if options.list:
        print("\n".join(f"{name} (Java {target.java})" for name, target in TARGETS.items()))
        return
    if options.fetch:
        shutil.copy(fetch(options.fetch[0]), options.fetch[1])
        return
    names = options.names or [name for name, target in TARGETS.items() if target.java == options.java
                              and options.rolling in (None, target.rolling)]
    if not names:
        sys.exit("no target: name some, or use --java with a Java that has them (--list)")
    version = re.search(r"^version=(.+)$", (ROOT / "gradle.properties").read_text(), re.M).group(1)
    results = [run(name, version) for name in names]
    sys.exit(0 if all(results) else 1)


if __name__ == "__main__":
    main()
