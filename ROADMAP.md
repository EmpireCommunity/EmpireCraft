# Roadmap de Desenvolvimento e Compatibilidade (Minecraft)

Checklist de desenvolvimento e suporte filtrado pela **compatibilidade real** de cada plataforma, incluindo as **versões dos loaders/servidores** (focando nas mais recentes e mais estáveis).

O EmpireCraft é **um único arquivo `.jar`** para tudo o que está nesta página. Dentro dele vão o código compartilhado e o
código de cada plataforma; ao iniciar, ele identifica o loader e a versão e executa só o código certo.

**Como usar:** a ordem é A, depois B, depois C. Marque uma caixa no mesmo PR que a conclui. O que cada funcionalidade faz
está em [docs/features.md](docs/features.md); o que cada plataforma consegue fazer, em [docs/platforms.md](docs/platforms.md).

---

## Etapas

### A. Compartilhado por todos
> O núcleo, em Java 8 e sem nenhuma classe do Minecraft, usado por todas as plataformas. Nesta etapa cada adaptador faz só
> o mínimo para provar que o núcleo inicia ali.
* [ ] **A1** Projeto que compila: núcleo, um módulo por adaptador, testes e CI
* [ ] **A2** Junção de tudo em um único `.jar`, sem ferramenta que coloque código de outra licença dentro dele
* [ ] **A3** Detecção de loader, servidor e versão, com uma única inicialização, inclusive em servidor híbrido
* [ ] **A4** Prova de que o mesmo `.jar` inicia em uma plataforma de cada família, da mais antiga à mais nova
* [ ] **A5** Configuração, idiomas (pt-BR e inglês) e log sem dado sensível
* [ ] **A6** Ciclo de vida: iniciar, parar, tarefas fora da thread principal do jogo
* [ ] **A7** Conexão com o bot: fila, reconexão e espera, contra uma interface e um bot falso
* [ ] **A8** EmpireLink v1: mensagens, erros, limites e retomada, com os exemplos do contrato
* [ ] **A9** Login, código de vínculo, whitelist, entregas e comandos: as regras, sem nada do Minecraft

### B. Compartilhado por família ou por faixa de versões
> Código que serve a várias plataformas parecidas. Só existe quando duas ou mais o usam.
* [ ] **Mods**: Forge, NeoForge, Fabric e Quilt (Quilt usa o código do Fabric)
* [ ] **Plugins**: Spigot, Paper, Purpur, Pufferfish e Folia
* [ ] **Proxies**: Velocity e BungeeCord
* [ ] **Híbridos**: Arclight, Youer e Mohist, que leem o `.jar` como mod em `mods` e como plugin em `plugins`
* [ ] **Mod no cliente**: chave do dispositivo e login automático
* [ ] **Faixas de versão**: o que muda junto entre versões do Minecraft (segurar o jogador antes do mundo, janelas do jogo, transferência entre servidores)

### C. Uma versão de cada vez
> O desenvolvedor escolhe por qual versão começar e a ordem das próximas. Uma caixa das listas abaixo só é marcada quando
> o `.jar` publicado inicia naquela versão no CI e as funcionalidades que a plataforma permite passam nos testes de aceite.

---

## Modloaders

### Fabric
> **Versão do Loader:** `0.20.1` (Estável mais recente) | **API:** Fabric API correspondente à versão do jogo
* [ ] **26.4.1** *(Mais recente)*
* [ ] **26.4**
* [ ] **26.3** *(Estável 26.x)*
* [ ] **26.2**
* [ ] **26.1.2**
* [ ] **1.21.11** *(Final da série 1.21)*
* [ ] **1.21.4**
* [ ] **1.21.1** *(Mais popular / Estável)*
* [ ] **1.20.4**
* [ ] **1.20.1** *(Estável legado)*
* [ ] **1.16.5** *(Legado popular)*

### NeoForge
> **Nota:** A numeração do NeoForge acompanha a versão do Minecraft. Suporte oficial a partir da `1.20.2` (1.20.1 é fork legado).
* [ ] **26.4.1** — Loader `26.4.1.12-beta` *(Mais recente)*
* [ ] **26.4** — Loader `26.4.0.34-beta`
* [ ] **26.3** — Loader `26.3.0.122` *(Estável 26.x)*
* [ ] **26.2** — Loader `26.2.x`
* [ ] **26.1.2** — Loader `26.1.2.x`
* [ ] **1.21.11** — Loader `21.11.x`
* [ ] **1.21.4** — Loader `21.4.x`
* [ ] **1.21.1** — Loader `21.1.x` *(Mais popular / Estável)*
* [ ] **1.20.6** — Loader `20.6.x`
* [ ] **1.20.4** — Loader `20.4.x` *(Estável 1.20.x)*

