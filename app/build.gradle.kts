import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.abosmra.app"
    compileSdk = 36

    defaultConfig {
        // لا تغيّر applicationId: التطبيق يُحدَّث فوق النسخة المثبتة عند المستخدم.
        applicationId = "com.abosmra.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 3
        versionName = "3.0"
        vectorDrawables.useSupportLibrary = true
    }

    // لا تغيّر مفتاح التوقيع: نفس التوقيع شرط لتثبيت التحديث دون فقدان البيانات.
    signingConfigs {
        create("abosmra") {
            storeFile = file("abosmra.keystore")
            storePassword = "abosmra123"
            keyAlias = "abosmra"
            keyPassword = "abosmra123"
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("abosmra")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("abosmra")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    androidResources {
        // التطبيق عربي فقط: لا داعي لترجمات المكتبات الأخرى داخل الـ APK
        localeFilters += listOf("ar")
    }

    sourceSets {
        // مخططات Room تُستعمل في اختبار الترحيل. اختبارات Robolectric تقرأ أصول النسخة debug فقط،
        // ولذلك تُضاف هنا (نسخة الإصدار النهائية لا تحتويها).
        getByName("debug").assets.srcDir("$projectDir/schemas")
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.maxHeapSize = "2g"
                it.systemProperty("robolectric.logging", "stdout")
            }
        }
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = true
        // ObsoleteSdkInt: مجلد الأيقونة التكيفية mipmap-anydpi-v26 هو الشكل الرسمي الذي لا يعمل بدونه الربط مع aapt2
        disable += setOf("MissingTranslation", "GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion", "OldTargetApi", "ObsoleteSdkInt")
    }

    packaging {
        resources.excludes += setOf("/META-INF/{AL2.0,LGPL2.1}", "/META-INF/*.version", "DebugProbesKt.bin")
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        freeCompilerArgs.addAll(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
            "-opt-in=androidx.compose.animation.ExperimentalSharedTransitionApi",
            "-opt-in=androidx.compose.ui.ExperimentalComposeUiApi"
        )
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.generateKotlin", "true")
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.splashscreen)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.profileinstaller)

    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.foundation)
    implementation(libs.compose.animation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
    debugImplementation(libs.compose.ui.test.manifest)

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.json)
    testImplementation(libs.robolectric)
    testImplementation(libs.room.testing)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.junit)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
}

roborazzi {
    outputDir.set(file("$rootDir/docs/screenshots"))
}
