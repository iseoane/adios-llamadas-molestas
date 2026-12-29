// SPDX-License-Identifier: GPL-3.0-or-later
import com.android.build.api.artifact.SingleArtifact
import org.w3c.dom.Element
import java.net.URI
import javax.xml.parsers.DocumentBuilderFactory

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Vacía, que es lo normal, la app no se conecta. Para probar con el servidor del ordenador:
// -PdireccionServidor=http://127.0.0.1:8787 (con «adb reverse»).
val direccionServidor = providers.gradleProperty("direccionServidor").orElse("")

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
        val literal = direccionServidor.get().replace("\\", "\\\\").replace("\"", "\\\"")
        buildConfigField("String", "DIRECCION_SERVIDOR", "\"$literal\"")
    }

    buildTypes {
        release {
            // La clave de depuración de cada equipo: permite instalar esta variante en un móvil propio,
            // encima de la de depuración. No vale para publicar.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    // La conexión se prueba en el ordenador y en Android, que no traen el mismo HttpURLConnection.
    sourceSets {
        listOf("test", "androidTest").forEach {
            getByName(it).kotlin.directories.add("src/test/conexion/kotlin")
        }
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
    implementation(libs.androidx.work.runtime)
    testImplementation(libs.kotlin.test.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.work.testing)
    androidTestImplementation(libs.sqldelight.android)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

val comprobarDireccionPublicable =
    tasks.register("comprobarDireccionPublicable") {
        description = "La versión publicable solo admite una dirección del servidor con HTTPS, o ninguna."
        val direccion = direccionServidor
        inputs.property("direccion", direccion)
        doLast {
            val valor = direccion.get()
            val conHttps = valor.startsWith("https://") && runCatching<String?> { URI(valor).host }.getOrNull() != null
            if (valor.isNotEmpty() && !conHttps) {
                throw GradleException("La versión publicable solo se compila con una direccionServidor https://.")
            }
        }
    }

tasks.configureEach {
    if (name == "preReleaseBuild") dependsOn(comprobarDireccionPublicable)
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
        val prohibidos = declarados.filterNot { it in PERMITIDOS }.distinct()
        if (prohibidos.isNotEmpty()) {
            throw GradleException(
                prohibidos.joinToString("\n") {
                    "${manifiesto.get().asFile}: la variante «${variante.get()}» declara $it, que no está en la lista de permitidos."
                },
            )
        }
        informe.get().asFile.writeText("Solo permisos de la lista.\n")
    }

    private companion object {
        const val ANDROID = "http://schemas.android.com/apk/res/android"
        val ETIQUETAS = listOf("uses-permission", "uses-permission-sdk-23", "uses-permission-sdk-m")

        // Todo lo que no esté aquí, también lo que traiga una biblioteca, hace fallar la comprobación.
        val PERMITIDOS =
            setOf(
                // Los de la app.
                "android.permission.INTERNET",
                "android.permission.POST_NOTIFICATIONS",
                "android.permission.READ_CONTACTS",
                "android.permission.READ_PHONE_STATE",
                // Los que añade WorkManager, y no se le piden a la persona.
                // Para esperar a que haya red antes de enviar.
                "android.permission.ACCESS_NETWORK_STATE",
                // Para volver a programar las tareas tras reiniciar el móvil.
                "android.permission.RECEIVE_BOOT_COMPLETED",
                // Para que el móvil no se duerma a mitad de un envío.
                "android.permission.WAKE_LOCK",
                // El que añade androidx.core para los receptores que la app no abre a otras.
                "io.github.iseoane.adiosllamadas.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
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
