import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
    id("com.google.dagger.hilt.android")
    id("org.jetbrains.kotlin.plugin.serialization")
}

val versionPropsFile = rootProject.file("version.properties")
val versionProps = Properties().apply {
    if (versionPropsFile.exists()) {
        versionPropsFile.inputStream().use { load(it) }
    }
}
val releaseVersionCode = versionProps.getProperty("VERSION_CODE", "20001").toInt()
val releaseVersionName = versionProps.getProperty("VERSION_NAME", "2.0.1")
val releaseStorePassword = providers.environmentVariable("RELEASE_STORE_PASSWORD").orNull
    ?: providers.gradleProperty("RELEASE_STORE_PASSWORD").orNull
val releaseKeyPassword = providers.environmentVariable("RELEASE_KEY_PASSWORD").orNull
    ?: providers.gradleProperty("RELEASE_KEY_PASSWORD").orNull
val releaseKeyAlias = providers.environmentVariable("RELEASE_KEY_ALIAS").orNull
    ?: providers.gradleProperty("RELEASE_KEY_ALIAS").orNull
    ?: "tourisainkey"

fun nextPatchVersion(versionName: String): String {
    val parts = versionName.split(".").map { it.toIntOrNull() ?: 0 }.toMutableList()
    while (parts.size < 3) parts += 0
    parts[2] = parts[2] + 1
    return "${parts[0]}.${parts[1]}.${parts[2]}"
}

android {
    namespace = "com.tourisain.weijian"
    compileSdk = 36

    configurations.all {
        exclude(group = "org.jetbrains", module = "annotations-java5")
    }

    defaultConfig {
        applicationId = "com.tourisain.weijian"
        minSdk = 26
        targetSdk = 36
        versionCode = releaseVersionCode
        versionName = releaseVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        create("release") {
            storeFile = file("D:/bianchen/xiangmu/tourisain")
            storePassword = releaseStorePassword
            keyAlias = releaseKeyAlias
            keyPassword = releaseKeyPassword
            enableV1Signing = false
            enableV2Signing = true
            enableV3Signing = true
            enableV4Signing = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    testOptions {
        unitTests {
            // 让 android.util.Log 等框架桩方法在 JVM 单测中返回默认值而非抛 RuntimeException
            isReturnDefaultValues = true
        }
    }
}

dependencies {
    // Core
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // CommonMark 解析器（intellij-markdown，GFM 方言）。
    // 正文摘要的行内标记剥离交给它按 CommonMark 语义处理：
    // 转义、行内代码、链接、图片 alt、表格单元格都不再靠自研正则。
    implementation("org.jetbrains:markdown:0.7.0")

    // Hilt
    implementation("com.google.dagger:hilt-android:2.51.1")
    kapt("com.google.dagger:hilt-android-compiler:2.51.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")

    // Coil
    implementation("io.coil-kt:coil-compose:2.5.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")

    // WorkManager
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    // Biometric
    implementation("androidx.biometric:biometric:1.1.0")

    // Networking
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Additional Dependencies
    implementation("androidx.compose.material:material")
    implementation("androidx.datastore:datastore-preferences:1.0.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("androidx.compose.ui:ui-text-google-fonts")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    // 使用项目已有的 Material Icons

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.06.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

kapt {
    correctErrorTypes = true
    arguments {
        arg("room.schemaLocation", "$projectDir/schemas")
        arg("room.incremental", "true")
    }
}

/**
 * release 构建成功后归档发行产物到根目录 release/。
 * R8 mapping 必须留档——没有 mapping 后续线上崩溃无法反查行号。
 * 同时只保留最近 KEEP_RELEASES 组产物，避免 release/ 无限膨胀（历史遗留曾堆到 5.8 GB）。
 */
val KEEP_RELEASES = 5

fun archiveReleaseArtifacts(version: String) {
    val releaseDir = rootProject.file("release")
    val apkDir = layout.buildDirectory.dir("outputs/apk/release").get().asFile
    val mappingDir = layout.buildDirectory.dir("outputs/mapping/release").get().asFile
    val apk = File(apkDir, "app-release.apk")
    if (!apk.exists()) return
    releaseDir.mkdirs()

    val artifacts = listOf(
        apk to "weijian-$version-release.apk",
        File(apkDir, "app-release.apk.idsig") to "weijian-$version-release.apk.idsig",
        File(apkDir, "output-metadata.json") to "weijian-$version-output-metadata.json",
        File(mappingDir, "mapping.txt") to "weijian-$version-mapping.txt",
        File(mappingDir, "usage.txt") to "weijian-$version-r8-usage.txt",
        File(mappingDir, "seeds.txt") to "weijian-$version-r8-seeds.txt",
        File(mappingDir, "resources.txt") to "weijian-$version-r8-resources.txt",
        File(mappingDir, "configuration.txt") to "weijian-$version-r8-configuration.txt"
    )
    artifacts.forEach { (src, name) ->
        if (src.exists()) src.copyTo(File(releaseDir, name), overwrite = true)
    }

    // 清理过老的发行组（按版本号倒序保留 KEEP_RELEASES 组）
    releaseDir.listFiles { f -> f.name.startsWith("weijian-") && f.name.endsWith("release.apk") }
        ?.sortedByDescending { it.name }
        ?.drop(KEEP_RELEASES)
        ?.forEach { old ->
            val versionTag = old.name.removePrefix("weijian-").removeSuffix("-release.apk")
            releaseDir.listFiles { f -> f.name.contains(versionTag) }?.forEach { it.delete() }
        }
}

gradle.taskGraph.afterTask {
    if (name in setOf("assembleRelease", "bundleRelease") && state.failure == null) {
        archiveReleaseArtifacts(releaseVersionName)
        if (versionPropsFile.exists()) {
            val nextProps = Properties().apply {
                setProperty("VERSION_CODE", (releaseVersionCode + 1).toString())
                setProperty("VERSION_NAME", nextPatchVersion(releaseVersionName))
            }
            versionPropsFile.writer().use { writer ->
                nextProps.store(writer, "Auto-updated after successful release build")
            }
        }
    }
}
