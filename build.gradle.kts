plugins {
    id("java")
    id("application")
}

group = "com.pydych.jan.gusdbw"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.15.3")
    implementation("com.formdev:flatlaf:3.7")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

application {
    mainClass.set("com.pydych.jan.gusdbw.App")
}

tasks.register<Exec>("packageApp") {
    group = "distribution"
    dependsOn("installDist")
    val installDir = layout.buildDirectory.dir("install/${project.name}")
    val outputDir = layout.buildDirectory.dir("dist")
    doFirst { outputDir.get().asFile.mkdirs() }
    commandLine(
        "jpackage",
        "--input", "${installDir.get()}/lib",
        "--main-jar", "${project.name}-${project.version}.jar",
        "--main-class", application.mainClass.get(),
        "--name", project.name,
        "--dest", outputDir.get().asFile.absolutePath,
        "--type", "app-image"
    )
}

tasks.register<Exec>("packageDeb") {
    group = "distribution"
    dependsOn("installDist")
    val installDir = layout.buildDirectory.dir("install/${project.name}")
    val outputDir = layout.buildDirectory.dir("dist")
    doFirst { outputDir.get().asFile.mkdirs() }
    commandLine(
        "jpackage",
        "--input", "${installDir.get()}/lib",
        "--main-jar", "${project.name}-${project.version}.jar",
        "--main-class", application.mainClass.get(),
        "--name", project.name,
        "--dest", outputDir.get().asFile.absolutePath,
        "--type", "deb",
        "--linux-shortcut",
        "--linux-menu-group", "Office;Science;DataVisualization"
    )
}

tasks.register<Exec>("packageExe") {
    group = "distribution"
    dependsOn("installDist")
    val installDir = layout.buildDirectory.dir("install/${project.name}")
    val outputDir = layout.buildDirectory.dir("dist")
    doFirst { outputDir.get().asFile.mkdirs() }
    commandLine(
        "jpackage",
        "--input", "${installDir.get()}/lib",
        "--main-jar", "${project.name}-${project.version}.jar",
        "--main-class", application.mainClass.get(),
        "--name", project.name,
        "--dest", outputDir.get().asFile.absolutePath,
        "--type", "exe",
        "--win-shortcut",
        "--win-menu"
    )
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    manifest {
        attributes["Main-Class"] = "com.pydych.jan.gusdbw.App"
    }
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
}
