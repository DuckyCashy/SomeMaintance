plugins { `java-library` }

dependencies {
    api(project(":some-maintance-api"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
}

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
    withSourcesJar()
}

tasks.test { useJUnitPlatform() }
