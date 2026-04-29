import java.text.SimpleDateFormat
import java.util.Date

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("org.jetbrains.kotlin.kapt")
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.example.testnavigation"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.testnavigation"
        minSdk = 29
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

    buildFeatures {
        compose = true
        viewBinding = true
    }

//    composeOptions {
//        kotlinCompilerExtensionVersion = libs.versions.composeCompiler.get()
//    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.google.material)
    implementation(libs.androidx.fragment.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Navigation
    val nav_version = "2.8.9"
    implementation("androidx.navigation:navigation-fragment-ktx:$nav_version")
    implementation("androidx.navigation:navigation-ui-ktx:$nav_version")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // Hilt
    implementation(libs.hilt.android)
    kapt(libs.hilt.android.compiler)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(project(":zxlibrary"))
//    implementation("com.github.qq632940642:zxLibrary:v1.0.0")
}

kapt {
    correctErrorTypes = true
    useBuildCache = true
}


tasks.register<Delete>("myCleanTask") {
    group = "MyCustomClean"
    description = "自定义清理任务"
    // 依赖系统的 clean 任务，先执行 系统clean 再执行自定义的清理。
    dependsOn(tasks.clean)
    // delete函数传入一个数组
    delete(
        layout.buildDirectory
    )

    doLast {
        println("自定义清理任务执行完成了。\n我对你的敬仰如滔滔江水连绵不绝。")
    }
}

// 自定义打包任务：打包 Debug 版 APK
tasks.register("MyDebug") {
    group = "MyPackage"
    description = "打包Debug版本APK"

    // 核心：依赖这两个任务 → 先执行 clean，再执行 assembleDebug
    dependsOn("assembleDebug")

    doLast {
        println("打包成功")
        println("APK 输出路径：app/build/outputs/apk/debug/")
        println("关外诸侯，布视之如草芥。儿愿提虎狼之师，尽斩其首，悬于东门。")
    }
}

tasks.register("copyApkWithDate") {
    dependsOn("assembleDebug")
    doLast {
        // 1. 复制 APK 并重命名
        val dateStr = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
        val sourceFile = file("build/outputs/apk/debug/app-debug.apk")
        val targetDir = project.rootDir
        val targetFile = file("${targetDir}/TestNavigation_${dateStr}.apk")
        sourceFile.copyTo(targetFile, overwrite = true)
        println("APK copied to: ${targetFile.absolutePath}")
        println("心乱则音噪、心静则音纯、心慌则音误、心泰则音清。听诸葛亮弹琴，如观其肺腑也")
        println("这铮铮之音，如惊涛拍岸，风卷残云，指端似有雄兵百万！")

        // 2. 安装到连接的设备
        val adbPath = android.sdkDirectory?.let { "${it}/platform-tools/adb" }
            ?: throw GradleException("Android SDK not found. Please set ANDROID_HOME.")
        val adbInstallResult = exec {
            commandLine(adbPath, "install", "-r", sourceFile.absolutePath)
            isIgnoreExitValue = false
        }
        println("Installation completed with exit code: ${adbInstallResult.exitValue}")
        println("虽未谱金兰，前生信有缘。" +
                "忠勇付汉室，情义比桃园。匹马单枪出重围，英风锐气敌胆寒。" +
                "一袭征袍鲜血染，当阳常志此心丹。" +
                "子龙，子龙，世无双，五虎上将威名传。")
    }
}