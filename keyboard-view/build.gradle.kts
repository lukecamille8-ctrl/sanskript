plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "app.sanskript.keyboardview"
    compileSdk = 37

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":ime"))
    implementation(project(":keyboard-layouts"))
    implementation(project(":theme"))
    implementation(project(":engine-math"))
    implementation(project(":symbols"))
    implementation(project(":clipboard"))
    testImplementation(libs.junit)
}
