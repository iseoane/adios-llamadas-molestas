// SPDX-License-Identifier: GPL-3.0-or-later
import com.android.build.api.artifact.SingleArtifact
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "io.github.iseoane.adiosllamadas"
    compileSdk {
        version = release(libs.versions.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.compileSdkMenor.get().toInt()
        }
    }
    buildToolsVersion = libs.versions.buildTools.get()

    defaultConfig {
        applicationId = "io.github.iseoane.adiosllamadas"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            // La clave de depuración de cada equipo: permite instalar esta variante en un móvil propio,
            // encima de la de depuración. No vale para publicar.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // El bloque cifrado con las dependencias solo lo puede leer Google, y F-Droid lo rechaza.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    testImplementation(libs.kotlin.test.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

abstract class ComprobarPermisos : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val manifiesto: RegularFileProperty

    @get:Input
    abstract val variante: Property<String>

    @get:OutputFile
    abstract val informe: RegularFileProperty

    @TaskAction
    fun comprobar() {
        val fabrica = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val documento = fabrica.newDocumentBuilder().parse(manifiesto.get().asFile)
        val declarados =
            ETIQUETAS.flatMap { etiqueta ->
                val nodos = documento.getElementsByTagName(etiqueta)
                (0 until nodos.length).map { (nodos.item(it) as Element).getAttributeNS(ANDROID, "name") }
            }
        val prohibidos = declarados.filter { it in PROHIBIDOS }.distinct()
        if (prohibidos.isNotEmpty()) {
            throw GradleException(
                prohibidos.joinToString("\n") {
                    "${manifiesto.get().asFile}: la variante «${variante.get()}» declara $it, que la app no admite."
                },
            )
        }
        informe.get().asFile.writeText("Sin permisos prohibidos.\n")
    }

    private companion object {
        const val ANDROID = "http://schemas.android.com/apk/res/android"
        val ETIQUETAS = listOf("uses-permission", "uses-permission-sdk-23", "uses-permission-sdk-m")
        val PROHIBIDOS =
            setOf(
                "android.permission.INTERNET",
                "android.permission.READ_CALL_LOG",
                "android.permission.SYSTEM_ALERT_WINDOW",
            )
    }
}

val comprobarPermisos =
    tasks.register("comprobarPermisos") {
        group = LifecycleBasePlugin.VERIFICATION_GROUP
        description = "Comprueba los permisos del manifiesto combinado de todas las variantes."
    }

// Las pruebas de pantalla necesitan un emulador, así que check no las ejecuta: al menos las compila.
tasks.named("check") {
    dependsOn(comprobarPermisos, "assembleDebugAndroidTest")
}

androidComponents {
    onVariants { variant ->
        val nombre = variant.name.replaceFirstChar { it.uppercase() }
        val deLaVariante =
            tasks.register<ComprobarPermisos>("comprobarPermisos$nombre") {
                manifiesto.set(variant.artifacts.get(SingleArtifact.MERGED_MANIFEST))
                variante.set(variant.name)
                informe.set(layout.buildDirectory.file("reports/permisos/${variant.name}.txt"))
            }
        comprobarPermisos.configure { dependsOn(deLaVariante) }
    }
}
