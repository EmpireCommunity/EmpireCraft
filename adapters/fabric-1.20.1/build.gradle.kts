dependencies { "implementation"(project(":core")) }

tasks.named<JavaCompile>("compileJava") { options.release = 17 }
