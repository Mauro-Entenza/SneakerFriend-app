import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

/** Lee api.url de local.properties; si no está, usa la del emulador. */
fun urlApi(): String {
    val propiedades = Properties()
    val archivo = rootProject.file("local.properties")
    if (archivo.exists()) archivo.inputStream().use { propiedades.load(it) }
    val url = propiedades.getProperty("api.url")?.trim()
    if (url.isNullOrEmpty()) return "http://10.0.2.2:8080/"
    return if (url.endsWith("/")) url else "$url/"
}

android {
    namespace = "com.sneakerfriend.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.sneakerfriend.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Dirección de la API. Por defecto 10.0.2.2, que es el "localhost" del ordenador visto desde el emulador.
        // Para un móvil real se cambia sin tocar el código, con una línea en local.properties (no se sube a git):
        //   api.url=http://localhost:8080/        (móvil por USB + adb reverse tcp:8080 tcp:8080)
        //   api.url=http://192.168.1.40:8080/     (móvil en la misma wifi que el ordenador)
        buildConfigField("String", "API_BASE_URL", "\"${urlApi()}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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
        viewBinding = true
        buildConfig = true
    }
    testOptions {
        // En los tests unitarios (JVM) las clases de Android devuelven valores por defecto en vez de fallar
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    // Android y Material Design
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.swiperefreshlayout)

    // MVVM: ViewModel + LiveData + corrutinas
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.kotlinx.coroutines.android)

    // Navegación entre pantallas
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)

    // Tareas en segundo plano (comprobar mensajes nuevos para las notificaciones)
    implementation(libs.androidx.work.runtime.ktx)

    // Cargar y mostrar imágenes (fotos de perfil)
    implementation(libs.coil)

    // Comunicación con la API REST
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)

    // Pruebas
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.arch.core.testing)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
