plugins {
    `java-library`
}

dependencies {
    implementation(project(":security"))
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("org.slf4j:slf4j-api:2.0.9")
    testImplementation(project(":security"))
}
