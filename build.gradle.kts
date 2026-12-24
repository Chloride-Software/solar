plugins {
    id("com.gradleup.shadow") version "9.6.1" apply false
    id("io.freefair.lombok") version "9.8.3" apply false
}

subprojects {
    apply(plugin = "java-library")
    apply(plugin = "io.freefair.lombok")

    group = "top.solar"
    version = "4.0.3"

    repositories {
        mavenCentral()

        maven("https://jitpack.io")
        maven("https://repo.aikar.co/content/groups/aikar/")
        maven("https://nexus.funkemunky.cc/content/repositories/releases/")
        maven("https://repo.codemc.io/repository/maven-releases/")
    }

    configure<JavaPluginExtension> {
        toolchain {
            languageVersion = JavaLanguageVersion.of(21)
        }
    }

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
    }

    dependencies {
        "compileOnly"("org.github.spigot:1.8.8:1.8.8")
    }
}
