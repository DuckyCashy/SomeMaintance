import org.gradle.api.tasks.SourceSetContainer

plugins { java }

dependencies {
    implementation(project(":some-maintance-api"))
    implementation(project(":some-maintance-core"))
    compileOnly("org.spigotmc:spigot-api:1.21.4-R0.1-SNAPSHOT")
}

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
}

tasks.jar {
    archiveBaseName.set("SomeMaintance-Bukkit")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(project(":some-maintance-api").extensions.getByType<SourceSetContainer>().named("main").get().output)
    from(project(":some-maintance-core").extensions.getByType<SourceSetContainer>().named("main").get().output)
}
