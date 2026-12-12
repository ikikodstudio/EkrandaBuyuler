# Ekranda Büyüler — Plan

İstemci tarafı Fabric HUD modu. Oyuncu elindeki eşyayı değiştirince vanilya oyun kısayol çubuğunun üstünde eşyanın
adını kısa süre gösterir; bu mod o adın altında eşyanın büyülerini listeler.

Mod kimliği: `ekrandabuyuler` (değişmez). Depo: `ikikodstudio/EkrandaBuyuler` (2026-12-12'den beri herkese açık), MIT lisans.
Kardeş proje ve yapı örneği: Ekranda Envanter (`../EkrandaEnvanter`). Bilgiler 2026-12-12 tarihinde Ekranda Envanter'in
dosyalarından ve Gradle önbelleğindeki Minecraft 26.2 / Fabric API 0.161.1+26.2 jar'larından alındı.

**Durum:** v0.1.0 (26.2) ve **v0.2.0 (1.21 → 26.4) ✅ yayımlandı (2026-12-12).** Sıradaki: ObjectShare, ayrı iş
(önce Ekranda Envanter v0.3.0; §11.6, onayla).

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
| **v0.2** | 1.21 → 26.4. Ekranda Envanter'in gruplarına dayanır, ama 1.21.4 ile 1.21.5 bizde ayrı jar (11 jar); ayrıntı §11.1. |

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

**v0.2'ye öneri:** `ObjectShare` ile haberleşme; yansıtmanın yerini alır. Ekranda Envanter'de de değişiklik
gerektirdiği için ayrı iş (§11.6), onaysız yapılmaz.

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

**v0.2 (1.21 → 26.4) ✅ v0.2.0 yayımlandı (2026-12-12)**: plan, aşamalar, test planı ve ilerleme **§11**'de.

**Sıradaki:** ObjectShare (§11.6), ayrı iş; Ekranda Envanter'de de değişiklik gerektirdiği için onayla başlar.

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

---

## 11. v0.2 planı: Minecraft 1.21 → 26.4 (2026-12-12'de onaylandı; kararlar §11.12) ✅ v0.2.0 yayımlandı

Kaynak (2026-12-12): Ekranda Envanter v0.2.0 (PLAN.md §2, §7 adım 10–11; `build.gradle.kts`, `GuiMixin`,
`gametest/legacy/`) ve `~/.gradle` önbelleğindeki (Ekranda Envanter'den kalan) Mojang adlı oyun jar'ları ile
Fabric API jar'ları. Sınıflar `javap` ile **salt okunarak** karşılaştırıldı; hiçbir şey indirilmedi.
Aşağıda "✔" ile işaretli farklar bu yolla doğrulandı, "?" olanlar uygulama sırasında doğrulanacak.

### 11.1 Sürüm listesi (11 düğüm = 11 jar)

Ekranda Envanter'in 10 grubu temel alındı. **Tek fark:** EE 1.21.4 ile 1.21.5'i tek jar yaptı (onun derlenmiş
sınıfları iki sürümde bayt bayt aynıydı), bizde olmaz: 1.21.5'te büyü gizleme bileşeni (`TOOLTIP_DISPLAY`) ve
`Inventory.getSelectedItem()` geliyor, 1.21.4'te `HIDE_TOOLTIP` + `ItemEnchantments.showInTooltip` ve
`getSelected()` var ✔. Bu yüzden 1.21.4 ve 1.21.5 ayrı düğüm olur (soru 1'de 1.21.2–1.21.4 birleştirme denemesi önerisi var).

| # | Düğüm | `fabric.mod.json` aralığı | Jar başlığı (`mod.mc_title`) | Java | Fabric API (derleme) | Loader (min) | En yüksek sürüm testi | EE jar'ı (birlikte testi) |
|---|---|---|---|---|---|---|---|---|
| 1 | `1.21-fabric` | `>=1.21 <=1.21.1` | 1.21-1.21.1 | 21 | 0.116.19+1.21.1 | 0.15.11 | 1.21.1 | `+mc1.21-1.21.1` |
| 2 | `1.21.2-fabric` | `>=1.21.2 <=1.21.3` | 1.21.2-1.21.3 | 21 | 0.114.1+1.21.3 | 0.16.8 | 1.21.3 | `+mc1.21.2-1.21.3` |
| 3 | `1.21.4-fabric` | `1.21.4` | 1.21.4 | 21 | 0.119.4+1.21.4 | 0.16.9 | (tek sürüm; ara adlı jar) | `+mc1.21.4-1.21.5` |
| 4 | `1.21.5-fabric` | `1.21.5` | 1.21.5 | 21 | 0.128.2+1.21.5 | 0.16.10 ✔ | (tek sürüm; ara adlı jar) | `+mc1.21.4-1.21.5` |
| 5 | `1.21.6-fabric` | `>=1.21.6 <=1.21.8` | 1.21.6-1.21.8 | 21 | 0.128.2+1.21.6 | 0.16.13 | 1.21.8 | `+mc1.21.6-1.21.8` |
| 6 | `1.21.9-fabric` | `>=1.21.9 <=1.21.10` | 1.21.9-1.21.10 | 21 | 0.134.1+1.21.9 | 0.17.0 | 1.21.10 | `+mc1.21.9-1.21.10` |
| 7 | `1.21.11-fabric` | `1.21.11` | 1.21.11 | 21 | 0.141.7+1.21.11 | 0.17.3 | (tek sürüm; ara adlı jar) | `+mc1.21.11` |
| 8 | `26.1-fabric` | `~26.1` | 26.1-26.1.2 | 25 | 0.155.4+26.1.2 | 0.18.4 | 26.1.2 | `+mc26.1-26.1.2` |
| 9 | `26.2-fabric` ← v0.1 | `~26.2` | 26.2 | 25 | 0.161.1+26.2 | 0.18.4 | — | `+mc26.2` |
| 10 | `26.3-fabric` | `~26.3` | 26.3 | 25 | 0.169.0+26.3 | 0.19.3 | — | `+mc26.3` |
| 11 | `26.4-fabric` | `~26.4` | 26.4 | 25 | 0.169.3+26.4 | 0.20.0 | — | `+mc26.4` |

- Değerler EE'nin `stonecutter.properties.toml`'undan alındı. 1.21.5 satırı yeni: Fabric API 0.128.2+1.21.5'in kendi
  `depends` alanı loader ≥ 0.16.10 istiyor ✔. Bütün bu Fabric API ve Minecraft sürümleri önbellekte zaten var ✔.
- `stonecutter.properties.toml`'a düğüm başına `test.max_mc`, `test.max_fabric_api` (EE'deki gibi) ve yeni
  `test.ee_title` (birlikte testinde hangi EE jar'ının kullanılacağı; 1.21.4 ve 1.21.5 aynı EE jar'ını kullanır) eklenir.
- 26.4.1 bugün yalnızca RC; desteklenmez (`~26.4` 26.4.x'i kapsar, yayımlanınca denenir).

### 11.2 Sürüm farkları (bizim kodu etkileyenler)

| Konu | 1.21–1.21.1 | 1.21.2–1.21.3 | 1.21.4 | 1.21.5 | 1.21.6–1.21.8 | 1.21.9–1.21.10 | 1.21.11 | 26.1 | 26.2 | 26.3 | 26.4 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Eşya adı HUD parçası (Fabric) ✔ | yok | yok | yok (`HOTBAR_AND_BARS` katmanının içinde) | aynı | `HELD_ITEM_TOOLTIP` | ← | ← | ← | ← | ← | ← (+ `update`) |
| Vanilya adı çizen yöntem ✔ | `Gui.renderSelectedItemName(GuiGraphics)` | ← | ← | ← | ← | ← | ← | `Gui.extractSelectedItemName` | `Hud.extract…` | ← | ← |
| Sayaç alanı ✔ | `Gui.toolHighlightTimer` | ← | ← | ← | ← | ← | ← | ← | `Hud.toolHighlightTimer` | ← | ← |
| Ad çizimi ✔ | `drawStringWithBackdrop` | ← | ← | ← | ← | ← | ← | `textWithBackdrop` | ← | ← | ← |
| Çizim yığını ✔ | `PoseStack` (3B) | ← | ← | ← | `Matrix3x2fStack` (2B) | ← | ← | ← | ← | ← | ← |
| İpucunda gizleme ✔ | `HIDE_TOOLTIP` + `ItemEnchantments.showInTooltip` (paket içi alan; `withTooltip(bool)` açık) | ← | ← | `TOOLTIP_DISPLAY` | ← | ← | ← | ← | ← | ← | ← |
| Seçili eşya ✔ | `getSelected()` | ← | ← | `getSelectedItem()` | ← | ← | ← | ← | ← | ← | ← |
| Hava kabarcığı ✔ | `renderPlayerHealth` içinde | ayrı `renderAirBubbles` | ← | ← | ← | ← | ← | `extractAirBubbles` | ← | ← | ← |
| Saldırı menzili (`ATTACK_RANGE`) ✔ | yok | yok | yok | yok | yok | yok | var | ← | ← | ← | ← |
| Anlatıcı kısayolu (Cmd/Ctrl+B) ✔ | `Screen.hasControlDown()` | ← | ← | ← | ← | `InputQuirks` | ← | ← | ← | ← | ← |
| Pencere ✔ | GLFW, `Window.getWindow()` | ← | ← | ← | ← | GLFW, `handle()` | ← | ← | ← | **SDL** | SDL |
| Tuş/ekran olayları, `GuiGraphics` adı, `ResourceLocation`/`Identifier`, `KeyBindingHelper`/`KeyMappingHelper`, ekran `render`/`extractRenderState` | EE PLAN §2.2 ve EE `compat/` ile aynı; o dallar kopyalanır | | | | | | | | | | |

Değişmeyenler ✔ (1.21 ile 26.2 karşılaştırıldı): sayaç kuralı ve saydamlık formülü (`timer × 256 / 10`, en çok 255),
adın yeri (`guiHeight − 59`, yaratıcıda +14), büyü bileşenleri (`ENCHANTMENTS`, `STORED_ENCHANTMENTS`),
`EnchantmentTags.TOOLTIP_ORDER` / `CURSE`, `Enchantment.description()`. 1.21'de saklanan büyüler de bileşen olarak
çiziliyor; `HIDE_ADDITIONAL_TOOLTIP` onları gizlemiyor ✔ (bizim kural da gizlememeli).

### 11.3 Eşya adını sarma: her sürümde aynı davranış

Hedef her sürümde aynı: vanilya ad çizimi bir `Runnable` olarak `EnchantmentHud.render(canvas, mc, vanillaName)`'e
verilir (liste yoksa vanilya olduğu gibi çizilir). Değişen yalnızca kanca (`fabric/` ve `compat/mixin/` içinde):

| Sürüm | Kanca |
|---|---|
| 26.4 | `replaceElement(HELD_ITEM_TOOLTIP, vanilla -> new HudElement(){…})`: `update(delta)` **her zaman** vanilyaya iletilir (EE'de öğrenildi), çizim `extractRenderState(g)` içinde. |
| 26.1–26.3 | Bugünkü kod: `extractRenderState(g, delta)` sarmalayıcısı. |
| 1.21.6–1.21.11 | Aynı sarmalayıcı, yöntem adı `render(g, delta)`. |
| 1.21–1.21.5 | **Küçük mixin** `compat/mixin/SelectedItemNameMixin` (yalnızca bu üç jar'da listelenir; EE'deki gibi şablon `ekrandabuyuler.mixins.json` + `${mixins}`, dosya diğer sürümlerde tümüyle yorum satırı). `Gui.renderHotbarAndDecorations` içindeki `renderSelectedItemName(g)` çağrısı MixinExtras `@WrapOperation` ile sarılır: `EnchantmentHud.render(…, () -> original.call(gui, g))`. Böylece Fabric sarmalayıcısıyla aynı biçim olur; başka modların sarmalayıcılarıyla zincirlenir, pose itme/geri alma tek yerde kalır. MixinExtras Fabric Loader ≥ 0.15'e gömülü (? 0.15.11'de `@WrapOperation` var mı, ilk iş olarak denetlenir; yoksa yedek: `@Inject(HEAD, cancellable)` + `@Invoker` + yeniden giriş bayrağı, `try/finally` içinde pose). 1.21.4–1.21.5'te Fabric katman API'si de var ama adı ayrı katman olmadığı için kullanılmaz. |

- Zamanlayıcı her sürümde `core/HighlightTimer` (tek kural). Mixin olan sürümlerde de vanilya alanı okunmaz;
  böylece davranış ve testler her sürümde aynı kalır.
- **Sayaç eşleşmesi testi (her düğümde):** `TimerSyncTest` (eski sürümlerde eşdeğeri) her tikte bizim değerimizi
  vanilyanın özel alanıyla karşılaştırır: `Gui.toolHighlightTimer` (≤ 26.1) ya da `Hud.toolHighlightTimer` (≥ 26.2).
  Alan yalnızca testte okunur (oyun testi kaynak kümesinde `@Accessor` mixin'i ya da yansıtma; sınıf adı
  `gametest/compat/TestCompat` içinde). Senaryolar v0.1'deki gibi: yuva değişimi, boş el, aynı tür+ad başka yığın,
  ad değişimi, hasar değişimi, duraklatma, bildirim süresi ×2,5, eşya atma. Beklenen: 0 fark.
- **Kanca çalışıyor mu:** her karede sarmalayıcının çağrıldığı sayılır; büyülü kılıç seçilince `lastLayout` dolu ve
  kare sayacı artıyor olmalı (mixin sessizce uygulanmazsa ya da Fabric öğesi yeniden adlandırılırsa yakalar).
- **Vanilyayı bozmama:** büyüsüz eşyada mod açık/kapalı iki görüntü piksel piksel aynı (v0.1'deki `buyusuz`).

### 11.4 Sürüme göre kurallar (her düğümde test edilir)

**Gizli büyüler** (`core/TooltipVisibility` aynı kalır; yalnızca okuma `compat/Enchantments` içinde koşullu):
- ≥ 1.21.5: bugünkü kod (`TOOLTIP_DISPLAY`: `hideTooltip`, `hiddenComponents`).
- 1.21–1.21.4: tüm ipucu gizli = `stack.has(HIDE_TOOLTIP)`; büyüler gizli = `showInTooltip` yanlış. Alan paket
  içi olduğu için mixin'siz yol: `ench.equals(ench.withTooltip(true))` (? `equals` bayrağı karşılaştırıyor mu,
  denetlenir; değilse `compat/mixin/` içinde tek satırlık salt okunur `@Accessor`). Aynı kural saklanan büyülere de.
- Test: büyüleri gizlenmiş kılıç, saklanan büyüleri gizlenmiş kitap, tüm ipucu gizli, ve `HIDE_ADDITIONAL_TOOLTIP`
  olan kitap (liste **görünmeli**, vanilya ipucuyla aynı). Eşyalar komutla değil kodla kurulur (`gametest/TestItems`,
  sürüm farkı `TestCompat` içinde); komut sözdizimi 1.21.5'te değişti.

**Durum çubukları** (`core/StatusBars`): her düğümde vanilya `renderPlayerHealth` / `renderArmor` /
`renderAirBubbles` / `renderVehicleHealth` bytecode'u 26.2 kuralıyla karşılaştırılır. Bilinen olası fark:
1.21–1.21.1'de kabarcık kodu `renderPlayerHealth` içinde ✔ (görünme koşulu ve yeri farklı olabilir; 1.21.2'de
kabarcıkların patlama/boş hali geldi). Fark çıkarsa kural `core/` içinde koşulsuz kalır, sürüme göre değişen değer
`compat/HudState`'ten parametre olarak verilir (JUnit ile iki hali de test edilir).
- Test senaryoları (her düğümde, 427×240 ve 1920×1080/GUI 4): 08 tam elmas zırh + su altı + emilim X (3 kalp
  sırası, zırh, kabarcık), **yeni** binek: canı 30 kalp olan ata binilmiş (sağ sütunda 3 sıra binek canı),
  yaratıcı (çubuk yok, ad 14 px aşağı). Kodla denetlenen: sütun üst kenarları, çizilen bloğun onların üstünde kalması,
  satır sayısı.

**En az bir büyü:** yer olmasa da 1 büyü + "+K daha". Her düğümde Ekranda Envanter'e bağlı olmadan denenir:
oyun testinde `InventoryModPanels.of(…)` ekranın tamamını kaplayan **sahte panel** veren bir test sınıfına
yöneltilir (oda = 0) → tam olarak 1 büyü + "+K daha", lanet varsa o büyü lanettir. Birlikte testinde ayrıca h
senaryosu (aşağıda).

**Saldırı göstergesi** (`compat/HudState.fullAttackIndicator`): menzil denetimi yalnızca ≥ 1.21.11 (`ATTACK_RANGE`);
öncesinde vanilya koşulu menzilsiz (? her sürümde `renderCrosshair` ile karşılaştırılır). Görüntü 16 her düğümde.

**Tuş B:** her sürümün `Options` varsayılanlarında B'nin boş olduğu, F3+B'nin B tıklamasını iptal ettiği ve
anlatıcı kısayolu (< 1.21.9: `Screen.hasControlDown()`, macOS'ta Cmd) `javap` ile denetlenir; `ctrl-b` testi her düğümde.

### 11.5 Yapı (EE'den kopyalanır)

- `settings.gradle.kts`: 11 düğüm (26.4 → 1.21), `vcsVersion = "26.2-fabric"`, `-max` düğümü (`ekranda.maxOf`,
  `ekranda.maxMc`).
- `build.gradle.kts`: `-max` düğümü (kod derlemez, grubun dağıtılacak jar'ını en yüksek sürümde yükler),
  < 1.21.4'te `gametest/legacy/` düzeneği (Fabric istemci oyun testi API'si ilk kez 1.21.4'te), mixin listesi şablonu
  (< 1.21.6), Mod Menu düğüm başına (`deps.modmenu`).
- `test.sh`: `gametest-max <düğüm>`, `gametest-birlikte` her düğümde ve `-max` düğümünde (EE jar'ı `test.ee_title`'dan;
  `EKRANDA_ENVANTER_JAR` / `EKRANDA_ENVANTER_DIR` yine geçerli), **yeni** `./test.sh tum-surumler`: bütün düğümlerde
  `check` + `gametest` + `gametest-max` + `gametest-birlikte` + `gametest-modmenu`, sonunda Türkçe özet tablosu
  (düğüm × test: geçti/kaldı, sayaç farkı, satır sayıları).
- `build.sh all` → 11 jar + tek `SHA256SUMS.txt`.
- `compat/`: EE'deki `McCompat`, `ModScreen`, `Widgets`, `IntSlider` sürüm dalları; bizim `GuiCanvas` (yazı, arka
  planlı yazı, pose: `PoseStack.pushPose/translate(x,y,z)/popPose` ↔ `Matrix3x2fStack`), `Enchantments`, `HudState`.
- `gametest/compat/TestCompat` (+ eski sürümlerde `LegacyCompat`): EE'deki farklar (`getClientWorld`/`getClientLevel`,
  `withTickDelta`/`withDeltaTicks`, sohbet/bildirim temizleme), sayaç alanının sınıfı, eşya kurma.
- CLAUDE.md onaydan sonra 0. aşamada güncellenir (mixin kuralı: "1.21–1.21.5'te tek mixin", düğümler, komutlar).

**Test penceresi öne gelmesin (her sürüm):**
- GLFW sürümleri (1.21 → 26.2): bugünkü `WindowFocusSetup` (`GLFW_COCOA_MENUBAR` kapalı) + `WindowFocusMixin`
  (`GLFW_FOCUS_ON_SHOW` kapalı); pencere tutamacı < 1.21.9 `getWindow()`, sonra `handle()` (`TestCompat`).
  Eski sürüm düzeneği de aynı oyun testi modunu yüklediği için mixin orada da çalışır.
- SDL sürümleri (26.3, 26.4): GLFW çağrıları etkisiz. Yerine SDL ipuçları: `SDL_HINT_MAC_BACKGROUND_APP = "1"`
  (GLFW menü çubuğu ipucunun karşılığı) ve `SDL_HINT_WINDOW_ACTIVATE_WHEN_SHOWN = "0"`. 26.3 `Window` sınıfı
  `SDLHints.SDL_SetHint` kullanıyor ✔; ipucunun `SDL_Init`'ten önce verilmesi gerekir (? ön başlatmada mı, yoksa
  `Window` kurucusunun başında mı; oyunun kendi ipuçlarını ezmediği denetlenir). Yalnızca gametest kaynak kümesinde.
- **Otomatik denetim (yeni):** `test.sh` oyun testi sürerken her saniye ön plandaki uygulamayı `lsappinfo front`
  ile okur (izin gerektirmez); test penceresi bir kez bile öne gelirse özet tabloda "pencere öne geldi" yazar.

### 11.6 Ekranda Envanter ile birlikte

- **Bugün (v0.2'de kalır):** `EkrandaEnvanter.HUD.lastRects()` yansıtmayla. EE'nin kendi sınıfları karartılmadığı
  için 1.21.x jar'larında da aynı adla okunur; yine de her düğümde test edilir. Okunamazsa tek uyarı + panel yok sayılır.
- **Birlikte testi her düğümde, o sürümün EE jar'ıyla** (`../EkrandaEnvanter/dist/` içinde 10 jar'ın hepsi hazır ✔):
  a–e (satır sayıları a5 b3 c3 d2 e5), f–g (yerleşim düzenleyicide gerçek fare sürüklemesi; eski sürümlerde ekran fare
  yöntemleriyle, EE'nin `LegacySettingsTest`'i gibi), **yeni h**: panel adın tam üstüne sürüklenir → en az bir büyü;
  bozuk okuyucu → tek uyarı. EE 1.21–1.21.3'te kendi `GuiMixin`'ini kullanıyor (`renderCameraOverlays`,
  `renderEffects`); bizim mixin başka yöntemde, çakışma beklenmez (yine de birlikte testi bunu da denetler).
- **Ayrı iş (EE'de de değişiklik gerektirir, şimdi yapılmaz): Fabric `ObjectShare`.**
  Fabric Loader'ın mod arası paylaşım alanı (`FabricLoader.getInstance().getObjectShare()`, bütün hedef loader'larda var).
  - EE kendi `onInitializeClient`'inde koyar: anahtar `ekrandaenvanter:hud_rects_v1`, değer yalnızca JDK
    türleriyle `Supplier<List<Map<String, Object>>>` (her öğe: `id`, `x`, `y`, `width`, `height`; envanter paneli için
    doğrudan **dolu yuvaların kapladığı alan**). Ortak sınıf yok, derleme bağımlılığı yok, ad değişikliğinden etkilenmez.
  - Biz `objectShare.whenAvailable("ekrandaenvanter:hud_rects_v1", …)` ile alırız (yükleme sırasından bağımsız).
    Anahtar yoksa (EE 0.1.x / 0.2.0) bugünkü yansıtma yedek olarak kalır. `core/InventoryArea`'daki EE'nin yuva
    düzeni bilgisi (sütun/satır/yuva boyu) gereksiz olur; kırılganlığın asıl kaynağı o.
  - İsteğe bağlı simetri: biz de `ekrandabuyuler:block_v1` (son çizilen blok) koyarız; EE ileride bizden kaçabilir.
  - Sıra: önce EE v0.3.0 (10 jar, anahtar eklenir), sonra bizde okuyucu + iki yolun da (ObjectShare ve yansıtma)
    birlikte testleri. **Onayla ve v0.2.0 yayımlandıktan sonra.**

### 11.7 Test planı (her düğümde)

| Test | Ne denetler | 1.21–1.21.3 | 1.21.4+ |
|---|---|---|---|
| `./test.sh check` | dil, sabit metin, kişisel yol, JUnit (`core/` aynı, sürüm farkı parametreleri dahil), derleme + oyun testi derlemesi | ✔ | ✔ |
| Sayaç eşleşmesi | bizim sayaç = vanilya alanı, her tik, 0 fark (§11.3) | eski düzenekte | `TimerSyncTest` |
| Ekran görüntüleri + kodla denetim | 3/7 büyü, lanet üstte, "+K daha", kitap, solma (saydamlık 128), GUI 2/4, 427×240 | eski düzenekte | `HudScreenshotTest` |
| Gizli büyüler | sürümün kendi gizleme yöntemiyle 4 eşya (§11.4) | ✔ | ✔ |
| Durum çubukları | 08 (zırh+kabarcık+3 kalp sırası), binek canı, yaratıcı (§11.4) | ✔ | ✔ |
| En az bir büyü | sahte tam ekran panel → 1 büyü + "+K daha" | ✔ | ✔ |
| Büyüsüz / kapalı | görüntü vanilyayla piksel piksel aynı | ✔ | ✔ |
| Ayar ekranı + B | B gerçekten basılır, kaydırıcı, renk düğmesi, dosya diskten okunur, Ctrl/Cmd+B açmaz | ekran fare yöntemleriyle | `SettingsScreenTest` |
| `gametest-max` | dağıtılacak jar grubun en yüksek sürümünde (tek sürümlü 1.21.x'te ara adlı jar) | ✔ | ✔ |
| `gametest-birlikte` | o sürümün EE jar'ıyla a–h + bozuk okuyucu | ✔ | ✔ |
| `gametest-modmenu` | Mod Menu girişi ayar ekranını açıyor | ✔ | ✔ |
| Pencere odağı | `lsappinfo` ile öne gelmedi | ✔ | ✔ (26.3+ SDL) |

- `ReferansTest` yalnızca 26.2'de kalır (referans jar'lar 26.2).
- Her düğümün görüntüleri `build/ekran-goruntuleri/<düğüm>[-max|-birlikte|-modmenu]/`; aynı senaryonun 11 sürümdeki
  görüntülerini yan yana koyan bir karşılaştırma görseli (`scripts/karsilastir.py` genişletilir) ile ben bakarım.
- Tahmini süre: düğüm başına 5 oyun testi × ~2–4 dk → `tum-surumler` ~2,5–3,5 saat; test pencereleri arka planda açılır.
- Elle kontrol (KONTROL.md, kullanıcı): her grubun en az bir sürümünde kendi profilinde (jar'ı kullanıcı koyar).

### 11.8 Aşamalar (her aşama `./test.sh` + o düğümün oyun testleri geçince commit; EE'deki sıra: yeniden eskiye)

0. Yapı: 11 düğüm, toml, `-max`, mixin şablonu (boş), `test.sh` (`gametest-max`, birlikte her düğüm, odak denetimi,
   `tum-surumler`), `build.sh all`, CLAUDE.md. Mod Menu sürümleri (onay sonrası indirilir). 26.2 testleri yeniden geçer.
1. **26.4**: `update()` iletimi, ekran yöntemlerinde fare/delta yok, `InputConstants.Type.KEYBOARD`, SDL odak ipuçları.
2. **26.3**: SDL odak ipuçları burada da; `KEYBOARD`.
3. **26.1**: `Gui`/`Hud` ayrımı yok (`Gui.toolHighlightTimer`, `setScreen`/`screen`).
4. **1.21.11**: karartılmış ilk sürüm, Java 21, `GuiGraphics`, `render(g, delta)`, `drawStringWithBackdrop`,
   `drawString`, `KeyBindingHelper`, ara adlı jar testi.
5. **1.21.9**: `ResourceLocation`, `Window.handle()`, `submitOutline` vb. EE dalları.
6. **1.21.6**: ilk `HELD_ITEM_TOOLTIP`; `InputQuirks` yok → `Screen.hasControlDown()`; `getWindow()`; tuş kategorisi düz metin.
7. **1.21.5**: mixin başlar (`@WrapOperation`), `PoseStack`.
8. **1.21.4**: eski gizleme (`HIDE_TOOLTIP`, `showInTooltip`), `getSelected()`; Fabric oyun testi API'sinin olduğu son sürüm.
9. **1.21.2**: eski oyun testi düzeneği (`gametest/legacy/`, EE'den uyarlanır). 1.21.2–1.21.4 birleştirme denemesi (soru 1).
10. **1.21**: kabarcık kuralı (`renderPlayerHealth` içinde), eski düzenek.
11. Bitiş: `./test.sh tum-surumler` temiz, `./build.sh all` (10 jar + SHA256SUMS; 1.21.2–1.21.4 birleşti), README (TR+EN) "hangi sürüme hangi
    dosya" tablosu, CHANGELOG 0.2.0, KONTROL-v0.2.md, `mod.version = 0.2.0`. Release **onayla**. ✅
12. **Sıradaki** (ayrı iş, onayla) ObjectShare (§11.6).

### 11.9 İndirmeler

Önbellekte zaten olanlar ✔: Minecraft 1.21 → 26.4 ve en yüksek sürümleri (1.21.1, 1.21.3, 1.21.5, 1.21.8, 1.21.10,
26.1.2; varlıklar dahil, ~5 GB Loom önbelleği), 13 Fabric API sürümünün hepsi, JDK 21 (`~/.gradle/jdks`).
**Yeni indirilecek tek şey:** 10 düğüm için Mod Menu jar'ı (TerraformersMC Maven, her biri ~1 MB, yalnızca
`modCompileOnly` + `gametest-modmenu`; jar'a girmez). Sürüm numaraları Modrinth'ten bakılıp toml'a yazılır.
**Onay olmadan indirilmez.** Loom'un düğüm başına üreteceği yerel dosyalar (birleştirilmiş/eşlenmiş jar) indirme değildir.

### 11.10 Riskler

1. **Mixin (1.21–1.21.5):** başka bir HUD modu aynı yöntemi iptal ederse liste çizilmez (çökme yok). `@WrapOperation`
   0.15.11'de yoksa yedek yol (§11.3) ya da 1.21 düğümünde loader alt sınırını yükseltmek (soru 3).
2. **Eski gizleme alanı paket içi** (1.21–1.21.4): `withTooltip` eşitlik hilesi tutmazsa tek `@Accessor` gerekir.
3. **Durum çubuğu kuralı sürüme göre farklı** olabilir (özellikle 1.21–1.21.1 kabarcıkları); fark parametreyle çözülür.
4. **Eski oyun testi düzeneği (1.21–1.21.3)** en büyük iş: Fabric API yok, EE'nin `LegacyContext`'i uyarlanır;
   kararsız (zamanlamaya bağlı) test riski. Sayaç testi tik tik ilerlemeyi gerektirir.
5. **SDL odak ipucu** 26.3+'ta oyunun kendi `SDL_SetHint` çağrılarıyla ezilebilir; olmazsa yalnızca uyarı (test geçer,
   özet "pencere öne geldi" der) ve kullanıcıya sorulur.
6. **11 jar** (EE 10): README tablosu iki modda farklı satır sayısı gösterir; oyuncu için 1.21.4 ve 1.21.5 ayrı dosya.
7. **Yansıtma** EE'nin gelecekteki bir sürümünde kırılabilir (çökme yok, tek uyarı); kalıcı çözüm ObjectShare.
8. **Süre:** her düğümde 5 oyun testi; toplam birkaç saat oyun penceresi açılıp kapanır (öne gelmez).
9. **Fabric API eşleşmesi:** oyuncunun Fabric API'si en az derlemedeki sürüm olmalı; README'de not.

### 11.11 Sorular (arşiv; cevaplar §11.12)

1. **Jar sayısı:** 1.21.4 ve 1.21.5 ayrı (zorunlu fark) → 11 jar. 1.21.2–1.21.4'ün tek jar olmasını (iki sürüme
   karşı derlenen sınıflar bayt bayt aynıysa ve jar 1.21.4'te oyun testinden geçerse) deneyeyim mi?
   (Öneri: evet dene; tutmazsa 11 jar.)
2. **Mod Menu:** 10 düğüm için Mod Menu jar'ları (~10 × 1 MB) indirilsin mi? (Öneri: evet; yalnızca derleme ve test.)
3. **1.21–1.21.5 mixin'i:** MixinExtras `@WrapOperation` (Fabric Loader'a gömülü) kabul mü; 0.15.11'de yoksa yedek
   `@Inject` + `@Invoker` mi, yoksa 1.21 jar'ında loader alt sınırını yükseltmek mi? (Öneri: `@WrapOperation`,
   olmazsa `@Inject` + `@Invoker`; loader alt sınırı değişmesin.)
