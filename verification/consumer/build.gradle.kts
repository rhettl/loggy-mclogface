plugins { application }
repositories {
    maven {
        url = uri(providers.gradleProperty("loggyRepository").get())
        content { includeModule("io.github.rhettl", "loggy-mclogface") }
    }
    maven {
        url = uri(providers.gradleProperty("neoRepository").get())
        content { includeModule("io.github.rhettl", "loggy-mclogface-neoforge") }
    }
    mavenCentral()
}
val neoRuntime by configurations.creating
dependencies {
    neoRuntime("io.github.rhettl:loggy-mclogface-neoforge:${providers.gradleProperty("loggyVersion").get()}")
    neoRuntime("com.google.code.gson:gson:2.10.1")
    runtimeOnly("io.github.rhettl:loggy-mclogface:${providers.gradleProperty("loggyVersion").get()}") {
        // Minecraft/Fabric supply platform dependencies. This fixture models only
        // library class loading and intentionally has no Minecraft installation.
        exclude(group = "net.fabricmc")
        exclude(group = "net.fabricmc.fabric-api")
    }
    runtimeOnly("com.google.code.gson:gson:2.10.1")
}
java { toolchain.languageVersion.set(JavaLanguageVersion.of(21)) }
application { mainClass.set("ConsumerSmoke") }

// Separate classpaths prevent one loader from supplying a missing transitive dependency to the other.
tasks.register<JavaExec>("runNeoForge") {
    classpath = sourceSets.main.get().output + neoRuntime
    mainClass.set("ConsumerSmoke")
}
