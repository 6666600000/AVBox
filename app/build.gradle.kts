import java.io.File
import java.net.URI
import java.util.Base64
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.github.avbox.osc"
    compileSdk = libs.versions.compileSdk.get().toInt()
    compileSdkMinor = libs.versions.compileSdkMinor.get().toInt()
    ndkVersion = libs.versions.ndk.get()

    defaultConfig {
        // dev 通道独立包名+应用名，与正式版共存安装、数据互不干扰；
        // workflow 非 main 分支构建传 -PoneboxDev=true。
        val oneboxDev = providers.gradleProperty("oneboxDev").orNull == "true"
        applicationId = "com.github.avbox.osc.introskip" + if (oneboxDev) ".dev" else ""
        manifestPlaceholders["appLabel"] = if (oneboxDev) "OneBox Dev" else "OneBox"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 44 + (providers.gradleProperty("oneboxBuild").orNull?.toIntOrNull() ?: 0)
        versionName = providers.gradleProperty("avboxVersion").getOrElse("1.3.2")
        multiDexEnabled = true
        ndk {
            abiFilters += setOf("arm64-v8a")
        }
    }

    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
        resources {
            excludes += setOf("META-INF/DEPENDENCIES", "META-INF/beans.xml")
        }
    }

    androidResources {
        localeFilters += listOf("en", "zh", "zh-rCN", "b+zh+Hant", "zh-rTW", "zh-rHK")
    }

    sourceSets {
        getByName("main") {
            java.directories += "src/python/kotlin"
            res.srcDir(layout.buildDirectory.dir("generated/oneboxRes").get().asFile)
        }
    }

    val oneboxIcon = layout.buildDirectory.file("generated/oneboxRes/drawable-nodpi/onebox_icon.png").get().asFile
    oneboxIcon.parentFile.mkdirs()
    val oneboxIconEncoded = rootProject.file(".icon/onebox_icon.png.b64").readText()
    oneboxIcon.writeBytes(Base64.getMimeDecoder().decode(oneboxIconEncoded))

    signingConfigs {
        create("oneboxDebug") {
            val keystore = layout.buildDirectory.file("onebox-debug.jks").get().asFile
            if (!keystore.exists()) {
                keystore.parentFile.mkdirs()
                val encoded = rootProject.file(".key/onebox-debug.jks.b64").readText()
                keystore.writeBytes(Base64.getMimeDecoder().decode(encoded))
            }
            storeFile = keystore
            storePassword = "onebox-debug"
            keyAlias = "onebox"
            keyPassword = "onebox-debug"
        }
        val storeFilePath = project.findProperty("RELEASE_STORE_FILE") as String? ?: ".key/app-release.jks"
        val storeFileResolved = rootProject.file(storeFilePath)
        if (storeFileResolved.exists()) {
            create("release") {
                storeFile = storeFileResolved
                storePassword = project.findProperty("RELEASE_STORE_PASSWORD") as String
                keyAlias = project.findProperty("RELEASE_KEY_ALIAS") as String
                keyPassword = project.findProperty("RELEASE_KEY_PASSWORD") as String
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("oneboxDebug")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfigs.findByName("release")?.let { signingConfig = it }
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro", "proguard-python.pro")
        }
        // benchmark：量化 debug 包滑动地板的对照变体（2026-12-26 用户选定
        // 「先只出 release 对照包量化」）。与 dev debug 包同包名/同签名/
        // 同 versionCode+versionName（构建时同样传 -PoneboxDev=true
        // -PoneboxBuild/-PavboxVersion=1.4.<run>-dev），可覆盖安装同数据
        // A/B；唯一变量是构建形态：R8 minify+shrinkResources 开、
        // debuggable=false、无 debugImplementation 工具库。桌面名加 R 区分。
        // proguard-rules.pro 已整包 keep com.github.avbox.osc.** 与
        // com.github.catvod.**（动态 spider jar 按字节码访问宿主类，
        // 见 AGENTS.md 红线），gson/okhttp/zxing/cling/xstream/quickjs/
        // pyramid/chaquo 亦有 keep，benchmark 沿用 release 同一套规则，
        // 不另加 keep。shrinkResources 风险已核：全仓 getIdentifier 只有
        // 一处查系统 dimen（navigation_bar_height/android），无按名查
        // 自有资源，资源裁剪安全。
        create("benchmark") {
            initWith(getByName("release"))
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("oneboxDebug")
            matchingFallbacks += listOf("release")
            manifestPlaceholders["appLabel"] = "OneBox Dev R"
        }
    }
    splits {
        abi {
            isEnable = false
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
        unitTests.isIncludeAndroidResources = true
    }
}
kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}
androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            output.outputFileName.set("AVBox_${variant.buildType}.apk")
        }
    }
}