4. **Eski sürüm (1.21–1.21.3) test kapsamı:** 1.21.4+ ile aynı denetimler mi? (Öneri: evet; ayar ekranı ve
   sürükleme testleri ekran fare yöntemleriyle, EE'deki gibi.)
5. **ObjectShare:** v0.2.0'dan sonra ayrı iş olarak (önce EE v0.3.0) yapalım mı? (Öneri: evet, v0.2.0'dan sonra.)
6. **Binek senaryosu ve pencere odağı denetimi** (`lsappinfo`) yeni test olarak eklensin mi? (Öneri: evet, ikisi de.)
7. **Yayın:** tek `v0.2.0` release'i, 11 jar + `SHA256SUMS.txt` (EE gibi). (Öneri: evet; release yine onayla.)

### 11.12 Kararlar ve ek kurallar (2026-12-12, kullanıcı onayı)

Yedi soruda öneriler kabul:
1. 1.21.2–1.21.4 tek jar **denenir** (tutmazsa 11 jar).
2. Mod Menu jar'ları indirilir (yalnızca derleme ve test; jar'a girmez).
3. Mixin `@WrapOperation`, olmazsa yedek (`@Inject` + `@Invoker`). **Fabric Loader alt sınırları EE'nin sürüm
   gruplarındakiyle aynı kalır** (1.21.5 düğümü kendi Fabric API'sinin istediği 0.16.10).
4. 1.21–1.21.3'te de 1.21.4+ ile aynı denetimler.
5. ObjectShare v0.2.0'dan sonra ayrı iş.
6. Binek senaryosu ve pencere öne gelme denetimi eklenir.
7. Tek `v0.2.0` release'i (yine ayrıca onayla).

Ek kurallar:
- **Dal:** v0.2 çalışması `v0.2` dalında yapılır ve o dala push edilir. `main`'e birleştirme release onayıyla birlikte.
- **Test sıklığı:** geliştirirken yalnızca üzerinde çalışılan düğümün testleri çalıştırılır. `./test.sh tum-surumler`
  tam turu yalnızca sonda (gerekirse bir kez de ortada).
- **Elle kontrol listesi:** sonda `KONTROL-v0.2.md` (kısa): **1.21.1** (kullanıcının Modrinth'teki "Ekranda Envanter
  1.21 Test" profili; profile kullanıcı kendisi jar koyar, biz dokunmayız) ve **26.4** için ayrı bölümler.
- **Durma noktası:** 0. aşama + 26.4 bitince dur; 26.4 görüntüleri (hayatta kalma, 7 büyü, gizli büyü, birlikte,
  zırh+kalp) ve test sonuçları gösterilir. Onaydan sonra kalan düğümlere durmadan devam. Plan dışı durumlar
  (SDL pencere ayarı tutmazsa, ek mixin gerekirse) §11.13'e kısa not düşülür ve devam edilir; yalnızca geri dönülmez
  ya da kullanıcı kararı gerektiren durumda durulur.

### 11.13 İlerleme ve plan dışı notlar

**0. aşama ✅ (2026-12-12):** 11 düğüm, `stonecutter.properties.toml` (düğüm başına Mod Menu, `test.max_*`,
`test.ee_title`), `-max` düğümü (Mod Menu sürümü `-Pekranda.maxModMenu` ile), mixin şablonu (liste 1.21.6+'da boş),
`test.sh` (ortak `oyun_testi`, `gametest-max <düğüm> [birlikte|modmenu]`, her düğümde birlikte, `tum-surumler`,
pencere odağı izleyicisi), CLAUDE.md. Etkin Stonecutter sürümü hep 26.2 kalır; diğer düğümler Stonecutter'ın
ürettiği kaynaklardan derlenir (koşullu kod 26.2 biçiminde yazılır).
- Mod Menu (Modrinth'te sürüm başına en yeni kararlı): 11.0.5, 12.0.1, 13.0.4, 14.0.2, 15.0.2, 16.0.1, 17.0.1, 18.0.2,
  20.0.5, 21.0.3. **Plan dışı:** 26.4 için kararlı Mod Menu yok, yalnızca derleme/test için `22.0.0-rc.1`.
- Odak izleyicisi: ön plandaki uygulamanın süreci komut satırında `-Dfabric.client.gametest` taşıyorsa kaydedilir.
- Ortak test değişiklikleri (bütün düğümler): `gametest/compat/TestCompat` (eşya tanımları, sayaç alanı, bildirim/
  sohbet, pencere ipuçları), `FakePanels` (sahte panel → en az bir büyü, 17), binek canı (09), büyüsüz eşyada mod
  açık/kapalı adın çevresi piksel piksel aynı (05b), saklanan büyüleri gizli kitap / başka parçası gizli kitap (05c),
  kancanın gerçekten çizdiği denetimi. **h senaryosu eklenmedi:** birlikte testindeki g (panel adın hizasında →
  1 büyü + "+K daha") aynı kuralı zaten denetliyor.

**26.4 ✅ (2026-12-12):**
- Kod: `HudElement` sarmalayıcısı `update(delta)`'yı vanilyaya iletir, çizim `extractRenderState(g)`; tuş okuma
  26.3+ `InputConstants.isKeyDown(tuş)`, Cmd = `KEY_LGUI/RGUI` (önceden `KEY_LSUPER/RSUPER`).
- Vanilya karşılaştırması (bytecode, 26.2 ↔ 26.4): kalp/zırh/kabarcık/yiyecek/binek canı, ad çizimi ve sayaç kuralı
  aynı (26.4'te yalnızca can yanıp sönme hesabı `update`'e taşınmış; konumu etkilemiyor). Anlatıcı kısayolu ve
  F3 işleyişi aynı yapıda. → `core/` değişmedi.
- Pencere odağı (SDL): `SDL_HINT_MAC_BACKGROUND_APP=1` + `SDL_HINT_WINDOW_ACTIVATE_WHEN_SHOWN=0` ön başlatmada
  **tuttu**; GLFW sınıf yolunda yok, GLFW çağrıları `TestCompat` içinde yalnızca < 26.3.
- Sonuç: `check` 73 JUnit ✔; `gametest` ✔ (sayaç 331 tik 0 fark, 21 görüntü); `gametest-birlikte` ✔
  (EE `0.2.0+mc26.4`, a–g + bozuk okuyucu); `gametest-modmenu` ✔; pencere hiçbirinde öne gelmedi.
- Not (v0.1'den beri, plan dışı, karar kullanıcıda): liste yukarı uzadığı için eylem çubuğu yazısıyla (ör. "İnmek
  için Sol Shift…", h−68) çakışabilir. Vanilya adı tek satırken çakışmaz. Testte yazının geçmesi bekleniyor.
- **Kullanıcı kararı (26.4 onayıyla, 2026-12-12): eylem çubuğu yazısı engeldir.** Görünürken liste onun üstüne
  kalkar, "en az 1 büyü" geçerli, yazı kaybolunca yerine döner; bütün sürümlerde. `core/ActionBar` (vanilya yeri
  1.21 → 26.4 aynı: h−68, yazı −4, arka plan 2 px; engel durum çubukları gibi ekranın altına kadar), `ActionBarTest`
  (6 JUnit), oyun testi 18 (ata binince çıkan yazı + 7 büyülü kılıç; yazı kaybolunca 09'da normal yer).
  Okuma: salt okunur `compat/mixin/OverlayMessageAccessor` (alanlar özel; 1.21.x'te adlar karartılmış, Fabric'te
  olay yok) → **plan dışı:** artık her sürümde bir mixin var (yalnızca okuma; CLAUDE.md kural 9 güncellendi).
- Not: Mod Menu yüklü testte Mod Menu'nün kendi güncelleme denetimi Modrinth'e istek atıyor (yalnızca
  `gametest-modmenu`; kişisel bilgi yok).

**26.3 ✅ (2026-12-12):** kod değişikliği gerekmedi (26.4 için yazılan ≥26.3 SDL dalları yetti).
- Vanilya karşılaştırması (26.2 ↔ 26.3): durum çubukları, ad, eylem çubuğu ve sayaç aynı; farklar yalnızca ad
  (`com.mojang.renderpearl` çizim hattı paketi, `Player.invulnerableTime` → `damageCooldownTime`).
- Sonuç: `check` 79 JUnit ✔; `gametest` ✔ (sayaç 331/0, 22 görüntü, 18 eylem çubuğu dahil); `gametest-birlikte` ✔
  (EE `0.2.0+mc26.3`); `gametest-modmenu` ✔ (21.0.3); pencere hiçbirinde öne gelmedi.

**26.1 ✅ (2026-12-12):** kod değişikliği gerekmedi (`Gui`/`Hud` ve `setScreen` dalları 0. aşamada yazılmıştı).
- Vanilya karşılaştırması (26.2 `Hud` ↔ 26.1 `Gui`): durum çubukları, ad, eylem çubuğu, sayaç aynı (yalnızca
  bağlamsal çubuk sınıf adları farklı).
- Sonuç: `check` ✔; `gametest` ✔ (sayaç 331/0, 22 görüntü); `gametest-birlikte` ✔ (EE `0.2.0+mc26.1.2`);
  `gametest-modmenu` ✔ (18.0.2); pencere öne gelmedi.
- Ön inceleme (1.21–1.21.11, bytecode): durum çubukları, binek canı, ad ve sayaç kuralı 26.x ile aynı (1.21–1.21.1'de
  kabarcıklar `renderPlayerHealth` içinde ama yeri ve görünme koşulu aynı). **Plan dışı küçük fark:** ≤1.21.5'te
  eylem çubuğu yazısı alfa > 8 iken çizilir (sonrasında alfa > 0); engel süre > 0 iken sayıldığı için liste yazının
  son ~1 karesinde (göz fark etmez) hâlâ yukarıdadır. Ayrı dal açılmadı.
- 26.1 `gametest-max` (26.1.2) ✔ ve `max+birlikte` ✔ (yukarıdaki turda unutulmuştu, 1.21.11 ile birlikte çalıştırıldı).

**1.21.11 ✅ (2026-12-12):** ilk karartılmış sürüm (Mojang adları Loom ile).
- Kod (`compat/`, `fabric/`): `GuiCanvas` `drawString`/`drawStringWithBackdrop` (<26.1), pose dalı (<1.21.6);
  `McCompat.selectedItem` (<1.21.5 `getSelected`), anlatıcı değiştiricisi (<1.21.9 `Screen.hasControlDown`);
  `HudState` saldırı menzili yalnızca ≥1.21.11; `Enchantments` görünürlüğü (<1.21.5 `hide_tooltip` +
  `show_in_tooltip`, `withTooltip(true)` eşitliği); `HudElement.render` dalı (1.21.6–1.21.11);
  `compat/mixin/SelectedItemNameMixin` (<1.21.6, `@WrapOperation`, henüz denenmedi). `hud/EnchantmentHud` artık
  seçili eşyayı `McCompat`'tan alıyor (koşulsuz kalsın diye).
- Oyun testi: `TestCompat.resizeGui` (<26.1 `resizeDisplay`); Mod Menu oyun testi bağımlılığı 1.21.x'te
  `modGametestCompileOnly` (karartılmış jar Mojang adlarına çevrilir).
- Sonuç: `check` ✔; `gametest` ✔ (sayaç 331/0, 22 görüntü, 18 eylem çubuğu); `gametest-max` (1.21.11) ✔;
  `gametest-birlikte` ✔ (EE `0.2.0+mc1.21.11`); `max+birlikte` ✔; `gametest-modmenu` ✔ (17.0.1); pencere öne gelmedi.

**1.21.9 ✅ ve 1.21.6 ✅ (2026-12-12):** ana kodda ek değişiklik gerekmedi (1.21.11 aşamasındaki dallar yetti).
- Oyun testi: `TestCompat.KEY_CMD` (<1.21.9 `KEY_LWIN`), `cmdIsNarratorModifier` (<1.21.9 `Minecraft.ON_OSX`),
  `centerEntry` (tuş listesi satırı: ≥1.21.9 `getY`, 1.21.4+ `getRowTop`, öncesinde korumalı → yansıtma).
- Sonuç (ikisinde de): `check` ✔; `gametest` ✔ (sayaç 331/0, 22 görüntü); `gametest-max` ✔ (1.21.10 / 1.21.8);
  `gametest-birlikte` ✔ ve `max+birlikte` ✔ (EE `0.2.0+mc1.21.10` / `0.2.0+mc1.21.8`); `gametest-modmenu` ✔
  (16.0.1 / 15.0.2); pencere öne gelmedi.

**1.21.5 ✅ (2026-12-12):** ilk mixin sürümü. `compat/mixin/SelectedItemNameMixin` (`@WrapOperation`,
`Gui.renderHotbarAndDecorations` → `renderSelectedItemName`) ilk denemede tuttu, yedek `@Inject` gerekmedi; kanca
denetimi (01 sonrası 3 satır) ve vanilya piksel testi (05b) geçti. Jar'da refmap yok: Loom mixin hedeflerini
jar'ı dönüştürürken bytecode'a ara adlarla yazıyor (`method_55805`/`method_1749`, accessor `field_2018`/`field_2041`;
javap ile doğrulandı) → oyuncunun oyununda da geçerli.
- Sonuç: `check` ✔; `gametest` ✔ (sayaç 331/0, 22 görüntü); `gametest-max` (1.21.5) ✔; `gametest-birlikte` ✔ ve
  `max+birlikte` ✔ (EE `0.2.0+mc1.21.5`); `gametest-modmenu` ✔ (14.0.2); pencere öne gelmedi.

**1.21.4 ✅, 1.21.2 ✅, 1.21 ✅ (2026-12-12):**
- 1.21.4: ek kod gerekmedi. `check` ✔; `gametest` ✔ (331/0, 22 görüntü); `max` ✔; `birlikte` ✔ (EE `0.2.0+mc1.21.4-1.21.5`),
  `max+birlikte` ✔; `modmenu` ✔ (13.0.4); pencere öne gelmedi.
- **Eski sürüm oyun testi (1.21–1.21.3), plan dışı yöntem farkı:** EE testleri ayrı `Legacy*Test` sınıfları olarak
  yeniden yazmıştı. Burada **aynı test sınıfları** çalışıyor: Fabric oyun testi API'sinin kullandığımız kadarı aynı
  adlarla küçük bir uyum katmanında (`src/gametest/java/net/fabricmc/…/gametest/v1`, yalnızca test kaynağı) ve
  `gametest/legacy/LegacyHarness` + `LegacyTestRunner` (aynı `fabric-client-gametest` listesini `client` giriş
  noktasından oynatır). Yalnızca <1.21.4 düğümlerde derlenir (`build.gradle.kts` → `legacyGameTest`); hiçbiri mod
  jar'ına girmez. Sanal pencere (Fabric'teki gibi; retina'da da 1920×1080 görüntü), girdi oyunun kendi tuş/fare
  işleyicilerine, basılı tuş durumu ve kare sayımı için iki küçük test mixin'i (`gametest/mixin/Legacy*Mixin`).
  Fark: oyun serbest akar (Fabric tik tik kilitler); bekleme koşulları tik sonunda denetlenir (sayaç testi 331/0
  tuttu). Kısmi tik sabitlenemediği için 05b piksel karşılaştırmasında eski düzenekte kanal başına ≤2 oynama yok
  sayılır (`TestCompat.SCREENSHOT_NOISE`; 1.21.4+'ta 0 = tam eşitlik). 1.21'de dünya çiziminde ±1 oynama görüldü.
- Oyun testi uyumluluğu: 1.21 bildirimleri `getToasts()`.
- 1.21.2: `check` ✔; `gametest` ✔ (331/0, 22 görüntü); `max` (1.21.3) ✔; `birlikte` ✔ ve `max+birlikte` ✔
  (EE `0.2.0+mc1.21.2-1.21.3`); `modmenu` ✔ (12.0.1); pencere öne gelmedi.
- 1.21: `check` ✔; `gametest` ✔ (331/0, 22 görüntü; satır içi kabarcık kuralı 08'de doğru); `max` (1.21.1) ✔;
  `birlikte` ✔ ve `max+birlikte` ✔ (EE `0.2.0+mc1.21-1.21.1`); `modmenu` ✔ (11.0.5); pencere öne gelmedi.

**1.21.2–1.21.4 tek jar ✅ (soru 1, 2026-12-12):** 1.21.2 ve 1.21.4 düğümlerinin jar'larındaki bütün sınıflar
bayt bayt aynı (yalnızca `fabric.mod.json` aralığı ve MANIFEST farklı); 1.21.2 düğümünün jar'ı 1.21.4'te
`gametest-max` ✔ ve `max+birlikte` ✔ (EE `0.2.0+mc1.21.4-1.21.5`). → 1.21.4 düğümü kaldırıldı, **10 düğüm / 10 jar**
(`+mc1.21.2-1.21.4`). Loader alt sınırı 0.16.8 (EE'nin 1.21.2–1.21.3 grubu; 1.21.4'te oyuncunun Fabric API'si zaten
0.16.9 ister). `-max` testi için toml'a `test.max_ee_title` / `test.max_modmenu` eklendi (grup EE'nin iki grubuna
yayıldığı için). 1.21.4 kodu (`>=1.21.4` dalları) yerinde: `-max` düğümü 1.21.4 olarak derlenir.

**Tam tur ✅ (2026-12-12):** `./test.sh tum-surumler` çıkış 0. 10 düğümün hepsinde `check`, `gametest`, `birlikte`,
`modmenu` ✔; birden çok sürümü kapsayan 7 düğümde `max` ve `max+birlikte` ✔. Sayaç her düğümde 331 tik / 0 fark;
pencere hiçbir testte öne gelmedi; `[eylem-çubuğu]` denetimi (18) her düğümde aynı yerleşim. `./build.sh all` → 10
jar + `SHA256SUMS.txt` (`dist/`, git dışı). Jar'larda test sınıfı yok; `SelectedItemNameMixin` yalnızca 1.21–1.21.5
jar'larında. Sırada: KONTROL-v0.2.md elle denetimi, onaydan sonra `main`'e birleştirme ve v0.2.0 release.

**v0.2.0 yayımlandı ✅ (2026-12-12):** kullanıcı 1.21.1 ve 26.2'de gerçek oyunda denedi, onayladı. `v0.2` dalı
`main`'e hızlı ileri sarmayla birleştirildi (force push yok), dal yerelde ve uzakta silindi. Jar'lar `main`'den
yeniden üretildi; özetler birleştirmeden öncekilerle aynı (derleme tekrarlanabilir). Etiket `v0.2.0`, GitHub release:
10 jar + `SHA256SUMS.txt`, Türkçe not (sürüm tablosu) + İngilizce özet + Claude Code notu. Oturumsuz geri indirilen
10 jar `shasum -a 256 -c` ile doğrulandı (10/10 OK); README (TR+EN) bağlantıları oturumsuz 16/16 → 200.
**Sıradaki:** ObjectShare (§11.6), ayrı iş; önce Ekranda Envanter v0.3.0, onayla.
