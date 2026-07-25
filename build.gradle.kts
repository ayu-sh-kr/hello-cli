import org.graalvm.buildtools.gradle.tasks.BuildNativeImageTask

plugins {
  kotlin("jvm") version "2.4.0"
  id("org.graalvm.buildtools.native") version "1.1.6"
}

group = "dev.ayu-sh-kr"
version = "1.0-SNAPSHOT"

repositories {
  mavenCentral()
}

dependencies {
  val jacksonVersion = "3.0.0-rc5"
  val slf4jVersion = "2.0.17"

  implementation("tools.jackson.core:jackson-databind:$jacksonVersion")
  implementation("tools.jackson.dataformat:jackson-dataformat-yaml:$jacksonVersion")
  implementation("tools.jackson.module:jackson-module-kotlin:$jacksonVersion")
  implementation("org.slf4j:slf4j-api:$slf4jVersion")
  runtimeOnly("org.slf4j:slf4j-simple:$slf4jVersion")

  testImplementation(kotlin("test"))
}

kotlin {
  jvmToolchain(25)
}

tasks.test {
  useJUnitPlatform()
}

graalvmNative {
  binaries {
    named("main") {
      mainClass.set("dev.ayushkr.MainKt")
    }
  }
}

tasks.named<BuildNativeImageTask>("nativeCompile") {
  outputDirectory.set(layout.projectDirectory.dir("bin"))
}
