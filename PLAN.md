# Ekranda Büyüler — Plan

İstemci tarafı Fabric HUD modu. Oyuncu elindeki eşyayı değiştirince vanilya oyun kısayol çubuğunun üstünde eşyanın
adını kısa süre gösterir; bu mod o adın altında eşyanın büyülerini listeler.

Mod kimliği: `ekrandabuyuler` (değişmez). Depo: `ikikodstudio/EkrandaBuyuler` (2026-12-12'den beri herkese açık), MIT lisans.
Kardeş proje ve yapı örneği: Ekranda Envanter (`../EkrandaEnvanter`). Bilgiler 2026-12-12 tarihinde Ekranda Envanter'in
dosyalarından ve Gradle önbelleğindeki Minecraft 26.2 / Fabric API 0.161.1+26.2 jar'larından alındı.

**Durum:** plan 2026-12-12'de onaylandı; §10'daki soruların hepsinde öneriler kabul edildi.

---

## 1. Temiz oda (clean-room) kuralı

Held Item Info yalnızca **fikir** olarak örnek alınır. Kaynak kodu, dokuları, adı, menü/ayar yazıları, renkleri,
simgesi ve ekran görüntüleri açılmaz, incelenmez, kopyalanmaz, taklit edilmez. Tüm kod, metin, renk ve simge sıfırdan
yazılır/çizilir. Depoya oyun dokusu ya da başka moddan varlık konmaz; yalnızca kendi çizdiğimiz `icon.png` bulunur.
Ekranda Envanter kullanıcının kendi projesidir; yapısı, betikleri ve kodu buraya kopyalanabilir.

---

## 2. Kimlik

| Alan | Değer |
|---|---|
| Mod adı | Ekranda Büyüler |
| Mod kimliği (`mod.id`) | `ekrandabuyuler` |
| Maven grubu (`mod.group`) | `com.ikikodstudio` |
| Java paketi | `com.ikikodstudio.ekrandabuyuler` |
| Ortak sınıf | `com.ikikodstudio.ekrandabuyuler.EkrandaBuyuler` (`MOD_ID`, ayarlar, HUD) |
| Fabric giriş noktası | `com.ikikodstudio.ekrandabuyuler.fabric.EkrandaBuyulerFabric` |
| Mod Menu giriş noktası | `com.ikikodstudio.ekrandabuyuler.fabric.ModMenuEntry` |
| Gradle kök proje adı | `EkrandaBuyuler` |
| Ayar dosyası | `config/ekrandabuyuler.json` |
| Dil dosyaları | `assets/ekrandabuyuler/lang/tr_tr.json`, `en_us.json` |
| Simge | `assets/ekrandabuyuler/icon.png` |
| Tuş adı / kategori | `key.ekrandabuyuler.open_settings` / `key.category.ekrandabuyuler.main` |
| Oyun testi modu | `ekrandabuyuler-gametest` (paket `…ekrandabuyuler.gametest`) |
| Jar adı | `ekrandabuyuler-0.1.0+mc26.2.jar` (`dist/` içinde) |
| Depo | `ikikodstudio/EkrandaBuyuler` (herkese açık) |
| `fabric.mod.json` yazar | `ikikodstudio` |
| Sürüm | v0.1 = `0.1.0` |

`fabric.mod.json` açıklaması İngilizce yazılır (diğer dillerin yedeği). Mod Menu'de oyuncunun dilinde görünmesi için
iki dil dosyasına `modmenu.descriptionTranslation.ekrandabuyuler` anahtarı da eklenir.

---

## 3. Sürüm hedefleri ve yapı

| Sürüm | Hedef |
|---|---|
| **v0.1** | Yalnızca **26.2** + Fabric, istemci (`"minecraft": "~26.2"`, `"environment": "client"`). |
| **v0.2** | 1.21 → 26.4 (Ekranda Envanter'deki 10 grup; tablo onun PLAN.md §2.1'inde). |

Yapı Ekranda Envanter ile aynı: Gradle 9.9.3 (wrapper) + Kotlin DSL, Fabric Loom 1.19.7, Stonecutter 0.10.1 +
`loom-back-compat` 0.4.3, Fabric Loader 0.20.1, Fabric API `0.161.1+26.2`, Java 25.

- `settings.gradle.kts` içinde v0.1'de **yalnızca `26.2-fabric`** düğümü bulunur; `vcsVersion = "26.2-fabric"`.
- Tüm sürüm bilgisi tek dosyada: `stonecutter.properties.toml` (v0.1'de yalnız `["26.2-fabric"]` bölümü).
- `stonecutter.gradle.kts` dize değişimleri (`GuiGraphics` → `GuiGraphicsExtractor`, `ResourceLocation` → `Identifier`)
  baştan kopyalanır; v0.1'de etkisizdir ama v0.2'de hazır olur.
- `build.gradle.kts`'deki `-max` düğümü, eski oyun testi düzeneği vb. v0.2'ye kadar **eklenmez**; yalnızca 26.2 için
  gereken kısım kopyalanır (Java seçimi, `fabricApi.configureTests`, `run/` koruması, `collectJar`, LICENSE jar'a).
- Java 25: `~/Library/Java/JavaVirtualMachines/jdk-25.0.5.1+2` (kurulu). `scripts/ortam.sh` Ekranda Envanter'den aynen alınır.

### 3.1 İndirme

Gradle 9.9.3, Loom, Stonecutter, Fabric Loader 0.20.1, Minecraft 26.2 ve Fabric API 0.161.1+26.2 Ekranda Envanter
sayesinde `~/.gradle` önbelleğinde **zaten var**. Yeni indirilecek tek şey **Mod Menu**'nün 26.2 sürümü
(`com.terraformersmc:modmenu`, TerraformersMC Maven deposu, ~1 MB, yalnızca derleme için `modCompileOnly`).
Sürüm numarası 4. adımda Maven'dan bakılıp buraya yazılır.

### 3.2 Proje yapısı

```
EkrandaBuyuler/
├─ PLAN.md  CLAUDE.md  README.md  README.en.md  CHANGELOG.md  KONTROL.md  LICENSE (MIT)
├─ build.sh  test.sh  scripts/{ortam.sh, simge-ciz.py}
├─ settings.gradle.kts  stonecutter.gradle.kts  build.gradle.kts  gradle.properties  stonecutter.properties.toml
├─ gradle/wrapper/  gradlew  gradlew.bat
└─ src/
   ├─ main/java/com/ikikodstudio/ekrandabuyuler/
   │  ├─ EkrandaBuyuler.java   # MOD_ID, ayar yükleme/kaydetme, ortak durum
   │  ├─ core/      # SAF Java (Minecraft importu yok), JUnit ile test edilir:
   │  │             #   LineLimiter (N satır + "+K daha"), ColorRule (lanet/en yüksek/sade),
   │  │             #   HighlightTimer (vanilya ad zamanlayıcısının aynası), ModSettings (+ sanitize), ColorPalette
   │  ├─ config/    # ConfigStore: JSON okuma/yazma (Gson), bozuk dosyayı .bozuk olarak yedekler
   │  ├─ hud/       # EnchantmentList: eşyadan büyüleri okur, satırları kurar, çizer (sürümden bağımsız)
   │  ├─ input/     # ModKeys: B tuşunun ne yaptığı
   │  ├─ screen/    # SettingsScreen
   │  ├─ compat/    # SÜRÜM FARKLARININ TEK YERİ: McCompat (tuş, ekran aç, F1, büyü okuma), Canvas/GuiCanvas
   │  │             # (yazı, renk, saydamlık, pose öteleme), ModScreen/Widgets. Mixin gerekirse compat/mixin/.
   │  └─ fabric/    # EkrandaBuyulerFabric (ClientModInitializer, HUD + tuş + tik kaydı), ModMenuEntry
   ├─ main/resources/{fabric.mod.json, assets/ekrandabuyuler/{lang/tr_tr.json, lang/en_us.json, icon.png}}
   ├─ test/java/…   # core/ ve config/ için JUnit
   └─ gametest/…    # Fabric istemci oyun testi (src/gametest/)
```

Kural: Stonecutter koşulları (`//? if >=…`) **yalnızca `compat/` ve `fabric/`** içinde. `core/`, `config/`, `hud/`,
`input/`, `screen/` koşulsuz kalır.

---

## 4. v0.1 özellikleri ve tasarım

### 4.1 Vanilya davranışı (26.2, oyun jar'ından okundu)

- Çizim: `Hud.extractSelectedItemName(GuiGraphicsExtractor)`. Yazı `getHoverName()` + nadirlik rengi (+ özel adsa italik),
  yatayda ortada, `y = guiHeight − 59`; yaratıcı/izleyici kipte (`!gameMode.canHurtPlayer()`) 14 px aşağı.
  `textWithBackdrop` ile çizilir (erişilebilirlikteki "yazı arka planı" ayarına uyar).
- Zamanlayıcı `toolHighlightTimer` (özel alan, okuyucusu yok), her tikte:
  elde eşya yoksa `0`; eşya türü ya da görünen adı değiştiyse `(int)(40 × notificationDisplayTime)`; değişmediyse `> 0` iken 1 azalır.
- Saydamlık: `min(255, timer × 256 / 10)` → son 10 tikte (0,5 sn) yavaşça kaybolur. Kısmi tik kullanılmaz.
- Fabric API 26.2'de bu çizim ayrı bir HUD öğesi: `VanillaHudElements.HELD_ITEM_TOOLTIP` (1.21.6+'da da var).

### 4.2 Yöntem (mixin YOK)

1. `HudElementRegistry.replaceElement(HELD_ITEM_TOOLTIP, vanilla -> …)` ile vanilya öğesi sarmalanır.
   - Mod kapalıysa ya da eldeki eşyada büyü yoksa: vanilya öğesi olduğu gibi çizilir (hiçbir fark yok).
   - Büyü varsa: vanilya öğesi **çizim yığını (pose) `k × satır yüksekliği` kadar yukarı ötelenmiş olarak** çağrılır
     (ad, rengi, italikliği ve arka planı oyunun kendi koduyla çizilir), büyü satırları adın altına, adın eski yerine
     doğru çizilir. Blok alttan vanilya adının yerine dayanır, **yukarı doğru büyür** (adın hemen altı can/açlık
     çubukları olduğu için aşağıya yer yok).
2. Zamanlama: `core/HighlightTimer`, vanilya kuralının birebir aynası (yukarıdaki üç kural + aynı saydamlık formülü),
   `ClientTickEvents.START_CLIENT_TICK` ile ilerler (vanilya `Hud.tick` kısayol tuşları işlenmeden önce çalışır;
   tikin sonunda ilerletmek yuva değişiminde bir tik öne kaçıyordu, `TimerSyncTest` yakaladı). Böylece liste adla aynı anda görünür ve aynı şekilde kaybolur.
   Oyun testi her tikte bizim değerimizi vanilyanın özel alanıyla (yalnızca testte, yansıma ile) karşılaştırır.
   - Yedek plan: sapma çıkarsa `compat/mixin/` içinde tek satırlık bir `@Accessor` (yalnızca okuma). v0.1'de gerekmesi beklenmiyor.
3. F1 açıkken vanilya zaten çizmez; bizim öğe de aynı sarmalayıcı içinde olduğu için çizilmez.

### 4.3 Hangi büyüler

- Eşyanın büyüleri: `DataComponents.ENCHANTMENTS`. Büyülü kitap: `DataComponents.STORED_ENCHANTMENTS`.
  İkisi birden varsa önce eşyanınkiler, sonra saklananlar.
- **Gizli büyüler gösterilmez (kullanıcı kuralı):** eşya büyülerini ipucunda gizliyorsa (oyunun ipucu gizleme bileşeni,
  26.2'de `DataComponents.TOOLTIP_DISPLAY` → `hiddenComponents` içinde `enchantments` / `stored_enchantments`),
  o bileşenin büyüleri bizim listede de görünmez. Tüm ipucu gizliyse (`hide_tooltip`) liste hiç çizilmez.
  Karar `core/` içinde saf bir kuralla verilir (JUnit) ve oyun testinde gizlenmiş büyülü kılıçla denetlenir.
- Sıra (karar): **lanetler hep en üstte** ("+K daha" içinde gizlenmesinler); her grubun içinde oyunun kendi ipucu
  sırası (`minecraft:tooltip_order` etiketi, vanilya ipucuyla aynı).
- Ad: oyunun kendi çevirisi (`enchantment.description()` + `enchantment.level.N`), yani oyun hangi dildeyse o dilde
  ("Keskinlik V" / "Sharpness V"). Tek seviyeli büyülerde vanilya gibi seviye yazılmaz ("Onarım").
  Veri paketiyle gelen özel büyüler de kendi çevirileriyle görünür.

### 4.4 Satır sınırı

- Ayar: en fazla **N** satır (varsayılan **5**, aralık 1–10). Ad satırı buna dahil değildir.
- Büyü sayısı ≤ N → hepsi. Büyü sayısı > N → ilk **N−1** büyü + "**+K daha**" satırı (toplam N satır).
  Örnek: 7 büyü, N=5 → 4 büyü + "+3 daha". (Karar: "+K daha" satırı N'nin içinde sayılır.)
- "+K daha" dil anahtarıyla: `ekrandabuyuler.more` = `"+%s daha"` / `"+%s more"`.
- Hesap `core/LineLimiter` içinde; JUnit ile test edilir.

### 4.5 Renkler

| Durum | Öncelik | Varsayılan (öneri, bizim paletimiz) |
|---|---|---|
| Lanet (`#minecraft:curse` etiketi) | 1 | kırmızı `#FF5C5C` |
| En yüksek seviyede (`seviye ≥ maxLevel`; komutla verilen aşırı seviyeler de sayılır) | 2 | sıcak altın `#F2C14E` |
| Diğerleri | 3 | sade açık gri `#C9CCD6` |
| "+K daha" satırı | — | sade rengin koyusu `#8B90A0` |

- Tek seviyeli büyüler (Onarım, İpeksi Dokunuş, Sonsuzluk…) her zaman "en yüksek"te olur; varsayım: bunlar **sade**
  renkte kalır, altın renk yalnızca `maxLevel > 1` olanlarda (karar).
- Saydamlık vanilya adınkiyle aynı (§4.2).
- Kural `core/ColorRule` içinde; JUnit ile test edilir.

### 4.6 Ayar ekranı ve ayarlar

Ayarlar `config/ekrandabuyuler.json` dosyasında (Ekranda Envanter'in `ConfigStore`'u: geçici dosyaya yaz → taşı,
bozuk dosya `.bozuk` olarak yedeklenir, değerler `sanitize()` ile sınırlanır). Değişiklik hemen uygulanır, ekran
kapanınca yazılır.

| # | Ayar | Varsayılan |
|---|---|---|
| 1 | Büyü listesi: açık/kapalı | açık |
| 2 | En fazla satır: 1–10 (kaydırıcı) | 5 |
| 3 | Sade renk (döngülü düğme, hazır renk listesi) | açık gri |
| 4 | En yüksek seviye rengi | altın |
| 5 | Lanet rengi | kırmızı |
| — | Düğmeler: "Varsayılana dön", "Bitti" | |

- Renk düğmeleri ~10 hazır renk arasında döner; adları dil dosyasından gelir ("Altın", "Gök mavisi"…), düğmede
  rengin kendisiyle küçük bir örnek. JSON'da `"#RRGGBB"` olarak saklanır; dosyayı elle düzenleyen başka renk de yazabilir
  (geçersizse varsayılana döner).
- Ekranın arkasında oyun görünür; ayar değişince örnek bir büyü listesi ekranın altında önizlenir (ad zamanlayıcısı beklenmez).

### 4.7 Tuş: B (kontrol yapıldı)

Kaynak: 26.2 oyun jar'ı (`Options`, `KeyboardHandler`, `KeyBindsList`), `javap` ile. Gerçek Minecraft klasörüne dokunulmadı.

- 26.2'de **B'ye bağlı tek normal tuş yok.** B (GLFW 66) yalnızca iki birleşik kısayolda geçiyor:
  - **F3+B** (`key.debug.showHitboxes`, isabet kutuları). F3 basılıyken hata ayıklama tuşu işlenince oyun B'nin
    normal tıklamasını **iptal ediyor** (`KeyMapping.set(false)`, `click` yok) → F3+B bizim ekranı açmaz.
    Kontroller menüsünde de kırmızı çakışma işareti çıkmaz (iki tuş da varsayılandayken vanilya çakışma göstermez).
  - **Ctrl+B** (anlatıcıyı aç/kapat, sabit kodlu). Bu dal tuş tıklamasını **iptal etmiyor** → Ctrl+B hem anlatıcıyı
    değiştirir hem bizim ekranı açar. Karar: tuş işleyicisi Ctrl basılıyken B'yi yok sayar.
- Ekranda Envanter: J (envanter paneli) ve K (ayarlar) → B ile çakışma yok.
- Karşılaştırma: Ekranda Envanter I'yı F3+I yüzünden elemişti. F3+B için durum aynı ama iptal davranışı doğrulandığı
  için B kullanılabilir. B istenmezse 26.2'de hiçbir işe (F3 birleşimleri dahil) bağlı olmayan harfler: **M, R, U, Y, Z**.
  İlk yedek önerim **U**. (N, H, V dolu sayılır: F3+N izleyici, F3+H gelişmiş ipuçları, F3+V sürüm.)
- Kayıt: Fabric `KeyMappingHelper.registerKeyMapping` (Seçenekler → Kontroller → "Ekranda Büyüler" kategorisinde
  değiştirilebilir). Kod sabit GLFW numarası değil `InputConstants.KEY_B` kullanır (26.3+ SDL).

### 4.8 Mod Menu (isteğe bağlı)

- `modCompileOnly` ile derlenir; `fabric.mod.json` → `"entrypoints": {"modmenu": [ModMenuEntry]}`,
  `"suggests": {"modmenu": "*"}` (**`depends` değil**, kullanıcı kuralı). Mod Menu yoksa bu sınıf hiç yüklenmez, zorunlu bağımlılık olmaz.
- `ModMenuEntry` aynı `SettingsScreen`'i açar (önceki ekrana dönüşle).
- Geliştirme istemcisinde denemek için Mod Menu yalnızca `-Pekranda.modmenu=true` ile `modLocalRuntime` olarak eklenir
  (varsayılan testler Mod Menu'süz çalışır, ikisi de denenir).

### 4.9 Dil

- Yalnız `tr_tr.json` (birincil) ve `en_us.json`. Diğer dillerde oyun eksik anahtarlar için kendiliğinden `en_us`'a düşer.
- Oyuncuya görünen her yazı dil anahtarından: `Component.translatable(...)`. Oyuncuya görünen `Component.literal("…")` yasak.
- Büyü adları modun değil oyunun çevirisidir (dil dosyamızda yok).
- `test.sh`: iki dosyanın anahtarları birebir aynı, boş değer yok, kodda harf içeren `Component.literal` yok.

---

## 5. Ekranda Envanter ile birlikte

### 5.1 Çakışma riski (Ekranda Envanter'in varsayılan yerleşimi)

Örnek: 1920×1080 + GUI ölçeği 4 → arayüz alanı 427×240 (Ekranda Envanter'in oyun testi de bu boyutta).

| Öğe | Yer | Büyü listesiyle |
|---|---|---|
| Envanter paneli (160×52) | ekran ortası: y 94–146 | **ÇAKIŞIR.** Ad y=181'de; ad + 5 satır (10 px) → blok üstü y≈131. |
| Zırh sütunları | kısayol çubuğunun 32 px dışında, iki yanda | Düşük risk: liste ortalı ve genelde < 182 px. Çok uzun satır (Türkçe adlar uzun) kısayol çubuğu genişliğine kırpılır/kısaltılır. |
| Efektler (sol üst), ok/boş yuva sayacı (çubuğun altı) | — | Çakışmaz. |

Ayrıca envanter paneli olmasa bile uzun liste nişangâha kadar çıkabilir (N=10).

### 5.2 Önleme (güncel karar, 2026-12-12: "A + 9 px")

İlk sürümdeki "Ekranda Envanter yüklüyse ortanın 28 px altı tavan" yaklaşımı gerçek oyunda gereğinden az satır
gösterdi (boş envanterde bile kısalıyordu; durum çubuğu itmesiyle birleşince yalnızca "+7 daha" kalıyordu). Yerine:

- **Engel kutuları** (`core/BlockFit`): blok (ad + liste) ortalı; yatayda örtüşen her engel için: engel bloğun
  altındaysa yok sayılır, bloğun tabanının üstündeyse tavan olur (alt kenar + 2), tabanla örtüşüyorsa taban engelin
  1 px üstüne kalkar. Kararlı olana kadar tekrar. Engeller: durum çubuğu sütunları (`StatusBars.columns`, vanilya
  26.2 kuralı) + Ekranda Envanter'in **o karede gerçekten çizdiği** alanlar.
- **Ekranda Envanter alanı** (`compat/InventoryModPanels`, `core/ForeignPanels`, `core/InventoryArea`):
  `EkrandaEnvanter.HUD.lastRects()` yansıtmayla okunur (derleme bağımlılığı yok). Envanter panelinde yalnızca dolu
  yuvaların kapladığı alan engeldir (boş envanter = engel yok); kapalı panel (J) listede yoktur; taşınmış/ölçeklenmiş
  panel kendi yerinden okunur. Sınıf/alan/yöntem bulunamazsa ya da hata olursa (`Exception | LinkageError`) günlüğe
  **bir kez** uyarı yazılır ve panel yokmuş gibi sayılır (yalnızca durum çubuklarından kaçılır); oyun çökmez.
- **Nişangâh tavanı** (`core/CrosshairClearance.margin`): kapalı/kısayol çubuğu 10, nişangâh 15, büyük gösterge 27.
- **Satır aralığı 9 px** (önce 10). Referans modlar ~8 px kullanıyor; 9 okunurluğu koruyup bir satır kazandırıyor.
- **En az bir büyü** (`core/LineLimiter`): yer olmasa da en az bir büyü gösterilir, liste asla yalnızca "+K daha"
  olmaz. Bu yüzden çok sıkışık durumda (427×240, tam zırh + emilim + dolu envanter) blok panele ~3 px girebilir.

**v0.2'ye öneri (değişmedi):** `ObjectShare` ile haberleşme; yansıtmanın yerini alır, onaysız yapılmaz.

### 5.2.1 Referans karşılaştırma (yalnızca görsel)

Kullanıcı izniyle Held Item Info 1.9.2 ve InventoryHUD+ 3.4.34 jar'ları git'e girmeyen `yan-modlar/referans/`
klasöründen `./test.sh gametest-referans` ile çalıştırılır (`ReferansTest`, bizim liste kapalı). Kaynak kodlarına
bakılmadı; yalnızca mod kimlikleri okundu. Gözlem: hep 5 satır (~8 px), yalnızca durum çubuklarından kaçıyor;
envanter panelinin ve nişangâhın üstüne binebiliyor. Senaryolar (`gametest/Scenarios`, 1708×960 → GUI 427×240):
a boş envanter, b dolu envanter, c zırh + emilim + boş envanter, d zırh + emilim + dolu envanter, e yaratıcı.
Karşılaştırma görüntüsü: `scripts/karsilastir.py` → `build/ekran-goruntuleri/karsilastirma-referans-sonra.png`.

### 5.3 Birlikte test

- `./test.sh gametest-birlikte`: Ekranda Envanter'in 26.2 jar'ını depo köküne **göreli** varsayılan yoldan
  (`../EkrandaEnvanter/dist/`) ya da ortam değişkeninden (`EKRANDA_ENVANTER_JAR` = jar dosyası,
  `EKRANDA_ENVANTER_DIR` = proje klasörü) bulur; depo dosyalarına mutlak yol yazılmaz (kullanıcı kuralı).
  Jar git'e girmeyen `yan-modlar/` klasörüne kopyalanır;
  Gradle bu klasördeki jar'ları yalnızca `-Pekranda.yanModlar=true` iken `modLocalRuntime` olarak ekler.
  Gerçek Minecraft klasörüne ve Modrinth profillerine dokunulmaz.
- Senaryo: Ekranda Envanter'in envanter paneli + zırh sütunları açıkken 8 büyülü kılıç ve büyülü kitap; GUI ölçeği
  otomatik (2) ve 4'te ekran görüntüsü. Test, bizim blok dikdörtgeninin Ekranda Envanter'in varsayılan panel alanına
  girmediğini denetler.

---

## 6. Test ve derleme

**Gerçek Minecraft klasörüne (`~/Library/Application Support/minecraft`) ve Modrinth profillerine asla dokunulmaz.**
Jar `dist/` içinde kalır; mods klasörüne kullanıcı kendisi koyar.

- `./build.sh` → `dist/ekrandabuyuler-0.1.0+mc26.2.jar` + `dist/SHA256SUMS.txt`.
- `./test.sh` (varsayılan `check`):
  1. Dil dosyaları: anahtarlar aynı, boş değer yok.
  2. Sabit metin: harf içeren `Component.literal("…")` yok (istisna: satır sonunda `// metin-denetimi: izinli`).
  3. Kişisel bilgi: git'e girecek bütün metin dosyalarında mutlak kullanıcı klasörü yolu (macOS/Linux/Windows),
     ev klasörü, kullanıcı adı yok (Ekranda Envanter'deki denetimin aynısı). Bu yüzden 0. adımda önce `git init`.
  4. JUnit: `LineLimiter` (N sınırı, "+K daha", tavan), `ColorRule` (lanet > en yüksek > sade, aşırı seviye,
     tek seviyeli büyü), gizleme kuralı (ipucunda gizlenen büyüler/tüm ipucu gizli), `HighlightTimer` (eşya değişimi, aynı eşya, boş el, ad değişimi, `notificationDisplayTime`,
     saydamlık formülü), `ModSettings.sanitize`, `ConfigStore` (bozuk dosya, geçersiz renk).
  5. Derleme (`:26.2-fabric:build`, `compileGametestJava`).
- `./test.sh client` → geliştirme istemcisi (`run/`, ilk açılışta `lang:tr_tr`).
- `./test.sh gametest` → Fabric istemci oyun testi; geçici dünya `versions/26.2-fabric/build/run/clientGameTest`
  (her seferinde silinir), görüntüler `build/ekran-goruntuleri/26.2-fabric/`. Görüntüler oyunun çizim belleğinden
  yazılır: **ekran kaydı/erişilebilirlik izni gerekmez**; oyun penceresi birkaç saniye görünür.
  Senaryolar:
  - `kilic-5-buyu`: Keskinlik V (altın), Kırılmazlık III (altın), Onarım (sade), Ateşten Çehre I (sade), Yok Olma Laneti (kırmızı).
  - `kilic-8-buyu`: N=5 → 4 satır + "+4 daha".
  - `buyulu-kitap`: saklanan büyüler (ör. Verimlilik IV, Servet III).
  - `solma`: ad ve listenin birlikte kaybolduğu ara kare; her tikte bizim zamanlayıcı = vanilya zamanlayıcısı denetimi.
  - `buyusuz`: büyüsüz eşyada görüntü vanilyayla aynı (mod kapalı/açık karşılaştırması, fark yok).
  - `kapali`: ayar kapalıyken liste yok.
  - `ingilizce`: `en_us`'ta aynı kılıç.
  - `yaratici`: yaratıcı kipte 14 px aşağı kayma.
  - `ayar-ekrani`: B tuşu gerçekten basılarak açılır; kaydırıcı ve renk düğmesi; dosya diskten yeniden okunarak denetlenir.
  - `ctrl-b`: Ctrl+B ekranı açmaz.
  - `gizli-buyuler`: büyüleri ipucunda gizlenmiş kılıçta liste yok (yalnızca vanilya adı).
- `./test.sh gametest-birlikte` → §5.3.

**v0.1 elle kontrol listesi (`KONTROL.md`):** eşya değiştirince liste adla birlikte çıkıp kayboluyor; büyülü kitap;
"+K daha"; renkler; Türkçe/İngilizce/başka bir dil (ör. Almanca → büyü adları Almanca, mod yazıları İngilizce);
B tuşu ve Kontroller'den değiştirme; Mod Menu varken/yokken; Ekranda Envanter ile birlikte; GUI ölçeği ve pencere boyutu.

---

## 7. İş adımları

Her adım `./test.sh` geçince commit (Türkçe mesaj). Push/release kuralları CLAUDE.md'de.

**0. ✅ Hazırlık (2026-12-12)**
- `git init`, `.gitignore`/`.gitattributes`, MIT `LICENSE` (Ekranda Envanter'dekiyle aynı biçim).
- Gizli GitHub deposu `ikikodstudio/EkrandaBuyuler` (`gh repo create --private`; kullanıcı izin verdi).
  Herkese açmak için **mutlaka onay** beklenir.

**v0.1 (26.2)**
1. ✅ İskelet: Gradle wrapper, Stonecutter + Loom + `26.2-fabric`, `scripts/ortam.sh`, `build.sh`, `test.sh`
   (dil/sabit metin/kişisel yol denetimleri). Boş mod derlenir, geliştirme istemcisi açılır, mod yüklenir.
   Sonuç: `./test.sh` geçti; `./test.sh gametest` (`SkeletonTest`) modun yüklendiğini ve giriş noktasının çalıştığını
   denetliyor, test dünyası açılıyor (`01-iskelet.png`); `./build.sh` → `dist/ekrandabuyuler-0.1.0+mc26.2.jar`.
   `gametest-max` ve eski sürüm oyun testi düzeneği v0.2'de eklenecek. Yeni oyun testi sınıfı
   `build.gradle.kts` → `processGametestResources` listesine de yazılır.
2. ✅ `core/` (`LineLimiter`, `ColorRule`, `EnchantmentOrder`, `TooltipVisibility`, `HighlightTimer`, `ColorPalette`,
   `ModSettings`) + `config/ConfigStore` + JUnit (45 test). Sayaç vanilyanın duraklatma kuralını da izler:
   `Hud.tick` oyun duraklatılınca çağrılmaz → bizim sayaç da `isPaused()` iken ilerlemez. Renk adı dil anahtarları 4. adımda.
3. ✅ HUD: `HELD_ITEM_TOOLTIP` sarmalayıcı, büyü okuma (eşya + kitap), çizim, solma. Oyun testi + ekran görüntüleri.
   **Kullanıcı onayladı (2026-12-12):** satır aralığı 10 px (sonra 9 px, §5.2), renkler ve küçük ekranda 4 satır sınırı kalıyor.
   - Mixin yok. `TimerSyncTest`: 331 tikte bizim zamanlayıcı = vanilya `toolHighlightTimer` (0 fark); senaryolar:
     yuva değişimi, boş el, aynı tür+ad başka yığın, ad değişimi, hasar değişimi, duraklatma, bildirim süresi ×2,5, eşya atma.
   - `HudScreenshotTest` (1920×1080, otomatik ölçek 4): 3 büyü (hayatta kalma/yaratıcı), 7 büyü (lanet üstte, "+3 daha"),
     427×240'ta 7 büyü ("+4 daha"), kitap, ipucunda gizli büyüler / tüm ipucu gizli / büyüsüz / liste kapalı (satır yok),
     solma (saydamlık 128), GUI ölçeği 2 ve 4. Satırların metni, rengi ve sayısı kodla da denetleniyor.
   - Bilinen: saldırı göstergesinin "dolu" hali (16×16, canlıya bakarken tam şarjda) orta+25'e iner; o anda adın
     üstüyle çakışabilir. **Karar: 5. adımda ele alınacak.**
   - `08-zirh-kabarcik-sari-kalp` (kullanıcı isteği): tam elmas zırh + su altı + emilim X (3 kalp sırası). Bulgu: listenin
     alttaki iki satırı ("Savurma I", "+3 daha") zırh simgeleri ve en üst sarı kalp sırasıyla çakışıyor; kabarcıklar
     (sağ sütun, h−49) çakışmıyor. Vanilya adı da çok sıralı kalpte zırh sırasına değebilir (yalnızca daha dar).
     **Öneri (5. adım):** sol/sağ durum çubuklarının üst kenarını vanilya formülüyle hesapla (kalp sırası =
     ⌈(en çok can + emilim) / 20⌉, sıra aralığı max(10 − (sıra − 2), 3), zırh bir sıra yukarıda; sağda yiyecek,
     hava, binek canı). Bir satır ortadaki 20 px'lik boşluktan genişse bloğun tabanını o kenarın üstüne çek; tavan
     aynı kalır, sığmayanlar "+K daha"ya girer. Hesap `core/` içinde (JUnit), oyun testinde 08 ile denetlenir.
4. ✅ Ayar ekranı + B tuşu + Mod Menu (Mod Menu sürümü burada indirilir).
   - Mod Menu **20.0.5** (Modrinth'te 26.2 için en yeni kararlı, 2026-12-10). `modCompileOnly`; jar'a girmez;
     `fabric.mod.json` → `suggests`. `./test.sh gametest-modmenu` aynı testleri Mod Menu yüklüyken çalıştırır ve
     modun Mod Menu girişinin `SettingsScreen` açtığını denetler (görüntü 14).
   - Ctrl+B ve (yalnızca macOS'ta) Cmd+B ekranı açmaz: vanilya anlatıcı kısayolu macOS'ta Cmd+B
     (`InputQuirks.REPLACE_CTRL_KEY_WITH_CMD_KEY`). Ctrl her sistemde yok sayılır.
   - Ayar ekranı: solda 5 ayar (liste, en fazla satır 1–10, 3 renk düğmesi), sağda örnek 7 büyülü kılıçla canlı
     önizleme; "Varsayılana dön", "Bitti". `SettingsScreenTest` gerçek fare tıklamalarıyla dener, dosyayı diskten
     yeniden okur. Görüntüler: 10 (TR), 11 (değişmiş), 12 (EN), 13 (Kontroller → "Ekranda Büyüler" → B).
   - `LangKeysTest`: 10 hazır renk adı, "Özel" ve "+K daha" anahtarları iki dil dosyasında da var.
5. ✅ Ayar ekranı arka planı + durum çubukları + büyük saldırı göstergesi + Ekranda Envanter ile birlikte.
   - Ayar ekranı artık oyunun standart ekran arka planını kullanıyor (oyun içinde bulanık + koyu; `ModScreen`
     arka planı ezmiyor). Görüntü 10 yeniden alındı.
   - Durum çubukları (`core/StatusBars`, 8 JUnit): vanilya 26.2 `Hud` formülleriyle sol sütunun (kalpler, zırh) ve
     sağ sütunun (yiyecek ya da binek canı, hava kabarcıkları) üst kenarı. Blok (ad dahil, yazı şeridi payıyla) ortadaki
     20 px'lik boşluktan genişse ve bir sütunla yatayda kesişiyorsa tabanı `min(ad yeri, sütun üstü − 10)` olur;
     tavan aynı, sığmayanlar "+K daha"ya. Vanilya düzeninde (1 kalp sırası, zırh/kabarcık) taban değişmez.
     08 yeniden: zırh sırası h−67, blok tabanı h−77 → 480×270'te 4 satır (lanet + 2 büyü + "+4 daha"); oyun testi
     sütun üst kenarlarını (h−67, h−49) ve çizilen bloğun onların üstünde kaldığını denetliyor.
   - Büyük saldırı göstergesi (`compat/HudState.fullAttackIndicator`: vanilya `Hud.extractCrosshair` koşulunun
     aynası — canlı hedef, tam şarj, saldırı gecikmesi > 5, hedef canlı, `ATTACK_RANGE` menzili) çizilen karelerde
     tavan orta+27. Not: bu karelerde satır sayısı bir azalabilir (480×270'te 5 → 4); canlıdan bakış ayrılınca geri
     gelir. Görüntü 16: yapay zekâsız köylüye bakarken; test bloğun gösterge altından başladığını denetliyor.
   - Ekranda Envanter: (ilk hâli) yüklüyse tavan 28 — 7. adım düzeltmesinde kaldırıldı (§5.2). `./test.sh gametest-birlikte` (§5.3) +
     `BirlikteTest`: envanter dolu, zırh + kalkan, 7 büyülü kılıç; 1920×1080'de GUI 2 (5 satır) ve 4 (4 satır).
     Ekranda Envanter'in o karede çizdiği paneller (`EkrandaEnvanter.HUD.lastRects()`, yansıtmayla; derleme
     bağımlılığı yok) ile bizim blok kesişmiyor. Görüntüler `15-birlikte-gui2`, `15-birlikte-gui4`.
     Ekranda Envanter yüklüyken `HudScreenshotTest` atlanır (tavan farklı); diğer oyun testleri onunla da geçiyor.
6. ✅ Simge, README (TR + EN, dürüst not), CHANGELOG, KONTROL.md, jar `dist/`.
   - Simge: kullanıcı 3. seçeneği (parlayan kılıç + "V" rozeti) seçti, zemin Ekranda Envanter simgesindeki gibi
     gökyüzü + çimen + toprak (aynı aile). Küçük boyda okunsun diye kılıç ve rozete 1 px koyu dış çizgi, kıvılcımlar
     beyaz. `docs/simge-secenekleri/secenek-3b.png` → `assets/ekrandabuyuler/icon.png` (128×128); öteki seçenekler ve
     karşılaştırmalar `docs/simge-secenekleri/` içinde kalır. Üretici: `scripts/simge-ciz.py`.
   - `fabric.mod.json`: simge + ana sayfa/kaynak/hata bildirimi bağlantıları.
   - README ekran görüntüleri `docs/ekran-goruntuleri/` (oyun testinden).
   - Sıradaki: kullanıcı jar'ı kendi 26.2 profilinde KONTROL.md'ye göre dener. Sonra `v0.1.0` etiketi + GitHub
     release (**onayla**); depoyu herkese açmak ayrı onay.
7. ✅ Düzeltme (kullanıcının gerçek oyun denemesi: Ekranda Envanter ile liste gereğinden kısa). §5.2'deki engel
   kutuları, 9 px satır aralığı, en az bir büyü kuralı, yansıtma hatasında güvenli geri çekilme.
   - Önceki test neden kaçırdı: `BirlikteTest` envanteri hep dolduruyordu, daha büyük GUI (480×270) kullanıyordu,
     Ekranda Envanter ile zırh/emilim senaryosu yoktu ve yalnızca çakışmayı denetliyordu (satır sayısını değil).
   - `BirlikteTest` artık a–e senaryolarında satır sayısını (a5 b3 c3 d2 e5), en az bir büyüyü, lanetin üstte
     olduğunu ve çizilen alanlarla çakışmamayı denetler; yerleşim düzenleyicide panel gerçek fare sürüklemesiyle
     taşınır (f: yukarı-sağa → 5 satır; g: adın hizasına → 2 satır) ve sıfırlanır; bozuk okuyucu (sınıf/yöntem yok)
     → tek uyarı, 5 satır.
   - Oyun testi penceresi öne gelip odak almaz: yalnızca gametest kaynak kümesinde ön başlatma
     (`WindowFocusSetup`, macOS menü çubuğu ipucu) + `WindowFocusMixin` (`GLFW_FOCUS_ON_SHOW` kapalı). Jar'a girmez.

8. ✅ v0.1.0 yayımlandı (2026-12-12): CHANGELOG tarihli, `v0.1.0` etiketi, GitHub release (jar + `SHA256SUMS.txt`,
   Türkçe not + İngilizce özet, "Claude Code yardımıyla yapıldı" notu). Release'ten geri indirilen jar'ın SHA-256'sı
   yerel dosyayla aynı: `12155a63e7401263c54554c3c78ac32a53107b2c458fd968dfa3f69886e5dee6`.
9. ✅ Depo herkese açıldı (2026-12-12). Önce tarama: bütün geçmiş (9 commit, 1 etiket, 324 nesne; force push yok)
   kişisel bilgi/yol/token için temiz; yazar kimlikleri Ekranda Envanter'le aynı (GitHub noreply); başka modun
   dosyası yok; görüntülerde kişisel bilgi ve PNG üst verisi yok. Açıldıktan sonra README bağlantıları oturumsuz 200,
   oturumsuz indirilen jar'ın SHA-256'sı doğru. Konu etiketleri: minecraft, fabric, fabric-mod, minecraft-mod, hud.

**v0.2 (1.21 → 26.4) — yapılacaklar**
- [ ] Düğümler Ekranda Envanter'in sırasıyla: 26.4 → 26.3 → 26.1 → 1.21.11 → … → 1.21; her düğümde `./test.sh`,
      oyun testleri ve `gametest-max`. Ayrıntı Ekranda Envanter PLAN.md §2.2.
- [ ] Bilinen farklar `compat/` içinde: HUD kaydı (1.21.4–1.21.5 katman API'si; 1.21–1.21.3'te `HELD_ITEM_TOOLTIP`
      yok → `compat/mixin/` içinde küçük mixin), büyü bileşenleri (1.21'den beri var), tuş/ekran olayları
      (26.3+ SDL: `InputConstants`).
- [ ] Durum çubuğu kuralını (`core/StatusBars`) her sürümün vanilya koduyla karşılaştır.
- [ ] Ekranda Envanter ile birlikte testi (`gametest-birlikte`, a–g senaryoları) her düğümde.
- [ ] (İsteğe bağlı, onayla) Ekranda Envanter ile `ObjectShare` haberleşmesi; yansıtmanın yerini alır (§5.2).
- [ ] Her sürüm için jar + `SHA256SUMS.txt`, README indirme tablosu, CHANGELOG; release (**onayla**).

---

## 8. Simge fikirleri (Minecraft tarzı piksel, 32×32 çizim → 512×512, kendi tasarımımız)

`scripts/simge-ciz.py` (Ekranda Envanter'deki üreticinin yapısı; çizimler yeni) üç seçeneği `docs/simge-secenekleri/`
içine üretir; kullanıcı seçer.

1. **Kısayol yuvası + liste:** koyu zeminde vurgulu bir kısayol yuvası, içinde kılıç silueti; yuvanın üstünde
   modun kendisini anlatan üç kısa yatay çizgi: altın, gri, kırmızı (ad + büyüler + lanet).
2. **Açık büyü kitabı:** mor-lacivert kapaklı açık kitap; sayfalardan yukarı doğru yükselen piksel kıvılcımlar ve
   sayfalarda üç renkli satır. "Kitabın içini okuma" fikri.
3. **Parlayan kılıç + rozet:** çapraz duran, kenarı parıltılı kılıç; sağ alt köşede küçük "V" seviye rozeti
   (altın zemin). En sade ve küçük boyutta en okunaklı olan.

Oyun dokusu kullanılmaz; renkler ve şekiller bizim. (Modrinth'e yüklenmediği için Modrinth'in yapay zekâ görseli
kuralı bu projeyi etkilemez; yine de README'de simgenin Claude Code yardımıyla çizildiği yazılır.)

---

## 9. README notu

README'de (TR + EN) dürüst not: **"Claude Code yardımıyla yapıldı; fikir, tasarım ve testler bana ait."**
Dağıtım yalnızca GitHub Releases (Modrinth'e yüklenmiyor). Held Item Info'dan esinlenildiği, kodunun kullanılmadığı belirtilir.

---

## 10. Kararlar (2026-12-12, önerilerin hepsi kabul)

1. "+K daha" satırı N'nin içinde sayılır (7 büyü, N=5 → 4 büyü + "+3 daha").
2. Tek seviyeli büyüler sade renkte kalır.
3. Lanetler hep en üstte.
4. Ad yukarı kayar, liste aşağıdan yukarı uzar. (Güncellendi: Ekranda Envanter için sabit tavan yerine çizilen
   alanlardan kaçma, §5.2.)
5. Ctrl basılıyken B yok sayılır.
6. ~10 hazır renk arasında dönen düğme; serbest renk yalnız JSON'dan.

Ek kurallar: ipucunda gizlenen büyüler gösterilmez (§4.3, testli); `gametest-birlikte` jar'ı göreli yoldan ya da
ortam değişkeninden bulur (§5.3); Mod Menu `suggests` içinde (§4.8).

Ek kararlar (2026-12-12, düzeltme): seçenek A (yalnızca gerçekten çizilenden kaç) + 9 px satır aralığı; en az bir
büyü her zaman, yalnızca "+K daha" asla; Ekranda Envanter okunamazsa tek uyarı + panel yok sayılır.

### İlk sorular (arşiv)

1. **Satır sınırı:** N satıra "+K daha" satırı dahil mi? (Öneri: dahil → 7 büyü, N=5 → 4 büyü + "+3 daha".)
2. **Tek seviyeli büyüler** (Onarım, İpeksi Dokunuş, Sonsuzluk) en yüksek seviye rengini alsın mı? (Öneri: hayır, sade.)
3. **Sıra:** oyunun ipucu sırası mı, yoksa lanetler hep en üstte mi? (Öneri: lanetler en üstte, "+K daha"nın içinde
   gizlenmesinler; geri kalanı oyunun sırası.)
4. **Konum ve çakışma:** ad yukarı kayar, liste adın altına (adın eski yerine) gelir, blok yukarı büyür — uygun mu?
   Ekranda Envanter için v0.1'de "tavan" (§5.2) yeterli mi, yoksa doğrudan v0.2'deki haberleşmeyi mi yapalım?
5. **Ctrl+B:** Ctrl basılıyken B'yi yok sayalım mı (anlatıcı kısayoluyla çakışmasın)? (Öneri: evet.)
6. **Renk seçenekleri:** her renk için ~10 hazır renkli döngülü düğme yeterli mi, yoksa serbest RGB/hex girişi de olsun mu?
   (Öneri: hazır renkler; serbest renk yalnız JSON'dan.)
