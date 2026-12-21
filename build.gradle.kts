plugins {
    java
    id("com.gradleup.shadow") version "9.6.1"
    id("io.freefair.lombok") version "9.8.3"
}

group = "top.solar"
version = "4.0.3"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

repositories {
    mavenCentral()

    maven("https://jitpack.io")
    maven("https://repo.aikar.co/content/groups/aikar/")
    maven("https://nexus.funkemunky.cc/content/repositories/releases/")
    maven("https://repo.codemc.io/repository/maven-releases/")
}

dependencies {
    compileOnly("org.github.spigot:1.8.8:1.8.8")

    implementation("com.github.retrooper:packetevents-spigot:2.14.0")
    implementation("co.aikar:acf-paper:0.5.1-SNAPSHOT")
    implementation("org.bstats:bstats-bukkit:3.1.0")
}

tasks.shadowJar {
    archiveFileName = "Solar.jar"

    minimize {
        exclude(dependency("com.github.retrooper:.*:.*"))
        exclude(dependency("io.github.retrooper:.*:.*"))
        exclude(dependency("net.kyori:.*:.*"))
    }

    relocate("co.aikar", "top.solar.anticheat.libs.aikar")
    relocate("org.bstats", "top.solar.anticheat.libs.bstats")
    relocate("com.github.retrooper.packetevents", "top.solar.anticheat.libs.packetevents.api")
    relocate("io.github.retrooper.packetevents", "top.solar.anticheat.libs.packetevents.impl")
    relocate("net.kyori", "top.solar.anticheat.libs.kyori")
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
