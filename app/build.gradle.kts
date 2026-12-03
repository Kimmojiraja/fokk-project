import java.util.Base64
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Inject multi-org Fokk AI & Search API keys from CI secrets, FOKK_AI_BUNDLE, local.properties, or gitignored .env
val mergedKeyProps: Map<String, String> = run {
    val map = mutableMapOf<String, String>()
    fun parseEnvLines(raw: String) {
        raw.lines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) return@forEach
            val eq = trimmed.indexOf('=')
            if (eq > 0) {
                val k = trimmed.substring(0, eq).trim()
                val v = trimmed.substring(eq + 1).trim().trim('"')
                if (k.isNotEmpty() && v.isNotEmpty()) map[k] = v
            }
        }
    }

    listOf(rootProject.file(".env"), rootProject.file("desktop/.env")).forEach { envFile ->
        if (envFile.exists()) {
            parseEnvLines(envFile.readText(Charsets.UTF_8))
        }
    }

    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) {
        val p = Properties()
        localFile.inputStream().use { p.load(it) }
        p.stringPropertyNames().forEach { k ->
            val v = p.getProperty(k)?.trim().orEmpty()
            if (v.isNotEmpty()) map[k] = v
        }
    }

    val bundleRaw = System.getenv("FOKK_AI_BUNDLE")?.trim().orEmpty()
    if (bundleRaw.isNotEmpty()) {
        val decoded = runCatching {
            String(Base64.getDecoder().decode(bundleRaw), Charsets.UTF_8)
        }.getOrNull()
        if (!decoded.isNullOrBlank() && decoded.contains("=")) {
            parseEnvLines(decoded)
        } else {
            parseEnvLines(bundleRaw)
        }
    }
    map
}

fun resolveKey(vararg names: String): String {
    for (n in names) {
        val envVal = System.getenv(n)?.trim()
        if (!envVal.isNullOrEmpty()) return envVal.replace("\\", "\\\\").replace("\"", "\\\"")
        val propVal = mergedKeyProps[n]?.trim()
        if (!propVal.isNullOrEmpty()) return propVal.replace("\\", "\\\\").replace("\"", "\\\"")
    }
    return ""
}

android {
    namespace = "com.adshield.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.adshield.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 334
        versionName = "2.5.4"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "FOKK_AI_KEY", "\"${resolveKey("FOKK_AI_KEY")}\"")
        buildConfigField("String", "FOKK_AI_GROQ_KEYS", "\"${resolveKey("FOKK_AI_GROQ_KEYS", "GROQ_API_KEYS")}\"")
        buildConfigField("String", "FOKK_AI_GITHUB_KEY", "\"${resolveKey("FOKK_AI_GITHUB_KEY", "GITHUB_MODELS_API_KEY")}\"")
        buildConfigField("String", "FOKK_AI_MISTRAL_KEYS", "\"${resolveKey("FOKK_AI_MISTRAL_KEYS", "MISTRAL_API_KEYS")}\"")
        buildConfigField("String", "FOKK_AI_ZHIPU_KEY", "\"${resolveKey("FOKK_AI_ZHIPU_KEY", "ZHIPU_API_KEY")}\"")
        buildConfigField("String", "FOKK_AI_OPENROUTER_KEY", "\"${resolveKey("FOKK_AI_OPENROUTER_KEY", "OPENROUTER_API_KEY")}\"")
        buildConfigField("String", "FOKK_AI_TAVILY_KEY", "\"${resolveKey("FOKK_AI_TAVILY_KEY", "TAVILY_API_KEY")}\"")
        buildConfigField("String", "FOKK_AI_TINYFISH_KEY", "\"${resolveKey("FOKK_AI_TINYFISH_KEY", "TINYFISH_API_KEY")}\"")
        buildConfigField("String", "FOKK_AI_GNEWS_KEYS", "\"${resolveKey("FOKK_AI_GNEWS_KEYS", "GNEWS_API_KEY")}\"")
        buildConfigField("String", "FOKK_AI_NEWSAPI_KEY", "\"${resolveKey("FOKK_AI_NEWSAPI_KEY", "NEWS_API_KEY")}\"")
        buildConfigField("String", "FOKK_AI_NEWSDATA_KEY", "\"${resolveKey("FOKK_AI_NEWSDATA_KEY", "NEWS_DATA_API_KEY")}\"")
        buildConfigField("String", "FOKK_AI_CURRENTS_KEY", "\"${resolveKey("FOKK_AI_CURRENTS_KEY", "CURRENTS_API_KEY")}\"")
        buildConfigField("String", "FOKK_AI_RELAY_URL", "\"${resolveKey("FOKK_AI_RELAY_URL", "FOKK_RELAY_URL")}\"")
        buildConfigField("String", "FOKK_AI_RELAY_TOKEN", "\"${resolveKey("FOKK_AI_RELAY_TOKEN", "FOKK_RELAY_TOKEN")}\"")
    }

    signingConfigs {
        create("permanentDebug") {
            storeFile = file("${project.rootDir}/keystore/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            signingConfig = signingConfigs.getByName("permanentDebug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            isDebuggable = true
            signingConfig = signingConfigs.getByName("permanentDebug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf("-Xskip-metadata-version-check")
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.lifecycle:lifecycle-service:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("androidx.cardview:cardview:1.0.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("androidx.webkit:webkit:1.10.0")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    // Brave adblock-rust Native JNI Content Blocker
    implementation("io.github.mlm-games:adblock:0.1.3")
    // Zero-permission lightweight QR / Barcode scanner
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
    // On-device Mozilla Readability article extractor + Jsoup DOM parser (zero API cost)
    implementation("net.dankito.readability4j:readability4j:1.0.8")
    implementation("org.jsoup:jsoup:1.17.2")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}

// Disable AAR metadata compileSdk checks for external native JNI wrappers
tasks.matching { it.name.contains("AarMetadata") }.configureEach {
    enabled = false
}

// Fokk VPN v2.5.7 Release

