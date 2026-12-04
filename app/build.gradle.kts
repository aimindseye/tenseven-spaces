import java.security.KeyStore
import java.security.MessageDigest
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kover)
}
// Release signing, same scheme as tenseven-launcher. The key never lives in this repository: either a
// keystore.properties file at the repository root (git-ignored) with storeFile, storePassword, keyAlias and
// keyPassword, or the environment variables TENSEVEN_KEYSTORE, TENSEVEN_KEYSTORE_PASSWORD, TENSEVEN_KEY_ALIAS and
// TENSEVEN_KEY_PASSWORD. With neither, the release build is left unsigned. See README.md.
val keystoreProperties =
    Properties().apply {
        val file = rootProject.file("keystore.properties")
        if (file.isFile) file.inputStream().use { load(it) }
    }

fun signingValue(
    property: String,
    variable: String,
): String? = (keystoreProperties.getProperty(property) ?: System.getenv(variable))?.takeIf { it.isNotBlank() }

val releaseStoreFile = signingValue("storeFile", "TENSEVEN_KEYSTORE")
val releaseStorePassword = signingValue("storePassword", "TENSEVEN_KEYSTORE_PASSWORD")
val releaseKeyAlias = signingValue("keyAlias", "TENSEVEN_KEY_ALIAS")
val releaseKeyPassword = signingValue("keyPassword", "TENSEVEN_KEY_PASSWORD")
val releaseSigned =
    releaseStoreFile != null && releaseStorePassword != null && releaseKeyAlias != null && releaseKeyPassword != null

android {
    namespace = "io.github.aimindseye.tenseven.spaces"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.aimindseye.tenseven.spaces"
        minSdk = 34
        targetSdk = 36
        // tools/build-release.sh passes -Ptenseven.versionName and -Ptenseven.versionCode for a release.
        versionCode = (project.findProperty("tenseven.versionCode") as String?)?.toInt() ?: 1
        versionName = (project.findProperty("tenseven.versionName") as String?) ?: "0.1.0"
    }

    signingConfigs {
        if (releaseSigned) {
            create("release") {
                storeFile = file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            if (releaseSigned) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        allWarningsAsErrors = true
    }

    buildFeatures {
        compose = true
    }

    lint {
        checkTestSources = false
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.compose.foundation)

    testImplementation(libs.junit)
}

/** The upload certificate registered in the Android Developer Console (the TenSeven key); override with TENSEVEN_CERT_SHA256. */
val registeredTensevenCertificateSha256 =
    System.getenv("TENSEVEN_CERT_SHA256")?.lowercase()?.takeIf { it.isNotBlank() }
        ?: "9b2047390e5aa77537b8e8875cdfd3c2c72d0a0715e172a7f77457fc4300f292"

// CI assembles unsigned candidates. When real signing credentials are supplied, fail before packaging if they do
// not belong to the registered TenSeven release key.
if (releaseSigned) {
    val verifyRegisteredReleaseKey by tasks.registering {
        group = "verification"
        description = "Verify the signing keystore matches the registered TenSeven certificate"
        doLast {
            val file = rootProject.file(releaseStoreFile!!)
            check(file.isFile) { "Signing keystore is missing" }
            val keystore = KeyStore.getInstance(file, releaseStorePassword!!.toCharArray())
            val certificate = keystore.getCertificate(releaseKeyAlias!!) ?: error("Release key alias was not found")
            val actual =
                MessageDigest
                    .getInstance("SHA-256")
                    .digest(certificate.encoded)
                    .joinToString("") { "%02x".format(it.toInt() and 0xff) }
            check(actual == registeredTensevenCertificateSha256) {
                "Wrong release signing certificate: expected the registered SHA-256; got $actual"
            }
            println("Registered TenSeven signing certificate verified: $actual")
        }
    }
    tasks.matching { it.name in setOf("packageRelease", "signReleaseBundle") }.configureEach {
        dependsOn(verifyRegisteredReleaseKey)
    }
}
