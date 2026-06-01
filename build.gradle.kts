plugins {
    id("java")
}

group = "net.bzethmayr"
version = "0.0.1-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("io.github.bzethmayr.fungu:fungu:1.5.7")
    implementation("org.jsoup:jsoup:1.18.1")

    testImplementation("io.github.bzethmayr.fungu:fungu-test:1.2.12")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.mockito:mockito-core:5.+")
}

tasks.test {
    useJUnitPlatform()
}

val generateSpecIndex by tasks.registering(JavaExec::class) {
    description = "Builds spec-index.json from the CFR JSON spec and HTML paragraph files"
    group = "build"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("net.bzethmayr.lopitol.declarations.SpecIndex")
    args(
        "src/main/resources/spec/title-45.json",
        "src/main/resources/spec/title-45-170.207.htm",
        "src/main/resources/spec/title-45-170.315.htm",
        "src/main/resources/spec/spec-index.json"
    )
    dependsOn("classes")
}