plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "com.prictice.intelligentrecipe"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.prictice.intelligentrecipe"
        minSdk = 33
        targetSdk = 35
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    implementation(libs.kotlinx.coroutines.core)
    // Hilt for Dependency Injection
    implementation(libs.hilt.android)
    implementation(libs.androidx.room.compiler)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // ViewModel & Coroutines
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.kotlinx.coroutines.core.v180)
    implementation(libs.kotlinx.coroutines.android.v180)

    // Room for Database
    implementation(libs.androidx.room.runtime.v261)
    implementation(libs.androidx.room.ktx.v261)
    ksp(libs.androidx.room.compiler.v261)

    // Retrofit for Networking
    implementation(libs.retrofit2.retrofit)
    implementation(libs.okhttp3.okhttp)
    implementation(libs.logging.interceptor) // 日志拦截器，只保留一个


// 添加 Gson 核心库
    implementation(libs.gson)
// 添加 Retrofit 的 Gson 转换器
    implementation(libs.converter.gson)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    //获取图片
    implementation(libs.coil.compose)
    //导航
    implementation(libs.androidx.navigation.compose)
    //序列化
    implementation(libs.kotlinx.serialization.json)

    //图标
    implementation(libs.androidx.material.icons.extended)
    // 4. 日志拦截器（可选，调试网络请求）
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)

    // 核心：对应 androidx.datastore.preferences 相关包（包括 preferencesDataStore、Preferences、stringPreferencesKey、edit 等）
    implementation(libs.androidx.datastore.preferences)

    // 核心：对应 androidx.datastore.core.DataStore 包
    implementation(libs.androidx.datastore.core)

    // 必须：DataStore 所有操作都是挂起函数，依赖协程
    implementation(libs.kotlinx.coroutines.android.v190)

    implementation(libs.converter.scalars)

}
configurations.all {
    // 强制全局排除引起冲突的旧库
    exclude(group = "com.intellij", module = "annotations")

    // 强制统一 JetBrains 注解版本
    resolutionStrategy.eachDependency {
        if (requested.group == "org.jetbrains" && requested.name == "annotations") {
            useVersion("23.0.0")
        }
    }
}