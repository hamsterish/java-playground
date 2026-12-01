// Shared setup for every session. Sessions dont need their own build file.
subprojects {
    apply(plugin = "java")

    repositories { mavenCentral() }

    extensions.configure<JavaPluginExtension> {
        toolchain { languageVersion.set(JavaLanguageVersion.of(25)) }
    }

    dependencies {
        "testImplementation"(platform("org.junit:junit-bom:6.1.3"))
        "testImplementation"("org.junit.jupiter:junit-jupiter")
        "testImplementation"("org.assertj:assertj-core:3.27.7")
        "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
    }

    // Preview features are on, so we can try things like structured concurrency.
    // Anything preview may change in the next JDK, so dont lean on it for the main answer.
    tasks.withType<JavaCompile>().configureEach {
        options.compilerArgs.addAll(listOf("--enable-preview", "-Xlint:all,-preview"))
    }
    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        jvmArgs("--enable-preview")
        testLogging { events("passed", "failed", "skipped"); exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
    }
    tasks.withType<JavaExec>().configureEach { jvmArgs("--enable-preview") }
}

// Lets `./gradlew test` run even before there are any sessions.
tasks.register("test") { group = "verification"; description = "Runs the tests of every session." }
