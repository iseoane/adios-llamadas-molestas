// SPDX-License-Identifier: GPL-3.0-or-later
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.sqldelight)
}

kotlin {
    android {
        namespace = "io.github.iseoane.adiosllamadas.compartido"
        compileSdk {
            version = release(libs.versions.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.compileSdkMenor.get().toInt()
            }
        }
        minSdk = libs.versions.minSdk.get().toInt()
        buildToolsVersion = libs.versions.buildTools.get()
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        withHostTest {}
    }

    sourceSets {
        commonMain.dependencies {
            // Los tipos SqlDriver, Flow, CoroutineDispatcher, LocalDate y TimeZone forman parte de la interfaz pública.
            api(libs.sqldelight.runtime)
            api(libs.corrutinas.core)
            api(libs.fechas)
            implementation(libs.sqldelight.corrutinas)
            implementation(libs.serializacion.json)
        }
        androidMain.dependencies {
            implementation(libs.sqldelight.android)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.sqldelight.jvm)
        }
    }
}

// El código que genera SQLDelight no sigue el estilo del proyecto. La exclusión va en las tareas
// porque el filtro de la extensión no alcanza a las de formato.
tasks.withType<org.jlleitschuh.gradle.ktlint.tasks.BaseKtLintCheckTask>().configureEach {
    val generado = layout.buildDirectory.get().asFile
    exclude { elemento -> elemento.file.startsWith(generado) }
}

// Los ejemplos del contrato con el servidor, que las pruebas leen del disco. Como entrada de la tarea, para
// que se repitan cuando cambien.
tasks.withType<Test>().configureEach {
    val casos = rootProject.layout.projectDirectory.dir("contrato/casos")
    inputs.dir(casos).withPropertyName("casosContrato").withPathSensitivity(PathSensitivity.RELATIVE)
    systemProperty("casosContrato", casos.asFile.path)
}

sqldelight {
    databases {
        create("BaseDatos") {
            packageName.set("io.github.iseoane.adiosllamadas.datos")
            schemaOutputDirectory.set(file("src/commonMain/sqldelight/esquemas"))
            verifyMigrations.set(true)
        }
    }
}
