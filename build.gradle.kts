// SPDX-License-Identifier: GPL-3.0-or-later
plugins {
    base
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.sqldelight) apply false
}

val versionKtlint = libs.versions.ktlint.get()

allprojects {
    apply(plugin = "org.jlleitschuh.gradle.ktlint")

    configure<org.jlleitschuh.gradle.ktlint.KtlintExtension> {
        version.set(versionKtlint)
    }
}

subprojects {
    apply(plugin = "io.gitlab.arturbosch.detekt")

    // allTests pone ignoreFailures en las tareas de prueba: con fallos quedarían como correctas y
    // Gradle las recuperaría de la caché, sin volver a fallar. Así cada tarea falla por sí misma.
    tasks.withType<AbstractTestTask>().configureEach {
        doFirst { (this as AbstractTestTask).ignoreFailures = false }
    }

    configure<io.gitlab.arturbosch.detekt.extensions.DetektExtension> {
        buildUponDefaultConfig = true
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        // Por defecto detekt no mira los conjuntos de fuentes multiplataforma (commonMain, commonTest...).
        source.setFrom("src")
    }
}

abstract class ComprobarCabeceras : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val ficheros: ConfigurableFileCollection

    @get:Internal
    abstract val raiz: DirectoryProperty

    @get:OutputFile
    abstract val informe: RegularFileProperty

    @TaskAction
    fun comprobar() {
        val revisados = ficheros.files.filter { it.isFile }
        // Sin ficheros que mirar, la comprobación pasaría sin haber comprobado nada.
        if (revisados.isEmpty()) {
            throw GradleException("comprobarCabeceras no ha encontrado ningún fichero .kt ni .kts con seguimiento en Git.")
        }
        val sinCabecera =
            revisados
                .filter { fichero -> fichero.useLines { it.firstOrNull() } != CABECERA }
                .map { it.relativeTo(raiz.get().asFile).invariantSeparatorsPath }
                .sorted()
        if (sinCabecera.isNotEmpty()) {
            throw GradleException(
                sinCabecera.joinToString("\n") { "$it: la primera línea no es «$CABECERA»." },
            )
        }
        informe.get().asFile.writeText("${revisados.size} ficheros con cabecera.\n")
    }

    private companion object {
        const val CABECERA = "// SPDX-License-Identifier: GPL-3.0-or-later"
    }
}

val ficherosKotlinConSeguimiento =
    providers
        .exec {
            workingDir = rootDir
            commandLine("git", "ls-files", "-z", "--", "*.kt", "*.kts")
        }.standardOutput
        .asText
        .map { salida -> salida.split('\u0000').filter { it.isNotEmpty() } }

val comprobarCabeceras =
    tasks.register<ComprobarCabeceras>("comprobarCabeceras") {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description = "Comprueba la cabecera SPDX de los ficheros Kotlin con seguimiento en Git."
        val directorio = layout.projectDirectory
        raiz.set(directorio)
        ficheros.from(ficherosKotlinConSeguimiento.map { rutas -> rutas.map { directorio.file(it) } })
        informe.set(layout.buildDirectory.file("reports/cabeceras.txt"))
    }

tasks.named("check") {
    dependsOn(comprobarCabeceras)
}