dependencies {
    api(fileTree("libs") { include("*.jar", "*.aar") })

    implementation(libs.nanohttpd)
    implementation(libs.cling.core)
    implementation(libs.cling.support)
    compileOnly(libs.cdi.api)
    compileOnly(libs.javax.inject)
    compileOnly(libs.javax.annotation.api)
    compileOnly(libs.javax.servlet.api)
    implementation(libs.androidx.media)
    implementation(libs.okhttp)
    implementation(libs.okhttp.dnsoverhttps)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.okio)
    implementation(libs.gson)
    implementation(libs.autosize)
    implementation(libs.xstream) {
        exclude(group = "xmlpull", module = "xmlpull")
        exclude(group = "xpp3", module = "xpp3_min")
    }
    implementation(libs.mmkv)

    implementation(libs.media3.exoplayer)
    implementation(libs.media3.exoplayer.dash)
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.media3.exoplayer.rtsp)
    implementation(libs.media3.datasource)
    implementation(libs.media3.datasource.rtmp)
    implementation(libs.media3.database)
    implementation(libs.media3.ui)
    implementation(libs.media3.ffmpeg.decoder)
    implementation(libs.media3.effect)
    implementation(project(":quickjs"))
    implementation(project(":pyramid"))
    implementation(project(":shared:core"))
    implementation(project(":shared:source"))
    implementation(project(":shared:ui"))

    implementation(libs.xx.permissions)
    implementation(libs.jsoup)
    implementation(libs.commons.io)
    implementation(libs.juniversalchardet)
    implementation(libs.zxing.core)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    debugImplementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    coreLibraryDesugaring(libs.desugar.jdk.libs)

    testImplementation(libs.junit)

    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
}

configurations.configureEach {
    exclude(group = "io.antmedia", module = "rtmp-client")
}

val logVarDir = layout.buildDirectory.dir("generated/logvar").get().asFile
val logVarAssetsDir = File(logVarDir, "assets")
val logVarJniDir = File(logVarDir, "jniLibs/arm64-v8a")

android.sourceSets.getByName("main").apply {
    assets.srcDir(logVarAssetsDir)
    jniLibs.srcDir(File(logVarDir, "jniLibs"))
}

// 内嵌 LogVar 上游钉版 commit（1.23.0）；升级改此处 + LogVarRuntime.VERSION。
val logVarCommit = "81c7bb17c7fb27c6f58a8236e7b0a8bd771fc719"

