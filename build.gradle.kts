// Archivo de build principal: solo declara los plugins que usa el módulo app.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
}
