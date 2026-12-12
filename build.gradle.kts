plugins {
    // Minecraft sürümüne göre doğru Loom türünü uygular (remaplı / remapsız)
    id("dev.kikugie.loom-back-compat")
}

// Jar adındaki sürüm aralığı (ör. 0.1.0+mc26.2); fabric.mod.json'daki aralık "mod.mc_compat"
version = "${sc.properties["mod.version"]}+mc${sc.properties["mod.mc_title"]}"
base.archivesName = sc.properties["mod.id"]

// Sürüme özel derleme farkları (yalnızca bu dosyada ve compat/ + fabric/ paketlerinde)
val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}

repositories {
    // Mod Menu (isteğe bağlı; yalnızca derleme için)
    maven("https://maven.terraformersmc.com/releases/") { name = "TerraformersMC" }
}

dependencies {
    minecraft("com.mojang:minecraft:${sc.current.version}")
    // Karartılmış sürümlerde (1.21.x) Mojang adlarını uygular; 26.1+ için etkisizdir
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    // Tam Fabric API: fabric.mod.json "fabric-api" kimliğine bağlı ve oyuncuda da tam paket bulunur.
    modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")

    // Mod Menu zorunlu değil (fabric.mod.json "suggests"); jar'a girmez. Geliştirme istemcisinde/oyun testinde
    // yalnızca -Pekranda.modmenu=true ile yüklenir (./test.sh gametest-modmenu)
    val modMenu = "com.terraformersmc:modmenu:${sc.properties["deps.modmenu"]}"
    modCompileOnly(modMenu)
    if (providers.gradleProperty("ekranda.modmenu").orNull == "true") modLocalRuntime(modMenu)

    // Birlikte test (./test.sh gametest-birlikte): git'e girmeyen yan-modlar/ klasöründeki jar'lar (Ekranda Envanter)
    // yalnızca -Pekranda.yanModlar=true ile yüklenir; jar'a girmez
    // -Pekranda.yanModlar=referans: yan-modlar/referans/ (./test.sh gametest-referans; görsel karşılaştırma için
    // başka modların jar'ları, yalnızca oyun testinde)
    when (providers.gradleProperty("ekranda.yanModlar").orNull) {
        "true" -> modLocalRuntime(fileTree(rootProject.file("yan-modlar")) { include("*.jar") })
        "referans" -> modLocalRuntime(fileTree(rootProject.file("yan-modlar/referans")) { include("*.jar") })
    }

    testImplementation(platform("org.junit:junit-bom:5.13.4"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// İstemci oyun testi (./test.sh gametest): src/gametest/ kaynak kümesi, runClientGameTest görevi.
// Kendi geçici dünyasını build/run/clientGameTest altında kurar; run/ ve gerçek Minecraft klasörüne dokunmaz.
fabricApi {
    configureTests {
        createSourceSet = true
        modId = "ekrandabuyuler-gametest"
        enableGameTests = false        // sunucu tarafı oyun testi yok
        enableClientGameTests = true
        eula = false                   // EULA kullanıcı adına kabul edilmez (tek oyunculu testte gerekmez)
    }
}

// Oyun testi Mod Menu girişini dener (gametest/ModMenuCheck, yalnızca Mod Menu yüklüyken çalışır).
// "gametest" kaynak kümesi yukarıdaki configureTests ile oluştuğu için bu satır onun arkasında.
dependencies {
    "gametestCompileOnly"("com.terraformersmc:modmenu:${sc.properties["deps.modmenu"]}")
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")

    runConfigs.all {
        preferGradleTask = true
    }
    // Geliştirme istemcisi YALNIZCA projenin içindeki run/ klasörünü kullanır
    // (gerçek Minecraft klasörüne asla dokunulmaz).
    // DİKKAT: bunu runConfigs.all ile verme. Oyun testi (clientGameTest) kendi klasörünü
    // (build/run/clientGameTest) her çalıştırmada SİLER; run/ verilirse run/ silinir.
    runConfigs.named("client") {
        runDirectory = rootProject.file("run")
    }
    // Oyun testinde mod yüklenemezse Loader hata penceresi açıp beklemesin, çıksın
    runConfigs.matching { it.name == "clientGameTest" }.configureEach {
        vmArg("-Dfabric.noGui=true")
    }
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        vendor = JvmVendorSpec.ADOPTIUM
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    processResources {
        val props = mapOf(
            "id" to sc.properties["mod.id"],
            "name" to sc.properties["mod.name"],
            "version" to sc.properties["mod.version"],
            "minecraft" to sc.properties["mod.mc_compat"],
            "loader" to sc.properties["deps.fabric_loader_min"],
            "java" to requiredJava.majorVersion,
        )
        inputs.properties(props)
        filesMatching("fabric.mod.json") { expand(props) }
    }

    named<ProcessResources>("processGametestResources") {
        // Yeni oyun testi sınıfı eklenince buraya da yaz
        val tests = listOf("SkeletonTest", "TimerSyncTest", "HudScreenshotTest", "SettingsScreenTest", "BirlikteTest",
            "ReferansTest")
            .joinToString(", ") { "\"com.ikikodstudio.ekrandabuyuler.gametest.$it\"" }
        // preLaunch: yalnızca testte pencere odağı ayarı (gametest/WindowFocusSetup)
        val entrypoints = "\"preLaunch\": [\"com.ikikodstudio.ekrandabuyuler.gametest.WindowFocusSetup\"], " +
            "\"fabric-client-gametest\": [$tests]"
        inputs.property("entrypoints", entrypoints)
        filesMatching("fabric.mod.json") { expand("entrypoints" to entrypoints) }
    }

    test {
        useJUnitPlatform()
        // Testlerin yazdığı günlükler kaynak ağacına değil build/ altına gitsin
        val testRunDir = layout.buildDirectory.dir("test-run")
        workingDir = testRunDir.get().asFile
        doFirst { testRunDir.get().asFile.mkdirs() }
    }

    // Lisansı jar'ın içine koy
    withType<Jar> {
        val name = sc.properties["mod.id"]
        inputs.property("mod_id", name)
        from(rootProject.file("LICENSE")) { rename { "${it}_$name" } }
    }

    // Bitmiş mod jar'ını kök dizindeki dist/ klasörüne kopyalar (build.sh kullanır)
    register<Copy>("collectJar") {
        group = "build"
        description = "Mod jar'ını dist/ klasörüne kopyalar"
        from(loomx.modJar.flatMap { it.archiveFile })
        into(rootProject.layout.projectDirectory.dir("dist"))
    }
}
