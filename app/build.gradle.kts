import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.FileInputStream
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.io.BufferedReader
import java.util.GregorianCalendar
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    id("com.google.devtools.ksp")
    alias(libs.plugins.kotlin.compose)
//    kotlin("plugin.serialization") version "2.3.10"
    alias(libs.plugins.jetbrains.kotlin.serialization)
}

buildscript {
    dependencies {
        classpath(libs.okhttp)
    }
}

/*
keytool -genkey -v -keystore key.jks -alias key0 -keyalg RSA -keysize 2048 -validity 10000 -keypass xxxxxx -storepass xxxxxx
 */
var keystoreProperties = Properties()
if (rootProject.file("../keys/keystore.properties").exists()) {
    var keystorePropertiesFile = rootProject.file("../keys/keystore.properties")
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
} else {
    keystoreProperties["keyAlias"] = "0"
    keystoreProperties["keyPassword"] = "password"
    keystoreProperties["storeFile"] = "key.jsk"
    keystoreProperties["storePassword"] = "password"
    keystoreProperties["imgPassword"] = "password"
}

fun releaseTime(): String = SimpleDateFormat("yyMMddHHmm").format(Date())
fun versionCode(): Int {
    val taskNames = gradle.startParameter.taskNames
    val isDebugBuild = taskNames.any { it.contains("debug", true) || it.contains("Debug") }
    return if (isDebugBuild) {
        1
    } else {
        ((Date().time - GregorianCalendar(2025, 0, 1, 0, 0, 0).time.time) / 1000).toInt()
    }
}
fun commitNum(): String {
    val resultArray = "git describe --always".execute().text().trim().split("-")
    return resultArray[resultArray.size - 1]
}

fun String.execute(): Process {
    val runtime = Runtime.getRuntime()
    val command = arrayOf("/bin/bash", "-c", this)
    return runtime.exec(command)
}

fun Process.text(): String {
    val inputStream = this.inputStream
    val insReader = InputStreamReader(inputStream)
    val bufReader = BufferedReader(insReader)
    var output = ""
    val line = bufReader.readLine()
    output += line
    return output
}

android {
    namespace = "org.knightingal.flow1000.client"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    signingConfigs {
        getByName("debug") {
            keyAlias = keystoreProperties["keyAlias"] as String
            keyPassword = keystoreProperties["keyPassword"] as String
            storeFile = file(keystoreProperties["storeFile"] as String)
            storePassword = keystoreProperties["storePassword"] as String
        }
        create("release") {
            keyAlias = keystoreProperties["keyAlias"] as String
            keyPassword = keystoreProperties["keyPassword"] as String
            storeFile = file(keystoreProperties["storeFile"] as String)
            storePassword = keystoreProperties["storePassword"] as String
        }
    }

    defaultConfig {
        applicationId = "org.knightingal.flow1000.client"
        minSdk = 26
        targetSdk = 37
        versionName = "${releaseTime()}-${commitNum()}"
        versionCode = versionCode()

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ndk {
            // Filter for architectures supported by Flutter
            abiFilters += listOf("armeabi-v7a", "arm64-v8a", "x86_64")
        }
    }

    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName("debug")
            buildConfigField("String", "PASSWORD", "\""+keystoreProperties["imgPassword"] as String+"\"")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("String", "PASSWORD", "\""+keystoreProperties["imgPassword"] as String+"\"")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
        dataBinding = true
        compose = true
    }
}

class ReleaseUploadLastAction : Action<Task> {
    override fun execute(t: Task) {
        println("do releaseUpload")
        val target = "${layout.buildDirectory.get()}/outputs/apk/release/app-release.apk"
        println(target)
        val client: OkHttpClient = OkHttpClient().newBuilder().build()
        val body = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart(
                "file", target,
                File(target).asRequestBody("application/octet-stream".toMediaTypeOrNull())
            )
            .build()
        val request = Request.Builder()
            .url("http://localhost:8000/apkConfig/upload")
            .method("POST", body)
            .build()
        val response = client.newCall(request).execute()
        println("${response.code}  ${response.body.string()}")
    }
}

val releaseUploadLastAction = ReleaseUploadLastAction()

class ReleaseUploadAction : Action<Task> {
    override fun execute(t: Task) {
        t.dependsOn("assembleRelease")
        t.doLast(releaseUploadLastAction)
    }
}

val releaseUploadAction = ReleaseUploadAction()

tasks.register("releaseUpload", releaseUploadAction)

dependencies {
    implementation(libs.gson)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.guava)
    implementation(libs.flexbox)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    // If this project uses any Kotlin source, use Kotlin Symbol Processing (KSP)
    // See Add the KSP plugin to your project
    ksp(libs.androidx.room.compiler)
    // If this project only uses Java source, use the Java annotationProcessor
    // No additional plugins are necessary
    annotationProcessor(libs.androidx.room.compiler)
    // optional - Kotlin Extensions and Coroutines support for Room
    implementation(libs.androidx.room.ktx)
    // optional - Test helpers
    testImplementation(libs.androidx.room.testing)
    // optional - Paging 3 Integration
    implementation(libs.androidx.room.paging)

    // android default dependencies
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)

    implementation("androidx.webkit:webkit:1.8.0")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(libs.io.coil.kt.coil3.coil.compose)
    implementation(libs.io.coil.kt.coil3.coil.network.okhttp)

    implementation("io.github.awxkee:avif-coder:3.0.0") // or any version above picker from release tags
    implementation("io.github.awxkee:avif-coder-coil:3.0.0") // or any version above picker from release tags
    implementation(libs.androidx.compose.foundation.layout)

    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.material3.adaptive.navigation3)
    implementation(libs.kotlinx.serialization.core)

    val paging_version = "3.5.3"

    // Needed for Android Views and LiveData. Optional if only using
    // paging-compose
    implementation("androidx.paging:paging-runtime:$paging_version")
    // Needed to collect PagingData flows in Jetpack Compose
    implementation("androidx.paging:paging-compose:$paging_version")
    // Needed to test PagingSource and PagingData transformations in isolation
    testImplementation("androidx.paging:paging-testing:$paging_version")
}