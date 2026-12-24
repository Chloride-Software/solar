plugins {
    id("com.gradleup.shadow")
}

dependencies {
    implementation(project(":api"))

    implementation("com.github.retrooper:packetevents-spigot:2.14.0")
    implementation("co.aikar:acf-paper:0.5.1-SNAPSHOT")
    implementation("org.bstats:bstats-bukkit:3.1.0")
}

tasks.shadowJar {
    archiveFileName = "Solar.jar"
    destinationDirectory = rootProject.layout.buildDirectory.dir("libs")

    minimize {
        // Other plugins use API classes that Solar itself does not
        exclude(project(":api"))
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
