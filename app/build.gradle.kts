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
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    sourceSets.getByName("main").assets.directories.add(rootProject.file("docs/test-data").path)

}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.ext.junit)
    implementation(libs.material)
    implementation(libs.play.services.tasks)
    implementation(libs.sqlite)
    testImplementation(libs.junit)
    testImplementation("org.mockito:mockito-core:5.14.2")
    androidTestImplementation("org.mockito:mockito-android:5.14.2")

    implementation(libs.mlkit.text.recognition)
    implementation(libs.sqlite.framework)

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
}

tasks.withType<Test>().configureEach {
    // Skip AllTests here so the tests do not run twice.
    exclude("**/AllTests.class")
}
