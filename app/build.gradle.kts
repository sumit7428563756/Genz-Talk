 plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.hilt)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.genz.genztalks"
    compileSdk = 36

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
        resources {
            pickFirsts += "META-INF/versions/9/OSGI-INF/MANIFEST.MF"
        }
    }

    defaultConfig {
        applicationId = "com.genz.genztalks"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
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
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.lifecycle.process)
    implementation(libs.firebase.messaging)
    implementation(libs.swiperefreshlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation(libs.hilt.android)
    annotationProcessor(libs.hilt.compiler)


    // Retrofit
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
// OkHttp (logging)
    implementation("com.squareup.okhttp3:logging-interceptor:5.3.2")
    implementation("com.squareup.retrofit2:converter-scalars:3.0.0")
// Lifecycle (MVVM)
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.10.0")
    implementation("androidx.lifecycle:lifecycle-livedata:2.10.0")
// RecyclerView (if list API)
    implementation("androidx.recyclerview:recyclerview:1.4.0")
    implementation("me.relex:circleindicator:2.1.6")

//    implementation("com.makeramen:roundedimageview:2.3.0")

    //bottomSheet
    implementation("com.google.android.material:material:1.11.0")

    //coil
//    implementation("io.coil-kt:coil:2.5.0")


    // Image cropper
    implementation("com.github.yalantis:ucrop:2.2.8")


    //glide
    implementation("com.github.bumptech.glide:glide:5.0.5")
    annotationProcessor("com.github.bumptech.glide:compiler:5.0.5")


    //video Player
    implementation("androidx.media3:media3-exoplayer:1.9.1")
    implementation("androidx.media3:media3-ui:1.9.1")
    implementation("androidx.media3:media3-datasource:1.9.1")
    implementation("androidx.media3:media3-datasource-okhttp:1.9.1")


    //zoom screen
    implementation("com.github.chrisbanes:PhotoView:2.3.0")

    //socket.io
    implementation("io.socket:socket.io-client:2.1.0") {
        exclude(group = "org.json", module = "json")
    }


    //webrtc
    implementation("io.getstream:stream-webrtc-android:1.3.10")


    //shimmer
    implementation("com.facebook.shimmer:shimmer:0.5.0")


    //razorpay
    implementation("com.razorpay:checkout:1.6.41")


}