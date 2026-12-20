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
}

dependencies {
    compileOnly("org.github.spigot:1.8.8:1.8.8")

    implementation("com.github.artemisac.artemis-packet-api:api:2.0.0-beta-3")
    implementation("com.github.artemisac.artemis-packet-api:spigot:2.0.0-beta-3")
    implementation("co.aikar:acf-paper:0.5.1-SNAPSHOT")
    implementation("org.bstats:bstats-bukkit:3.1.0")
}

tasks.shadowJar {
    archiveFileName = "Solar.jar"

    minimize()

    relocate("org.atteo.classindex", "top.solar.anticheat.libs.classindex")
    relocate("co.aikar", "top.solar.anticheat.libs.aikar")
    relocate("org.bstats", "top.solar.anticheat.libs.bstats")
    relocate("ac.artemis.packet", "top.solar.anticheat.libs.artemis")
    relocate("cc.ghast.packet", "top.solar.anticheat.libs.ghast")
    relocate("com.github.steveice10.opennbt", "top.solar.anticheat.libs.opennbt")
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
