plugins {
    // Minecraft sürümüne göre doğru Loom türünü uygular (remaplı / remapsız)
    id("dev.kikugie.loom-back-compat")
}

// "<düğüm>-max": grubun EN YÜKSEK Minecraft sürümünde deneme düğümü (yalnızca ./test.sh gametest-max sırasında
// settings.gradle.kts'e eklenir). Kendi kodunu derlemez; grubun en düşük sürüme karşı derlenmiş jar'ını yükler.
// Böylece oyuncunun indireceği jar'ın kendisi en yüksek sürümde denenmiş olur (Ekranda Envanter'den).
val maxOf: String? = project.name.removeSuffix("-max").takeIf { it != project.name }

// Jar adındaki sürüm aralığı (ör. 0.2.0+mc1.21-1.21.1); fabric.mod.json'daki aralık "mod.mc_compat"
// (-max düğümünün stonecutter.properties.toml'da kendi bölümü yok; düğüme özel anahtarlar asıl düğümden okunur)
fun nodeProp(key: String): String = if (maxOf == null) sc.properties[key].toString() else "-"
version = "${sc.properties["mod.version"]}+mc${nodeProp("mod.mc_title")}"
base.archivesName = sc.properties["mod.id"]

if (maxOf != null) {
    // Ana kod derlenmez ve kaynak dosyası paketlenmez: mod, asıl düğümün jar'ından gelir
    tasks.named("compileJava") { enabled = false }
    tasks.named("processResources") { enabled = false }
}

// Mod Menu sürümü: -max düğümünde asıl düğümünkü (test.sh -Pekranda.maxModMenu ile verir)
val modMenuVersion: String = if (maxOf == null) nodeProp("deps.modmenu")
    else providers.gradleProperty("ekranda.maxModMenu").get()

// compat/mixin/: eylem çubuğu yazısının salt okunur accessor'ı her sürümde; 1.21–1.21.5'te ayrıca eşya adı sarmalayıcısı
// (o sürümlerde Fabric'te ayrı HUD parçası yok; dosya diğer sürümlerde tümüyle yorum satırı)
val mixinClasses = listOf("OverlayMessageAccessor") +
    (if (sc.current.parsed < "1.21.6") listOf("SelectedItemNameMixin") else listOf())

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
    // -max düğümünde o sürümün kendi Fabric API'si (test.sh -Pekranda.maxFabricApi ile verir)
    val fabricApi = if (maxOf != null) providers.gradleProperty("ekranda.maxFabricApi").get()
                    else nodeProp("deps.fabric_api")
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApi")
    if (maxOf != null) {
        // Grubun dağıtılacak jar'ı (önce test.sh derler). 1.21.x'te Loom onu Mojang adlarına çevirir;
        // oyuncunun oyununda Fabric Loader'ın yaptığı da budur.
        val modJar = rootProject.file("versions/$maxOf/build/libs").listFiles()
            ?.singleOrNull { it.name.endsWith(".jar") && !it.name.endsWith("-sources.jar") }
            ?: error("versions/$maxOf/build/libs içinde tek bir mod jar'ı bekleniyordu; önce :$maxOf:build çalıştır")
        modImplementation(files(modJar))
    }

    // Mod Menu zorunlu değil (fabric.mod.json "suggests"); jar'a girmez. Geliştirme istemcisinde/oyun testinde
    // yalnızca -Pekranda.modmenu=true ile yüklenir (./test.sh gametest-modmenu)
    val modMenu = "com.terraformersmc:modmenu:$modMenuVersion"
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

// 1.21–1.21.3'te Fabric'in istemci oyun testi API'si yok: AYNI testler, Fabric API'sinin kullandığımız kadarını aynı
// adlarla veren uyum katmanı (src/gametest/java/net/fabricmc/…) ve gametest/legacy düzeneğiyle çalışır. Bunlar
// yalnızca bu düğümlerde derlenir (1.21.4+'ta Fabric'in kendisi var); hiçbiri mod jar'ına girmez.
val legacyGameTest = sc.current.parsed < "1.21.4"
sourceSets.named("gametest") {
    java {
        if (!legacyGameTest) exclude("net/fabricmc/**", "**/gametest/legacy/**", "**/gametest/compat/LegacyCompat.java",
            "**/gametest/mixin/Legacy*Mixin.java")
    }
}

// Oyun testi Mod Menu girişini dener (gametest/ModMenuCheck, yalnızca Mod Menu yüklüyken çalışır).
// "gametest" kaynak kümesi yukarıdaki configureTests ile oluştuğu için bu satır onun arkasında.
// 1.21.x: Mod Menu jar'ı karartılmış adlarla; Loom'un "mod…" yapılandırması (configureTests oluşturur) onu Mojang
// adlarına çevirir
dependencies {
    if (sc.current.parsed >= "26.1") "gametestCompileOnly"("com.terraformersmc:modmenu:$modMenuVersion")
    else "modGametestCompileOnly"("com.terraformersmc:modmenu:$modMenuVersion")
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
            "minecraft" to nodeProp("mod.mc_compat"),
            "loader" to nodeProp("deps.fabric_loader_min"),
            "java" to requiredJava.majorVersion,
            "mixins" to mixinClasses.joinToString(", ") { "\"$it\"" },
        )
        inputs.properties(props)
        filesMatching(listOf("fabric.mod.json", "ekrandabuyuler.mixins.json")) { expand(props) }
    }

    named<ProcessResources>("processGametestResources") {
        // Yeni oyun testi sınıfı eklenince buraya da yaz
        val tests = listOf("SkeletonTest", "TimerSyncTest", "HudScreenshotTest", "SettingsScreenTest", "BirlikteTest",
            "ReferansTest")
            .joinToString(", ") { "\"com.ikikodstudio.ekrandabuyuler.gametest.$it\"" }
        // preLaunch: yalnızca testte pencere odağı ayarı (gametest/WindowFocusSetup)
        // 1.21–1.21.3: "client" giriş noktası gametest/legacy/LegacyTestRunner aynı listeyi oynatır
        val legacyRunner = if (legacyGameTest)
            "\"client\": [\"com.ikikodstudio.ekrandabuyuler.gametest.legacy.LegacyTestRunner\"], " else ""
        val entrypoints = "\"preLaunch\": [\"com.ikikodstudio.ekrandabuyuler.gametest.WindowFocusSetup\"], " +
            legacyRunner + "\"fabric-client-gametest\": [$tests]"
        val gametestMixins = (listOf("WindowFocusMixin") + (if (legacyGameTest) listOf("LegacyKeyStateMixin", "LegacyFrameMixin") else listOf()))
            .joinToString(", ") { "\"$it\"" }
        inputs.property("entrypoints", entrypoints)
        inputs.property("gametestMixins", gametestMixins)
        filesMatching("fabric.mod.json") { expand("entrypoints" to entrypoints) }
        filesMatching("ekrandabuyuler-gametest.mixins.json") { expand("gametestMixins" to gametestMixins) }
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