val prepareLogVar = tasks.register("prepareLogVar") {
    notCompatibleWithConfigurationCache("downloads and packages LogVar at build time")
    val marker = File(logVarDir, ".done")
    outputs.file(marker)
    // marker 记录已打包 commit，钉版变更自动重打包，不吃旧缓存。
    onlyIf { !marker.exists() || marker.readText().trim() != logVarCommit }
    doLast {
        fun run(vararg command: String, dir: File? = null) {
            val process = ProcessBuilder(*command)
                .directory(dir)
                .redirectErrorStream(true)
                .start()
            val output = process.inputStream.readBytes().decodeToString()
            check(process.waitFor() == 0) { command.joinToString(" ") + "\n" + output.takeLast(4000) }
        }
        fun download(url: String, target: File) {
            target.parentFile.mkdirs()
            URI(url).toURL().openStream().use { input ->
                target.outputStream().use { input.copyTo(it) }
            }
        }
        logVarDir.mkdirs()
        val nodeZip = File(logVarDir, "nodejs-mobile.zip")
        if (!nodeZip.exists()) {
            download(
                "https://github.com/nodejs-mobile/nodejs-mobile/releases/download/v18.20.4/nodejs-mobile-v18.20.4-android.zip",
                nodeZip,
            )
        }
        val nodeExtract = File(logVarDir, "nodejs-mobile")
        if (!File(nodeExtract, "bin/arm64-v8a/libnode.so").exists()) {
            run("unzip", "-q", "-o", nodeZip.absolutePath, "bin/arm64-v8a/libnode.so", "include/*", "-d", nodeExtract.absolutePath)
        }
        logVarJniDir.mkdirs()
        File(nodeExtract, "bin/arm64-v8a/libnode.so").copyTo(File(logVarJniDir, "libnode.so"), overwrite = true)
        val ndkDir = android.ndkDirectory
        val hostTag = if (System.getProperty("os.name").lowercase().contains("mac")) "darwin-x86_64" else "linux-x86_64"
        val toolchain = File(ndkDir, "toolchains/llvm/prebuilt/$hostTag")
        val clang = File(toolchain, "bin/aarch64-linux-android24-clang++")
        val libcxx = File(toolchain, "sysroot/usr/lib/aarch64-linux-android/libc++_shared.so")
        libcxx.copyTo(File(logVarJniDir, "libc++_shared.so"), overwrite = true)
        run(
            clang.absolutePath,
            "-shared",
            "-fPIC",
            "-O2",
            "-std=c++17",
            "-I" + File(nodeExtract, "include/node").absolutePath,
            File(projectDir, "src/main/cpp/onebox_node.cpp").absolutePath,
            "-L" + logVarJniDir.absolutePath,
            "-lnode",
            "-llog",
            "-o",
            File(logVarJniDir, "liboneboxnode.so").absolutePath,
        )
        val danmuTar = File(logVarDir, "danmu_api-$logVarCommit.tar.gz")
        if (!danmuTar.exists()) {
            download(
                "https://codeload.github.com/huangxd-/danmu_api/tar.gz/$logVarCommit",
                danmuTar,
            )
        }
        val danmuRoot = File(logVarDir, "danmu-$logVarCommit")
        if (!File(danmuRoot, "danmu_api/server.js").exists()) {
            danmuRoot.mkdirs()
            run("tar", "-xzf", danmuTar.absolutePath, "--strip-components=1", "-C", danmuRoot.absolutePath)
        }
        if (!File(danmuRoot, "node_modules").exists()) {
            run("npm", "install", "--omit=dev", "--ignore-scripts", "--no-audit", "--no-fund", dir = danmuRoot)
            run("npm", "install", "esbuild-wasm@0.25.10", "--ignore-scripts", "--no-audit", "--no-fund", dir = danmuRoot)
            listOf(
                "node_modules/esbuild",
                "node_modules/@esbuild",
                "node_modules/redis",
                "node_modules/@redis",
                "node_modules/cluster-key-slot",
                "node_modules/@electric-sql",
                "node_modules/drizzle-orm",
                "node_modules/chokidar",
                "node_modules/readdirp",
                "danmu_api/tests",
            ).forEach { File(danmuRoot, it).deleteRecursively() }
            val esbuildShim = File(danmuRoot, "node_modules/esbuild")
            esbuildShim.mkdirs()
            File(esbuildShim, "package.json").writeText(
                "{\"name\":\"esbuild\",\"version\":\"0.25.10\",\"main\":\"index.js\"}",
            )
            File(esbuildShim, "index.js").writeText(
                "module.exports = require('esbuild-wasm');\n",
            )
        }
        logVarAssetsDir.mkdirs()
        val logVarZip = File(logVarAssetsDir, "logvar.zip")
        logVarZip.delete()
        run(
            "zip", "-qr", logVarZip.absolutePath,
            "danmu_api", "config", "package.json", "node_modules",
            "-x", "*/.cache/*",
            dir = danmuRoot,
        )
        marker.writeText(logVarCommit)
    }
}

tasks.named("preBuild").configure { dependsOn(prepareLogVar) }
