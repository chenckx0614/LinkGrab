import java.io.File
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.linkgrab.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.linkgrab.app"
        minSdk = 31
        targetSdk = 36
        versionCode = 442
        versionName = "4.0.5"
    }

    // 永久签名：密钥在 app/linkgrab-sign.jks（已 gitignore），密码在 local.properties
    // （已 gitignore）。debug.keystore 会被工具链自动重建导致签名漂移，禁用之；
    // 本地属性缺失时兜底回 debug 签名，保证别人 clone 也能构建。
    val localProps = Properties().apply {
        val f = rootProject.file("local.properties")
        if (f.exists()) f.inputStream().use { load(it) }
    }
    val keystorePath = localProps.getProperty("LINKGRAB_KEYSTORE", "").trim()
    // CI 和新克隆没有 local.properties：file("") 会抛 "path may not be null or empty string"，
    // 配置阶段就把整个构建打断。给一个必然不存在的占位路径，后面 exists() 自然为 false。
    val keystoreFile = if (keystorePath.isEmpty()) {
        File(rootProject.projectDir, "build/no-signing-keystore.jks")
    } else {
        file(keystorePath)
    }
    signingConfigs {
        create("linkgrab") {
            if (keystoreFile.exists()) {
                storeFile = keystoreFile
                storePassword = localProps.getProperty("LINKGRAB_STORE_PASS")
                keyAlias = "linkgrab"
                keyPassword = localProps.getProperty("LINKGRAB_KEY_PASS")
            }
        }
    }

    buildTypes {
        release {
            // release + 固定签名 = R8 混淆 + 可直接安装。
            // debug 包（93MB 未混淆）仅保留作开发用。
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = if (keystoreFile.exists()) {
                signingConfigs.getByName("linkgrab")
            } else {
                signingConfigs.getByName("debug")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
            isShrinkResources = false
        }
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a")
            isUniversalApk = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        jvmToolchain(17)
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    // AndroidX Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)

    // Compose BOM
    implementation(platform(libs.androidx.compose.bom))
    // 项目实际跑的 Compose 一直是 1.11.1：此前由 kyant backdrop 2.0.0 传递带进来，
    // BOM 2025.06.00 名义上是 1.8.2。玻璃库改成源码内置后 kyant 被移除，
    // 必须显式钉住同一版本，否则整套 Compose 会悄悄退回 1.8.2。
    // material3 不在钉住范围内：它一直是 BOM 的 1.3.2，保持不变。
    constraints {
        implementation("androidx.compose.ui:ui:1.11.1")
        implementation("androidx.compose.ui:ui-graphics:1.11.1")
        implementation("androidx.compose.foundation:foundation:1.11.1")
        implementation("androidx.compose.animation:1.11.1")
        implementation("androidx.compose.runtime:runtime:1.11.1")
    }
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended")

    // 液态档底栏（LiquidGlassBottomBar）用 3.1.0 那版 Kyant backdrop 玻璃：
    // 内置的 SoftGlass 是它的 fork，但没有把 lens/chromaticAberration 这些
    // 折射算子暴露成独立 effect，只有封装的四档材质，做不出「液体」的手感。
    // 版本与 constraints 里的 Compose 1.11.1 对齐（2.0.0 正是按 1.11.1 编的）。
    implementation("io.github.kyant0:backdrop:2.0.0")

    // Cronet = Chromium 网络栈（TLS 指纹与真实 Chrome 一致）。
    // 小红书 Shield 会按 TLS 指纹拦截普通 HTTP 客户端，高星项目
    // JoeanAmier/XHS-Downloader 用 curl_cffi 的 impersonate="chrome*" 绕过，
    // Android 上的等价方案就是 Cronet。
    implementation("org.chromium.net:cronet-embedded:500.0.1")

    // nexioui 的日期区间/日历控件用 kotlinx-datetime（课程表那套也用）
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.6.2")

    // Navigation
    implementation(libs.androidx.navigation.compose)
    // nexioui 的返回手势状态（下拉面板的返回键 / 预测性返回）依赖它；
    // 选 1.0.2 是因为它只传递依赖 compose runtime，不会把 activity / lifecycle 等升上去
    implementation("androidx.navigationevent:navigationevent-compose:1.0.2")

    // Coil (Image Loading)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    // Network
    implementation(libs.okhttp)

    // Serialization
    implementation(libs.kotlinx.serialization.json)

    // DataStore
    implementation(libs.androidx.datastore.preferences)
    // 自定义保存目录（SAF）用：DocumentFile 比手搓 DocumentsContract 稳
    implementation("androidx.documentfile:documentfile:1.0.1")

    // Media3 (ExoPlayer)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)

    // Shimmer - Loading Animation
    implementation(libs.compose.shimmer)

    // 视频转音频不再依赖 ffmpeg-kit：作者已归档，aar 也从 Maven Central 全部下架（连本地缓存
    // 之外的干净环境都拉不到），改用 MediaExtractor / MediaMuxer / MediaCodec 走平台能力。

    // ZXing core：从相册图片里识别二维码（纯 Java，约 0.5MB，不需要相机权限）
    implementation("com.google.zxing:core:3.5.3")

    // 金标联盟（ITGSA）SharedView Kit：小米/OPPO/vivo/荣耀统一一镜到底动画接口（12KB）
    implementation("gsai.sdk:sharedview-kit:1.0.0.5")
}
