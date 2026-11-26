plugins {
    base
}

tasks.named("build") {
    dependsOn(":core:build", ":cli:build")
}
