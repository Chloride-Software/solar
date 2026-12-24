// This module must not depend on :plugin

tasks.jar {
    archiveFileName = "Solar-api.jar"
    destinationDirectory = rootProject.layout.buildDirectory.dir("libs")
}
