rootProject.name = "java-playground"

// Every folder under sessions/ that has a README.md becomes its own Gradle project,
// named after the folder. Adding a session never needs a build change.
file("sessions")
    .listFiles { f -> f.isDirectory && File(f, "README.md").exists() }
    ?.sortedBy { it.name }
    ?.forEach { dir ->
        include(dir.name)
        project(":${dir.name}").projectDir = dir
    }
