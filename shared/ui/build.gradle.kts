import java.util.Base64

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    jvmToolchain(21)
    androidTarget()

    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    sourceSets {
        val jvmSharedMain by creating {
            dependsOn(commonMain.get())
        }
        val jvmSharedTest by creating {
            dependsOn(commonTest.get())
        }
        androidMain.get().dependsOn(jvmSharedMain)
        androidUnitTest.get().dependsOn(jvmSharedTest)

        commonMain.dependencies {
            api(compose.runtime)
            api(compose.foundation)
            api(compose.ui)
            api(libs.miuix.ui)
            api(libs.miuix.preference)
            api(libs.miuix.glass)
            api(libs.miuix.blur)
            api(libs.miuix.icons.symbol)
            api(libs.miuix.squircle)
            api(compose.components.resources)
        }

        androidMain.dependencies {
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
            implementation(libs.androidx.activity.compose)
        }

        jvmSharedMain.dependencies {
            api(project(":shared:core"))
            api(libs.coil.core)
            api(libs.coil.compose)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.okhttp)
        }


        jvmSharedTest.dependencies {
            implementation(libs.junit)
        }
    }
}

android {
    namespace = "com.github.avbox.shared.ui"
    compileSdk = libs.versions.compileSdk.get().toInt()
    compileSdkMinor = libs.versions.compileSdkMinor.get().toInt()

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

}

androidComponents {
    onVariants { variant ->
        variant.sources.res?.addStaticSourceDirectory("src/commonMain/composeResources")
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.github.avbox.shared.ui.resources"
}

configurations.configureEach {
    exclude(group = "xmlpull", module = "xmlpull")
    exclude(group = "xpp3", module = "xpp3_min")
}

// onebox_icon.png 是二进制，snapshot 推送不了；与 app 模块同口径，
// 配置期从 .icon/onebox_icon.png.b64 解码入 composeResources。
val oneboxIconRes = layout.projectDirectory.file("src/commonMain/composeResources/drawable/onebox_icon.png").asFile
oneboxIconRes.parentFile.mkdirs()
oneboxIconRes.writeBytes(
    Base64.getMimeDecoder().decode(rootProject.file(".icon/onebox_icon.png.b64").readText())
)
