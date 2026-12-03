plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.storyinventory"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.storyinventory"
        minSdk = 24
        targetSdk = 37
        versionCode = 2
        versionName = "1.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    // android no deja hacer subcarpetas dentro de res/drawable,
    // asi que cada tipo de imagen va en su propia carpeta dentro de src/main/drawables
    // y aqui se le dice a gradle que las junte todas como si fueran una sola
    sourceSets {
        getByName("main") {
            res.directories += listOf(
                "src/main/drawables/iconos",
                "src/main/drawables/cajas_texto",
                "src/main/drawables/botones",
                "src/main/drawables/tabla",
                "src/main/drawables/otros"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // vistas xml clasicas
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.material)

    // pruebas
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
