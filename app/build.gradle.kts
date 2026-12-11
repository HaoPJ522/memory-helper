plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.haojp.memoryhelper"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.haojp.memoryhelper"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    // 发布签名：仓库根目录的 keystore.jks（已被 .gitignore）；
    // 不存在时退回 debug 签名，保证任何人 clone 后都能直接构建。
    val ksFile = rootProject.file("keystore.jks")
    signingConfigs {
        create("release") {
            storeFile = ksFile
            storePassword = System.getenv("KS_PASS") ?: "memoryhelper"
            keyAlias = "memoryhelper"
            keyPassword = System.getenv("KS_PASS") ?: "memoryhelper"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = if (ksFile.exists()) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.fragment:fragment-ktx:1.8.2")
    implementation("androidx.activity:activity-ktx:1.9.2")
}
