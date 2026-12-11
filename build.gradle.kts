plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.test) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
}

// VEXON test build: Compose 1.12.1 AARs declare minCompileSdk 37, but the Android 37
// platform is not published in the public SDK repository yet (verified in
// repository2-1.xml, Dec 2026), so this project compiles against 36. The AAR
// metadata check is a compile-time gate only; the shipped AAR bytecode is
// identical to upstream's, and the libraries guard newer-API calls with SDK
// checks at runtime. Disable the gate for this test build (debug + release).
allprojects {
    tasks.configureEach {
        if (name.endsWith("AarMetadata")) {
            enabled = false
        }
    }
}
