import java.util.Properties
import java.io.FileInputStream
import com.android.build.api.artifact.SingleArtifact
import com.android.build.api.variant.BuiltArtifactsLoader

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// ---------- Подпись: сначала переменные окружения, потом keystore.properties ----------

val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) FileInputStream(f).use { load(it) }
}

fun signingValue(env: String, key: String): String? =
    System.getenv(env)?.takeIf { it.isNotBlank() }
        ?: keystoreProps.getProperty(key)?.takeIf { it.isNotBlank() }

val releaseStoreFile = signingValue("RELEASE_STORE_FILE", "storeFile")
val releaseStorePassword = signingValue("RELEASE_STORE_PASSWORD", "storePassword")
val releaseKeyAlias = signingValue("RELEASE_KEY_ALIAS", "keyAlias")
val releaseKeyPassword = signingValue("RELEASE_KEY_PASSWORD", "keyPassword")
val signingValues = listOf(releaseStoreFile, releaseStorePassword, releaseKeyAlias, releaseKeyPassword)
val hasReleaseSigning = signingValues.all { !it.isNullOrBlank() }
check(signingValues.all { it.isNullOrBlank() } || hasReleaseSigning) {
    "Заполните все четыре значения подписи: storeFile, storePassword, keyAlias, keyPassword."
}

android {
    namespace = "ru.example.prichastie"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        applicationId = "ru.example.prichastie"
        minSdk = 26
        targetSdk = 37
        versionCode = 20
        versionName = "1.1.2"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Две версии: для GitHub (со встроенным обновлением APK) и для RuStore (без него).
    flavorDimensions += "store"
    productFlavors {
        create("github") {
            dimension = "store"
        }
        create("rustore") {
            dimension = "store"
        }
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = rootProject.file(releaseStoreFile!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }
    buildTypes {
        release {
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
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
    buildFeatures { compose = true }
}

// ---------- Переименование APK: prichastie-github-release.apk / prichastie-rustore-release.apk ----------

abstract class CopyRenamedApkTask : DefaultTask() {
    @get:InputFiles
    abstract val apkFolder: DirectoryProperty

    @get:Internal
    abstract val builtArtifactsLoader: Property<BuiltArtifactsLoader>

    @get:Input
    abstract val apkName: Property<String>

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copyApk() {
        val built = builtArtifactsLoader.get().load(apkFolder.get())
            ?: error("Не удалось найти APK в ${apkFolder.get().asFile}")
        val source = File(built.elements.single().outputFile)
        val target = File(outputDir.get().asFile, apkName.get())
        source.copyTo(target, overwrite = true)
        logger.lifecycle("APK сохранён: ${target.absolutePath}")
    }
}

// ---------- Защита: в RuStore-сборку не должно попасть REQUEST_INSTALL_PACKAGES ----------

abstract class CheckNoInstallPermissionTask : DefaultTask() {
    @get:InputFile
    abstract val manifest: RegularFileProperty

    @TaskAction
    fun verify() {
        val text = manifest.get().asFile.readText()
        if ("android.permission.REQUEST_INSTALL_PACKAGES" in text) {
            throw GradleException(
                "В RuStore-сборке найдено разрешение REQUEST_INSTALL_PACKAGES. " +
                    "Проверьте app/src/main/AndroidManifest.xml и зависимости."
            )
        }
        logger.lifecycle("RuStore: REQUEST_INSTALL_PACKAGES отсутствует — OK")
    }
}

androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        val cap = variant.name.replaceFirstChar { it.uppercase() }
        val copyTask = tasks.register<CopyRenamedApkTask>("copy${cap}Apk") {
            apkFolder.set(variant.artifacts.get(SingleArtifact.APK))
            builtArtifactsLoader.set(variant.artifacts.getBuiltArtifactsLoader())
            apkName.set("prichastie-${variant.flavorName}-release.apk")
            outputDir.set(layout.buildDirectory.dir("outputs/prichastie"))
        }
        tasks.matching { it.name == "assemble$cap" }.configureEach {
            finalizedBy(copyTask)
        }
    }
    onVariants(selector().withFlavor("store" to "rustore")) { variant ->
        val cap = variant.name.replaceFirstChar { it.uppercase() }
        val checkTask = tasks.register<CheckNoInstallPermissionTask>("check${cap}Permissions") {
            manifest.set(variant.artifacts.get(SingleArtifact.MERGED_MANIFEST))
        }
        tasks.matching { it.name == "assemble$cap" || it.name == "bundle$cap" }.configureEach {
            dependsOn(checkTask)
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation("androidx.media3:media3-exoplayer:1.8.0")
    implementation("androidx.media3:media3-session:1.8.0")
}