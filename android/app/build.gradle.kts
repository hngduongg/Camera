plugins {
    id("com.android.application")
    id("kotlin-android")
    id("dev.flutter.flutter-gradle-plugin")
}

android {
    namespace = "com.dart.camera"
    compileSdk = flutter.compileSdkVersion
    ndkVersion = flutter.ndkVersion

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_17.toString()
    }

    defaultConfig {
        applicationId = "com.dart.camera"
        minSdk = flutter.minSdkVersion
        targetSdk = flutter.targetSdkVersion
        versionCode = flutter.versionCode
        versionName = flutter.versionName

        // Cả production/preview/development đều đóng gói đủ 4 chip
        // Android. Lưu ý: Flutter không còn engine android-x86, nên
        // APK x86 nếu Gradle tạo ra phải được kiểm chứng riêng trên
        // giả lập/máy x86 trước khi coi là chạy được.
        ndk {
            abiFilters += listOf(
                "armeabi-v7a",
                "arm64-v8a",
                "x86",
                "x86_64",
            )
        }
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
            isUniversalApk = true
        }
    }

    signingConfigs {
        create("production") {
            // Chỉ đọc từ biến môi trường của dịch vụ build. Không ghi
            // keystore, alias hay mật khẩu vào kho mã nguồn.
            val keystorePath = System.getenv("CAMERA_ANDROID_KEYSTORE_PATH")
            if (!keystorePath.isNullOrBlank()) {
                storeFile = file(keystorePath)
            }
            storePassword = System.getenv("CAMERA_ANDROID_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("CAMERA_ANDROID_KEY_ALIAS")
            keyPassword = System.getenv("CAMERA_ANDROID_KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            // Có đủ biến khoá production thì ký production thật. Thiếu
            // hẳn thì dùng debug cho preview/local; workflow production
            // phải kiểm tra và dừng trước build nếu thiếu secret, không
            // được gọi bản debug là production. Có một phần biến thì lỗi rõ.
            val productionSigningValues = listOf(
                System.getenv("CAMERA_ANDROID_KEYSTORE_PATH"),
                System.getenv("CAMERA_ANDROID_KEYSTORE_PASSWORD"),
                System.getenv("CAMERA_ANDROID_KEY_ALIAS"),
                System.getenv("CAMERA_ANDROID_KEY_PASSWORD"),
            )
            signingConfig = when {
                productionSigningValues.all { !it.isNullOrBlank() } ->
                    signingConfigs.getByName("production")
                productionSigningValues.all { it.isNullOrBlank() } ->
                    signingConfigs.getByName("debug")
                else -> throw GradleException(
                    "Thiếu một phần biến ký production CAMERA_ANDROID_*; " +
                        "hãy nhập đủ keystore path/password/alias/key password.",
                )
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

flutter {
    source = "../.."
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.exifinterface:exifinterface:1.3.7")

    val cameraXVersion = "1.4.2"
    implementation("androidx.camera:camera-core:$cameraXVersion")
    implementation("androidx.camera:camera-camera2:$cameraXVersion")
    implementation("androidx.camera:camera-lifecycle:$cameraXVersion")
    implementation("androidx.camera:camera-view:$cameraXVersion")
    implementation("androidx.camera:camera-video:$cameraXVersion")
    implementation("androidx.camera:camera-extensions:$cameraXVersion")

    // Quét QR thật bằng mô hình đóng gói trong ứng dụng.
    implementation("com.google.mlkit:barcode-scanning:17.3.0")
}
