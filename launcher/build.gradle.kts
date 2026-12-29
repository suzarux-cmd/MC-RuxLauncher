plugins {
    application
}

application {
    mainClass.set("com.mcrux.launcher.Main")
}

dependencies {
    implementation(project(":core"))
    implementation(project(":version-manager"))
    implementation(project(":account-manager"))
    implementation(project(":resource-manager"))
    implementation(project(":modrinth-client"))
    implementation(project(":curseforge-client"))
    implementation(project(":modpack-builder"))
    implementation(project(":plugin-system"))
    implementation(project(":i18n"))
    implementation(project(":security"))
    implementation("com.google.code.gson:gson:2.10.1")
}
