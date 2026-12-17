plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}
repositories {
    mavenCentral()
}
javafx {
    version = "25"
    modules = listOf("javafx.controls", "javafx.fxml")
}
dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}
application {
    mainClass = "interpreter.view.gui.GuiMain"
}
tasks.named<JavaExec>("run") {
    standardInput = System.`in`
    workingDir = rootDir
}
tasks.register<JavaExec>("runText") {
    classpath = sourceSets["main"].runtimeClasspath
    mainClass = "interpreter.Main"
    standardInput = System.`in`
    workingDir = rootDir
}
tasks.named<Test>("test") {
    useJUnitPlatform()
}