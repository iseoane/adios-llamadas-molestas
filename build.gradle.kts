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
            throw GradleException("comprobarCabeceras no ha encontrado ningún fichero de código con seguimiento en Git.")
        }
        val sinCabecera =
            revisados
                .filterNot(::tieneCabecera)
                .sortedBy { it.path }
        if (sinCabecera.isNotEmpty()) {
            throw GradleException(
                sinCabecera.joinToString("\n") {
                    val ruta = it.relativeTo(raiz.get().asFile).invariantSeparatorsPath
                    val sitio = if (esGuion(it)) "la primera línea, o la que sigue a «#!»," else "la primera línea"
                    "$ruta: $sitio no es «${cabecera(it)}»."
                },
            )
        }
        informe.get().asFile.writeText("${revisados.size} ficheros con cabecera.\n")
    }

    private fun tieneCabecera(fichero: File): Boolean {
        val primeras = fichero.useLines { it.take(2).toList() }
        // En un guion, la línea del intérprete tiene que ser la primera.
        val trasInterprete = esGuion(fichero) && primeras.firstOrNull()?.startsWith("#!") == true
        return primeras.getOrNull(if (trasInterprete) 1 else 0) == cabecera(fichero)
    }

    private fun esGuion(fichero: File) = fichero.extension in setOf("sh", "py")

    // La cabecera es un comentario, y cada lenguaje empieza el suyo a su manera.
    private fun cabecera(fichero: File): String {
        val comentario =
            when {
                esGuion(fichero) -> "#"
                fichero.extension in setOf("sq", "sqm", "sql") -> "--"
                else -> "//"
            }
        return "$comentario SPDX-License-Identifier: GPL-3.0-or-later"
    }
}

val ficherosDeCodigoConSeguimiento =
    providers
        .exec {
            workingDir = rootDir
            commandLine("git", "ls-files", "-z", "--", "*.kt", "*.kts", "*.sq", "*.sqm", "*.sh", "*.py", "*.ts", "*.sql", "*.jsonc")
        }.standardOutput
        .asText
        .map { salida -> salida.split('\u0000').filter { it.isNotEmpty() } }

val comprobarCabeceras =
    tasks.register<ComprobarCabeceras>("comprobarCabeceras") {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description = "Comprueba la cabecera SPDX de los ficheros Kotlin, SQL, TypeScript y de los guiones con seguimiento en Git."
        val directorio = layout.projectDirectory
        raiz.set(directorio)
        ficheros.from(ficherosDeCodigoConSeguimiento.map { rutas -> rutas.map { directorio.file(it) } })
        informe.set(layout.buildDirectory.file("reports/cabeceras.txt"))
    }

tasks.named("check") {
    dependsOn(comprobarCabeceras)
}
