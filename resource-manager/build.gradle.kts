plugins {
    `java-library`
}

dependencies {
    implementation(project(":core"))
    implementation(project(":security"))
    implementation("com.google.code.gson:gson:2.10.1")
}
