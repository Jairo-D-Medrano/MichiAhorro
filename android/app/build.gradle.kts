plugins {
    id("com.android.application")
}

android {
    namespace = "com.michiahorro.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.michiahorro.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        getByName("debug") {
            // En GitHub, la Action pasa la llave de la PC de Jairo con -PllaveFirma=...
            // (sin esto, AGP 9 firmaba con otra llave y el APK no se instalaba encima).
            val llave = providers.gradleProperty("llaveFirma").orNull
            if (llave != null) {
                storeFile = file(llave)
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Firmado con la llave de depuración de tu PC, para poder instalarlo directo.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.activity:activity:1.11.0")
    implementation("androidx.webkit:webkit:1.14.0")
}
