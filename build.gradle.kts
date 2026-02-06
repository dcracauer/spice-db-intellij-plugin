import org.jetbrains.grammarkit.tasks.GenerateLexerTask
import org.jetbrains.grammarkit.tasks.GenerateParserTask

plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.0.21"
    id("org.jetbrains.intellij.platform") version "2.11.0"
    id("org.jetbrains.grammarkit") version "2022.3.2.2"
}

group = "com.github.dcracauer.spicedbplugin"
version = "0.1.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        intellijIdeaUltimate("2024.3")
        pluginVerifier()
        zipSigner()
    }
}

sourceSets {
    main {
        java.srcDirs("src/main/gen")
    }
}

tasks {
    named<GenerateLexerTask>("generateLexer") {
        sourceFile.set(file("grammars/SpiceDb.flex"))
        targetOutputDir.set(file("src/main/gen/com/github/dcracauer/spicedbplugin/lexer"))
        purgeOldFiles.set(true)
    }

    named<GenerateParserTask>("generateParser") {
        sourceFile.set(file("grammars/SpiceDb.bnf"))
        targetRootOutputDir.set(file("src/main/gen"))
        pathToParser.set("/com/github/dcracauer/spicedbplugin/parser/SpiceDbParser.java")
        pathToPsiRoot.set("/com/github/dcracauer/spicedbplugin/psi")
        purgeOldFiles.set(true)
    }

    compileKotlin {
        dependsOn("generateLexer", "generateParser")
    }
    compileJava {
        dependsOn("generateLexer", "generateParser")
    }
}

kotlin {
    jvmToolchain(21)
}
