import org.gradle.api.artifacts.VersionCatalogsExtension

plugins {
    `java-library`
    signing
    `maven-publish`
}

group = "io.github.xandev641.libdatachannel"

java {
    withSourcesJar()
    withJavadocJar()

    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.compileJava {
    // Keep Java 11 bytecode/API compatibility while using the JDK 17 toolchain
    // available natively on Windows ARM64 as well as the other build hosts.
    options.release = 11
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.addAll(
        listOf(
            "-Xlint:deprecation",
            "-Xlint:unchecked",
        )
    )
}

repositories {
    mavenCentral()
    mavenLocal()
}

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    compileOnly(catalog.findLibrary("jdtAnnotations").get())
    implementation(catalog.findLibrary("slf4j").get())

    testImplementation(catalog.findLibrary("junitJupiter").get())
    testRuntimeOnly(catalog.findLibrary("junitPlatformLauncher").get())
    testImplementation(catalog.findLibrary("logbackClassic").get())
}

publishing {
    repositories {
        maven {
            name = Constants.SNAPSHOTS_REPO
            url = uri("https://repo.opencollab.dev/maven-snapshots/")
            credentials(PasswordCredentials::class)
        }
        maven {
            name = Constants.RELEASES_REPO
            url = uri("https://repo.opencollab.dev/maven-releases/")
            credentials(PasswordCredentials::class)
        }
    }

    publications {
        register<MavenPublication>("maven") {
            artifactId = project.name
            from(components["java"])

            pom {
                name = artifactId
                description = project.description
                url = "https://github.com/xandev641/libdatachannel-java"
                licenses {
                    license {
                        name = "Mozilla Public License 2.0"
                        url = "https://www.mozilla.org/MPL/2.0/"
                    }
                }
                developers {
                    developer {
                        id.set("pschichtel")
                        name.set("Phillip Schichtel")
                        email.set("phillip@schich.tel")
                    }
                    developer {
                        id.set("faithcaio")
                    }
                }
                scm {
                    url.set("https://github.com/xandev641/libdatachannel-java")
                    connection.set("scm:git:https://github.com/xandev641/libdatachannel-java")
                    developerConnection.set("scm:git:git@github.com:xandev641/libdatachannel-java")
                }
            }
        }
    }
}

private val signingKey = System.getenv("SIGNING_KEY")?.ifBlank { null }?.trim()
private val signingKeyPassword = System.getenv("SIGNING_KEY_PASSWORD")?.ifBlank { null }?.trim() ?: ""

when {
    signingKey != null -> {
        logger.lifecycle("Received a signing key, using in-memory pgp keys!")
        signing {
            useInMemoryPgpKeys(signingKey, signingKeyPassword)
            sign(publishing.publications)
        }
    }
    !Constants.CI && !providers.gradleProperty("libdatachannel.unsigned-local-build").isPresent -> {
        logger.lifecycle("Not running in CI, using the gpg command!")
        signing {
            useGpgCmd()
            sign(publishing.publications)
        }
    }
    else -> {
        logger.lifecycle("Not signing artifacts!")
    }
}
