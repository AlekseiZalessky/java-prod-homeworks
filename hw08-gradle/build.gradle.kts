plugins {
    id("java")
}

group = "com.github.AlekseiZalessky"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.21.8")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.21.8")
    implementation("org.slf4j:slf4j-api:2.0.20")
    testImplementation("org.assertj:assertj-core:3.27.7")

}

tasks.test {
    useJUnitPlatform()
}