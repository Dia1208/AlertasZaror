plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
}

android {
    namespace = "cl.zaror.alertas"
    compileSdk = 34

    defaultConfig {
        applicationId = "cl.zaror.alertas"
        minSdk = 26
        targetSdk = 34
        versionCode = 4
        versionName = "1.3"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
}

dependencies {
    // Retrofit: consumo de la API REST
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    // Jetpack Compose
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Activity y componentes Android
    implementation("androidx.activity:activity-compose:1.9.0")
    implementation("androidx.core:core-ktx:1.13.1")

    // ViewModels y ciclo de vida
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.3")

    // Navegación
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Persistencia local con Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Ubicación
    implementation("com.google.android.gms:play-services-location:21.3.0")

    // Visualización de fotografías
    implementation("io.coil-kt:coil-compose:2.6.0")

    // Pruebas locales existentes con JUnit 4
    testImplementation("junit:junit:4.13.2")

    // Kotest
    testImplementation("io.kotest:kotest-runner-junit5:5.9.1")
    testImplementation("io.kotest:kotest-assertions-core:5.9.1")

    // Dependencias simuladas y pruebas de corrutinas
    testImplementation("io.mockk:mockk:1.13.10")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")

    // Ejecutar las pruebas JUnit 4 dentro de JUnit Platform
    testRuntimeOnly("org.junit.vintage:junit-vintage-engine:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.2")

    // Pruebas de interfaz con Compose en emulador o dispositivo
    androidTestImplementation(
        platform("androidx.compose:compose-bom:2024.06.00")
    )
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test:runner:1.5.2")

    // Activity utilizada por las pruebas de Compose
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

// Configuración de las pruebas locales de lógica
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    useJUnitPlatform()
}

// La rúbrica mide la lógica de los ViewModels, no las pantallas Compose ni el código generado por Room.
fun registrarCobertura(tarea: String, alcance: String, adicionales: Set<String>) = tasks.register(tarea) {
    dependsOn("createDebugUnitTestCoverageReport")
    doLast {
        val report = layout.buildDirectory.file("reports/coverage/test/debug/report.xml").get().asFile
        val document = javax.xml.parsers.DocumentBuilderFactory.newInstance().apply {
            setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
        }.newDocumentBuilder().parse(report)
        val targetFiles = setOf(
            "AuthViewModel.kt", "GestionViewModel.kt",
            "AlertaRemoteViewModel.kt", "AlertasViewModel.kt"
        ) + adicionales
        var covered = 0
        var missed = 0
        val found = mutableSetOf<String>()
        val files = document.getElementsByTagName("sourcefile")
        for (i in 0 until files.length) {
            val file = files.item(i) as org.w3c.dom.Element
            val name = file.getAttribute("name")
            if (name !in targetFiles) continue
            found += name
            val counters = file.getElementsByTagName("counter")
            for (j in 0 until counters.length) {
                val counter = counters.item(j) as org.w3c.dom.Element
                if (counter.getAttribute("type") == "LINE") {
                    covered += counter.getAttribute("covered").toInt()
                    missed += counter.getAttribute("missed").toInt()
                    break
                }
            }
        }
        check(found == targetFiles) { "Faltan ViewModels en el informe: ${targetFiles - found}" }
        val total = covered + missed
        check(total > 0) { "El informe no contiene líneas de los ViewModels" }
        val percentage = 100.0 * covered / total
        logger.lifecycle("Cobertura de $alcance: %.2f%% (%d/%d líneas)".format(percentage, covered, total))
        check(covered * 100 >= total * 80) {
            "La cobertura de $alcance debe ser al menos 80%%; fue %.2f%%".format(percentage)
        }
    }
}

registrarCobertura("verifyViewModelCoverage", "ViewModels", emptySet())
registrarCobertura("verifyLogicCoverage", "ViewModels, validaciones y repositorios", setOf(
    "Validaciones.kt", "Repositorio.kt", "AlertaRemoteRepository.kt", "AuthRemoteRepository.kt",
    "GestionRemoteRepository.kt", "GeocodificacionRepository.kt"
))
