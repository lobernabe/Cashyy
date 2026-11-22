plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "ca.umanitoba.comp3350.cashyy"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ca.umanitoba.comp3350.cashyy"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "ca.umanitoba.comp3350.cashyy.TestRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        animationsDisabled = true
    }

    sourceSets.getByName("main").assets.directories.add(rootProject.file("docs/test-data").path)

}

dependencies {
    implementation(libs.sqlite)
    implementation(libs.sqlite.framework)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.espresso.intents)

    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.play.services.tasks)

    testImplementation(libs.junit)
    testImplementation(libs.mockito.core)

    implementation(libs.mlkit.text.recognition)
}

tasks.withType<Test>().configureEach {
    jvmArgs("-XX:+EnableDynamicAgentLoading")
    // Skip AllTests here so the tests do not run twice.
    exclude("**/AllTests.class")
}

tasks.register("verifyIteration2") {
    group = "verification"
    description = "Runs JVM tests, device integration/UI tests, lint, and builds the app."
    dependsOn("testDebugUnitTest", "connectedDebugAndroidTest", "lintDebug", "assembleDebug")
}
