plugins {
    id("fabric-loom") version "1.10-SNAPSHOT"
    kotlin("jvm") version "2.4.21"   // COBBLEVERSE 1.8.1 에 들어있는 fabric-language-kotlin 과 동일
}

group = "kr.cobbleverse"
version = property("mod_version") as String

repositories {
    maven("https://maven.fabricmc.net/")
    exclusiveContent {
        forRepository { maven("https://api.modrinth.com/maven") }
        filter { includeGroup("maven.modrinth") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:1.21.1")
    mappings(loom.officialMojangMappings())          // Cobblemon 과 같은 Mojang 매핑
    modImplementation("net.fabricmc:fabric-loader:0.19.5")
    modImplementation("net.fabricmc.fabric-api:fabric-api:0.116.18+1.21.1")
    modImplementation("net.fabricmc:fabric-language-kotlin:1.14.2+kotlin.2.4.21")

    // Cobblemon 1.8.4 (Modrinth 버전 ID: PdOzYHKU) - 컴파일용으로만 사용
    modCompileOnly("maven.modrinth:cobblemon:PdOzYHKU")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
    withSourcesJar()
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xskip-metadata-version-check")
    }
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") { expand("version" to project.version) }
}