### Forge
> **Nota:** Foco principal em versões estáveis e legadas.
* [ ] **26.4.1 / 26.4** — Loader `68.0.x` / `67.0.x` *(Mais recente, ainda sem versão recomendada)*
* [ ] **26.3** — Loader `66.1.x`
* [ ] **1.21.11** — Loader `61.2.x`
* [ ] **1.21.1** — Loader `52.x`
* [ ] **1.20.1** — Loader `47.4.x` *(Mais popular / Estável)*
* [ ] **1.16.5** — Loader `36.2.42` *(Legado estável)*
* [ ] **1.12.2** — Loader `14.23.5.2860` *(Legado estável)*
* [ ] **1.7.10** — Loader `10.13.4.1614` *(Legado clássico)*

### Quilt
> **Versão do Loader:** `Quilt Loader` (Beta contínuo; QSL descontinuado — foco em compatibilidade com mods Fabric).
* [ ] **26.3** *(Mais recente suportada)*
* [ ] **26.2**
* [ ] **26.1.2**
* [ ] **1.21.11**
* [ ] **1.21.1** *(Mais estável)*
* [ ] **1.20.4**
* [ ] **1.20.1**

---

## Servidores de Plugins

### Paper
> **Padrão da indústria.** Builds numeradas por versão do Minecraft.
* [ ] **26.4.1** *(Mais recente)*
* [ ] **26.3** *(Estável 26.x)*
* [ ] **26.2**
* [ ] **26.1.2**
* [ ] **1.21.11**
* [ ] **1.21.4**
* [ ] **1.21.1** *(Estável popular)*
* [ ] **1.20.6**
* [ ] **1.20.4**
* [ ] **1.20.1**
* [ ] **1.16.5**
* [ ] **1.12.2**

### Purpur
> **Fork do Paper.** Suporte a partir da `1.14.1`.
* [ ] **26.4.1** *(Mais recente)*
* [ ] **26.3** *(Estável 26.x)*
* [ ] **26.2**
* [ ] **26.1.2**
* [ ] **1.21.11**
* [ ] **1.21.4**
* [ ] **1.21.1** *(Estável popular)*
* [ ] **1.20.6**
* [ ] **1.20.4**
* [ ] **1.20.1**
* [ ] **1.16.5**

### Spigot
> **Base clássica.** Compilado via BuildTools.
* [ ] **26.4.1** *(Mais recente)*
* [ ] **26.3** *(Estável)*
* [ ] **1.21.11**
* [ ] **1.21.1**
* [ ] **1.20.6**
* [ ] **1.20.1**
* [ ] **1.16.5**
* [ ] **1.12.2**

### Pufferfish
> **Fork de performance do Paper.** *Nota: Atualmente sem suporte à série 26.x (suporte vai até `1.21.10`).*
> Hoje há versão para baixar da `1.21.10` e da `1.20.4`; não há da `1.21.7`, `1.21.4`, `1.21.1` e `1.20.1`.
* [ ] **1.21.10** *(Mais recente suportada)*
* [ ] **1.21.7**
* [ ] **1.21.4**
* [ ] **1.21.1** *(Mais estável)*
* [ ] **1.20.4**
* [ ] **1.20.1**

### Folia
> **Multithreading por região (PaperMC).** *Nota: Suporte apenas para versões modernas selecionadas (canal Alpha/Beta).*
* [ ] **26.3** *(Estável 26.x)*
* [ ] **26.2** — Build `26.2-beta` *(Sem suporte ativo)*
* [ ] **26.1.2** *(Sem suporte ativo)*
* [ ] **1.21.11** *(Sem suporte ativo)*
* [ ] **1.21.4**
* [ ] **1.20.6**

---

## Servidores Híbridos (Mods + Plugins)

### Arclight
> **Suporta Forge, NeoForge e Fabric + Bukkit/Spigot/Paper API.** *Versão atual: `FeudalKings / 1.0.x`.*
* [ ] **26.3** *(Ainda sem versão publicada; há prévias para a 26.4.1 e a 26.1.2)*
* [ ] **26.1.2** *(Suporte Paper API)*
* [ ] **1.21.11**
* [ ] **1.21.1** *(Estável popular)*
* [ ] **1.20.4** — *Arclight Whisper*
* [ ] **1.20.1** — *Arclight Trials* *(Muito estável)*
* [ ] **1.16.5**

### Youer (MohistMC)
> **Sucessor do Mohist para NeoForge + Paper/Purpur API.** *Exclusivo para `1.21+`.*
* [ ] **1.21.1** — Base `NeoForge 21.1.269` *(Versão principal ativa)*

### Mohist
> **Forge + Bukkit/Spigot.** *Nota: Não suporta `1.21+` (substituído pelo Youer nessas versões).*
* [ ] **1.20.2** *(Mais recente suportada)*
* [ ] **1.20.1** *(Mais estável)*
* [ ] **1.16.5**
* [ ] **1.12.2**
* [ ] **1.7.10**

---

## Proxies (Rede de Servidores)

> **Nota:** Proxies não exigem builds separadas para cada versão do Minecraft. Uma única versão do proxy gerencia conexões de múltiplas versões do jogo simultaneamente.

### Velocity
* [ ] **Velocity `4.4.2`** *(Mais recente / Estável — suporta clientes da `1.7.2` até `26.4.1`)*

### BungeeCord
* [ ] **BungeeCord `Latest Build`** *(Rolling release — suporta clientes da `1.8` até `26.4.1`)*
