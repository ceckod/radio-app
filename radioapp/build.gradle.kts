import java.io.File
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
}

// Резултатът се строи в папката, която очаква GitHub workflow-ът
layout.buildDirectory.set(file("${rootDir}/openopenradiomobile/build"))

android {
    namespace = "bg.moeto.radio"
    compileSdk = 37

    defaultConfig {
        applicationId = "bg.moeto.radio"
        minSdk = 24
        targetSdk = 36
        versionCode = 200
        versionName = "3.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    dependenciesInfo {
        includeInApk = false
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.webkit)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.hls)
    implementation(libs.androidx.media3.session)
    implementation(libs.guava)
}

// Копира APK-то на AutoRecord до радио APK-то, за да излязат в един и същ артефакт
val autoRecordApkDir = rootProject.layout.projectDirectory.dir("autorecord/build/outputs/apk/debug").asFile
val radioApkDir = layout.buildDirectory.dir("outputs/apk/debug").get().asFile

val collectAutoRecord = tasks.register("collectAutoRecord") {
    dependsOn(":autorecord:assembleDebug")
    doLast {
        radioApkDir.mkdirs()
        autoRecordApkDir.listFiles { f -> f.extension == "apk" }?.forEach { apk ->
            apk.copyTo(File(radioApkDir, apk.name), overwrite = true)
        }
    }
}
tasks.matching { it.name == "assembleDebug" }.configureEach {
    finalizedBy(collectAutoRecord)
}
