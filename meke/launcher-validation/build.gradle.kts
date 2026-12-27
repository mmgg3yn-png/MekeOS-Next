plugins {
    id("com.android.application") version "8.9.1"
}

android {
    namespace = "org.meke.launcher"
    compileSdk = 35

    defaultConfig {
        applicationId = "org.meke.launcher"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
    }

    sourceSets {
        getByName("main") {
            manifest.srcFile("../aosp/packages/apps/MekeLauncher/AndroidManifest.xml")
            java.setSrcDirs(listOf("../aosp/packages/apps/MekeLauncher/src"))
            res.setSrcDirs(listOf("../aosp/packages/apps/MekeLauncher/res"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
