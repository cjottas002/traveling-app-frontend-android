import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification
import org.gradle.testing.jacoco.tasks.JacocoReport
import java.math.BigDecimal
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.serialization)
    jacoco
}

val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.isFile) {
        localPropertiesFile.inputStream().use(::load)
    }
}

fun localProperty(name: String, defaultValue: String): String =
    localProperties.getProperty(name) ?: defaultValue

fun gradleProperty(name: String, defaultValue: String): String =
    providers.gradleProperty(name).orElse(defaultValue).get()

fun String.asBuildConfigString(): String =
    "\"${replace("\\", "\\\\").replace("\"", "\\\"")}\""

android {
    namespace = "org.example.travelingapp"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "org.example.travelingapp"
        minSdk = 29
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            buildConfigField(
                "String",
                "BACKEND_BASE_URL",
                localProperty("traveling.debug.backend.baseUrl", "http://10.0.2.2:5090/").asBuildConfigString()
            )
            buildConfigField(
                "String",
                "MOCK_BASE_URL",
                localProperty(
                    "traveling.debug.mock.baseUrl",
                    "https://01394d44-8918-4a1d-8059-629c50c25e87.mock.pstmn.io/"
                ).asBuildConfigString()
            )
        }
        release {
            buildConfigField(
                "String",
                "BACKEND_BASE_URL",
                gradleProperty("traveling.release.backend.baseUrl", "http://10.0.2.2:5090/").asBuildConfigString()
            )
            buildConfigField(
                "String",
                "MOCK_BASE_URL",
                gradleProperty(
                    "traveling.release.mock.baseUrl",
                    "https://01394d44-8918-4a1d-8059-629c50c25e87.mock.pstmn.io/"
                ).asBuildConfigString()
            )
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_11)
    }
}

dependencies {
    // Hilt
    implementation(libs.hilt.android)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.hilt.work)
    ksp(libs.hilt.compiler)
    ksp(libs.androidx.hilt.work.compiler)

    // WorkManager
    implementation(libs.androidx.work.runtime)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Navigation
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.serialization.json)

    // Adaptive / WindowSizeClass
    implementation(libs.androidx.material3.window.size)

    // DataStore
    implementation(libs.androidx.datastore.preferences)

    // Retrofit
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.okhttp)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.ui.text.google.fonts)
    implementation(libs.material.icons.extended)

    // Images and animations
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.lottie.compose)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

val jacocoExclusions = listOf(
    "**/R.class",
    "**/R$*.class",
    "**/BuildConfig.*",
    "**/Manifest*.*",
    "**/*Test*.*",
    "**/*\$Companion*.*",
    "**/*\$Lambda$*.*",
    "**/*\$inlined$*.*",
    "**/*\$serializer*.*",
    "**/di/**",
    "**/hilt_aggregated_deps/**",
    "**/*Hilt*.*",
    "**/*_Factory*.*",
    "**/*_MembersInjector*.*",
    // UI/presentation and Android framework adapters are validated by UI/instrumented tests.
    "**/ui/**",
    "**/*MainActivity*.*",
    "**/TravelingApp*.*",
    "**/data/local/*DataStore*.*",
    "**/data/local/AppDatabase*.*",
    "**/data/local/DatabaseSeeder*.*",
    "**/data/local/daos/**",
    "**/data/remote/network/AndroidNetworkChecker*.*"
)

val mainSources = listOf(
    "$projectDir/src/main/java",
    "$projectDir/src/main/kotlin"
)
val buildDirFile = layout.buildDirectory.get().asFile
val jacocoClassDirectories = files(
    fileTree("$buildDirFile/intermediates/classes/debug/transformDebugClassesWithAsm/dirs") {
        exclude(jacocoExclusions)
    },
    fileTree("$buildDirFile/tmp/kotlin-classes/debug") {
        exclude(jacocoExclusions)
    },
    fileTree("$buildDirFile/intermediates/javac/debug/compileDebugJavaWithJavac/classes") {
        exclude(jacocoExclusions)
    },
    fileTree("$buildDirFile/intermediates/javac/debug/classes") {
        exclude(jacocoExclusions)
    }
)
val minimumLineCoverage = providers
    .gradleProperty("quality.minLineCoverage")
    .map(String::toBigDecimal)
    .orElse(BigDecimal("0.08"))

tasks.register<JacocoReport>("jacocoTestReport") {
    group = "verification"
    description = "Generates JaCoCo coverage report for Debug unit tests."
    dependsOn("testDebugUnitTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }

    classDirectories.setFrom(jacocoClassDirectories)
    sourceDirectories.setFrom(files(mainSources))
    additionalSourceDirs.setFrom(files(mainSources))
    executionData.setFrom(
        fileTree(buildDirFile) {
            include(
                "jacoco/testDebugUnitTest.exec",
                "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec",
                "outputs/code_coverage/debugAndroidTest/connected/**/*.ec"
            )
        }
    )
}

tasks.register<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    group = "verification"
    description = "Fails build if Debug unit test coverage is below configured threshold."
    dependsOn("jacocoTestReport")

    classDirectories.setFrom(jacocoClassDirectories)
    sourceDirectories.setFrom(files(mainSources))
    executionData.setFrom(
        fileTree(buildDirFile) {
            include(
                "jacoco/testDebugUnitTest.exec",
                "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec",
                "outputs/code_coverage/debugAndroidTest/connected/**/*.ec"
            )
        }
    )

    violationRules {
        rule {
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = minimumLineCoverage.get()
            }
        }
    }
}

tasks.named("check") {
    dependsOn("jacocoTestReport", "jacocoTestCoverageVerification")
}
