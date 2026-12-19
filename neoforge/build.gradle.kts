plugins {
    id("dev.architectury.loom")
    id("architectury-plugin")
    id("maven-publish")
}

group = rootProject.group
version = rootProject.version
base.archivesName.set("loggy-mclogface-neoforge")
architectury {
    platformSetupLoomIde()
    neoForge()
}
loom { silentMojangMappingsLicense() }
repositories {
    maven("https://maven.neoforged.net/releases/")
    mavenCentral()
}
sourceSets.main {
    java.srcDir(rootProject.file("src/main/java"))
    java.srcDir(rootProject.file("src/sharedClient/java"))
}
sourceSets.test { java.srcDir(rootProject.file("src/test/java")) }
dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    mappings(loom.officialMojangMappings())
    neoForge("net.neoforged:neoforge:${property("neoforge_version")}")
    val api = implementation("gs.mclo:api:${property("mclogs_version")}") {
        exclude(group = "com.google.code.gson", module = "gson")
    }
    include(api)
    testImplementation("org.junit.jupiter:junit-jupiter:${property("junit_version")}")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
    withSourcesJar()
}
tasks.test { useJUnitPlatform() }
tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("META-INF/neoforge.mods.toml") { expand("version" to project.version) }
}
tasks.jar {
    from(rootProject.file("LICENSE")) { rename { "LICENSE_loggy-mclogface" } }
    from(rootProject.file("THIRD-PARTY-NOTICES.md"))
}
publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            artifactId = base.archivesName.get()
            from(components["java"])
        }
    }
    repositories {
        maven {
            name = "LocalMaven"
            url = rootProject.uri(findProperty("mavenRepositoryDir") ?: rootProject.layout.buildDirectory.dir("maven-repository"))
        }
    }
}
