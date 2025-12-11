plugins {
    id("com.android.application")
    //id("com.google.devtools.ksp")
    //id("com.google.dagger.hilt.android")
    id("maven-publish")
}

version = "0.9.x"

android {
    namespace = "com.rex.sms.hook"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.rex.sms.hook"

        minSdk = 24
        targetSdk = 36

        versionName = project.version.toString()
        versionCode = Integer.parseInt(ProcessBuilder("git", "rev-list", "--count", "HEAD")
            .directory(rootDir)
            .redirectOutput(ProcessBuilder.Redirect.PIPE)
            .start()
            .inputStream
            .bufferedReader()
            .readText()
            .trim())

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "WEBHOOK_URL", "null")
        buildConfigField("String", "WEBHOOK_PROVIDER", "null")
        buildConfigField("String", "SMS_RECIPIENT", "null")
        buildConfigField("String", "SMS_KEYWORDS", "null")

        if (providers.gradleProperty("webhookProvider").isPresent) {
            buildConfigField("String", "WEBHOOK_PROVIDER", "\"" + providers.gradleProperty("webhookProvider").get() + "\"")
        }
        if (providers.gradleProperty("webhookUrl").isPresent) {
            buildConfigField("String", "WEBHOOK_URL", "\"" + providers.gradleProperty("webhookUrl").get() + "\"")
        }
//        if (providers.gradleProperty("webhookDevUrl").isPresent) {
//            buildConfigField("String", "WEBHOOK_URL", "\"" + providers.gradleProperty("webhookDevUrl").get() + "\"")
//        }
        if (providers.gradleProperty("smsRecipient").isPresent) {
            buildConfigField("String", "SMS_RECIPIENT", "\"" + providers.gradleProperty("smsRecipient").get() + "\"")
        }
        if (providers.gradleProperty("smsKeywords").isPresent) {
            buildConfigField("String", "SMS_KEYWORDS", "\"" + providers.gradleProperty("smsKeywords").get() + "\"")
        }

        publishing {
            singleVariant("release") {
                publishApk()
            }
        }
    }

    signingConfigs {
        create("release") {}
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")

//            if (providers.gradleProperty("webhookUrl").isPresent &&
//                providers.gradleProperty("webhookProvider").isPresent) {
//                buildConfigField("String", "WEBHOOK_URL", "\"" + providers.gradleProperty("webhookUrl").get() + "\"")
//                buildConfigField("String", "WEBHOOK_PROVIDER", "\"" + providers.gradleProperty("webhookProvider").get() + "\"")
//            }
        }
        debug {
            versionNameSuffix = "-debug"
            if (providers.gradleProperty("webhookDevUrl").isPresent) {
                buildConfigField("String", "WEBHOOK_URL", "\"" + providers.gradleProperty("webhookDevUrl").get() + "\"")
            }
        }
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
    packaging {
        resources.excludes.add("META-INF/**")
    }
}

// BuildServer will provide the properties when release
if (providers.gradleProperty("signStoreFile").isPresent) {
    android.signingConfigs.getByName("release") {
        storeFile = rootProject.file(providers.gradleProperty("signStoreFile").get())
        storePassword = providers.gradleProperty("signStorePassword").get()
        keyAlias = providers.gradleProperty("signKeyAlias").get()
        keyPassword = providers.gradleProperty("signKeyPassword").get()
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    implementation("androidx.documentfile:documentfile:1.1.0")
    implementation("androidx.navigation:navigation-fragment:2.9.6")
    implementation("androidx.navigation:navigation-ui:2.9.6")
    implementation("androidx.preference:preference:1.2.1")
    implementation("androidx.startup:startup-runtime:1.2.0")
    implementation("androidx.work:work-runtime:2.11.0")
    implementation("com.google.android.material:material:1.13.0")
    implementation("com.google.code.gson:gson:2.13.2")
    //implementation("com.google.dagger:hilt-android:2.57.2")
    implementation("com.google.guava:guava:33.5.0-android")
    implementation("com.google.zxing:core:3.5.4")
    implementation("javax.inject:javax.inject:1")

    implementation(platform("com.squareup.okhttp3:okhttp-bom:5.3.1"))
    implementation("com.squareup.okhttp3:okhttp") // Use okhttp-bom

    //implementation("com.dingtalk.open:dingtalk-stream:1.3.12")
    //ksp("com.google.dagger:hilt-android-compiler:2.57.2")

    // kotlin-stdlib-jdk7 and kotlin-stdlib-jdk8 is now a part of kotlin-stdlib
    //implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk7:1.9.20")
    //implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8:1.9.20")

    implementation("org.slf4j:slf4j-api:2.0.17")
    implementation("com.github.tony19:logback-android:3.0.0")

    testImplementation("junit:junit:4.13.2")
    //testImplementation("androidx.test:core:1.5.0")
    //testImplementation("androidx.work:work-testing:2.11.0")
    //testImplementation("org.robolectric:robolectric:4.11")

    testImplementation("com.google.guava:guava:33.5.0-jre")
    testImplementation("com.squareup.okhttp3:mockwebserver3") // Use okhttp-bom
    //testImplementation("com.squareup.okhttp3:okhttp-tls") // Use okhttp-bom
    testImplementation("org.mockito:mockito-core:5.20.0")

    // Print log stdout for junit test
    testImplementation("ch.qos.logback:logback-core:1.5.21")
    testImplementation("ch.qos.logback:logback-classic:1.5.21")

    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test:rules:1.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    //androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("com.github.tony19:logback-android:3.0.0")
    androidTestImplementation("org.mockito:mockito-android:5.20.0")

    //androidTestImplementation("com.squareup.okhttp3:mockwebserver3") // Use okhttp-bom
}

//println("project.name: " + project.name)        // app
//println("project.group: " + project.group)      // rex-sms-hook
//println("project.version: " + project.version)  // 0.9.0.x
afterEvaluate {
    //println("components.names: " + components.names)
    publishing {
        publications {
            create<MavenPublication>("release") {
                groupId = "rex"
                artifactId = "sms-hook"
                from(components["release"])
            }
        }
        repositories {
            maven { url = uri(rootProject.file("release")) }
        }
    }
}
