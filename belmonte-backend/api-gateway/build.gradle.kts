plugins {
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":common-lib"))

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}
