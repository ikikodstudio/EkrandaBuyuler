# CLAUDE.md — Ekranda Büyüler

İstemci tarafı Fabric HUD modu: elde tutulan eşyanın adının altında büyülerini gösterir. Ayrıntılı plan, tasarım ve
gerekçeler: **PLAN.md**. Önce onu oku. Yapı örneği: kullanıcının kendi projesi Ekranda Envanter (`../EkrandaEnvanter`);
yapısı, betikleri ve kodu kopyalanabilir.

## Kimlik (değişmez)
- Ad: Ekranda Büyüler · Mod kimliği: `ekrandabuyuler` · Paket: `com.ikikodstudio.ekrandabuyuler`
- Depo: `ikikodstudio/EkrandaBuyuler` · Lisans: MIT
- **Depo herkese açık (2026-12-12'den beri); açık depo kuralları geçerli:** her commit ve push hemen herkese görünür,
  geri alınamaz sayılır. Kişisel bilgi, mutlak yol, token/anahtar, başka modun dosyası (`yan-modlar/`) ya da oyun
  dokusu asla commit'e girmez (kural 3 ve 8; `./test.sh` denetler). Geçmiş yeniden yazılmaz (force push yok).
  Release, etiket ve jar paylaşımı yine onayla.
- v0.2.0 yayımlandı (2026-12-12), `v0.2` dalı birleştirilip silindi. Yeni büyük iş (ör. ObjectShare) kendi dalında
  yapılır; `main`'e birleştirme release onayıyla birlikte.
- Kullanıcıyla Türkçe konuş. **Raporlar (ara rapor, iş sonu raporu, tablolar dahil) her zaman Türkçe yazılır.**

## Kesin kurallar
1. **Gerçek Minecraft klasörüne (`~/Library/Application Support/minecraft`), dünyalarına ve Modrinth profillerine
   ASLA dokunma.** Oradan okuma, oraya yazma, jar kopyalama, oraya işaret eden yol/ayar ekleme yok. Testler yalnızca
   projenin geliştirme istemcisinde (`run/`) ve oyun testinin geçici klasöründe yapılır.
2. **sudo kullanma**, yönetici şifresi isteyen hiçbir şey yapma. Java 25: `~/Library/Java/JavaVirtualMachines/jdk-25.0.5.1+2`.
3. **Temiz oda:** Held Item Info yalnızca fikir. Kaynak kodunu, dokularını, adını, metinlerini, renklerini, simgesini
   açma/inceleme/kopyalama/taklit etme. Depoya oyun dokusu ya da başka moddan varlık koyma.
   Kullanıcı izniyle (2026-12-12) tek istisna: Held Item Info ve Inventory HUD+'ın 26.2 jar'ları yalnızca **görsel
   karşılaştırma** için git'e girmeyen `yan-modlar/referans/` klasöründen oyun testinde çalıştırılır
   (`./test.sh gametest-referans`). Kaynak kodlarına bakılmaz; jar'larından yalnızca mod kimliği okunur.
4. **Oyuncuya görünen her metin dil dosyasından** gelir (`assets/ekrandabuyuler/lang/tr_tr.json` birincil, `en_us.json`
   yedek; başka dil dosyası yok). `Component.translatable(...)` kullan; oyuncuya görünen `Component.literal("…")` yasak.
   Yeni anahtarı iki dosyaya birden ekle. Büyü adları oyunun kendi çevirisinden gelir.
5. Bitmiş jar `dist/` klasöründe kalır; mods klasörüne kullanıcı kendisi koyar.
6. **Commit:** bir adım bitip `./test.sh` geçince sormadan commit yapılabilir; mesajlar Türkçe.
   **Onay gerekenler:** release/etiket, jar paylaşımı, depo ayarı değişikliği (görünürlük, silme), yeni bağımlılık/indirme, Ekranda Envanter'de değişiklik, gerçek Minecraft klasörüne dokunan her şey.
7. Plan dışı büyük değişikliği ve yeni ayarı önce sor. Aşamalar PLAN.md §7'de.
8. **Depo dosyalarına mutlak yol ya da kişisel bilgi yazma** (kullanıcı klasörü yolu, kullanıcı adı, gerçek ad, e-posta,
   token/anahtar). Depo köküne göreli yol (`dist/…`, `../EkrandaEnvanter`) ya da `~/…` kullan. `./test.sh` denetler.
9. **Mixin en az:** eşya adı Fabric `HudElementRegistry.replaceElement` ile sarılır (1.21.6+) + kendi zamanlayıcımız.
   Her sürümde yalnızca salt okunur `compat/mixin/OverlayMessageAccessor` (eylem çubuğu yazısı engeli, kullanıcı
   kararı 2026-12-12). 1.21–1.21.5'te eşya adı HUD parçası Fabric'te olmadığı için ek tek küçük mixin
   (`@WrapOperation`). Liste: `build.gradle.kts` → `mixinClasses`. Başka mixin gerekirse yalnızca
   `compat/mixin/` içinde, küçük (tercihen salt okunur `@Accessor`) ve yanına neden yorumu.
10. Modrinth'e yüklenmiyor; dağıtım GitHub Releases. README'deki dürüst not kalır:
    "Claude Code yardımıyla yapıldı; fikir, tasarım ve testler bana ait."

## Çoklu sürüm (Stonecutter)
- Düğümler `<mc>-fabric`; v0.2'de 10 düğüm (1.21 → 26.4; 1.21.2–1.21.4 tek jar, PLAN.md §11.1). Sürüm bilgileri (Fabric API, loader alt
  sınırı, Mod Menu, en yüksek sürüm testi, Ekranda Envanter jar başlığı) tek dosyada: `stonecutter.properties.toml`.
  Fabric Loader alt sınırları Ekranda Envanter'in gruplarındakiyle aynı kalır.
- Kaynak kodda Mojang adları. Sürüm koşulları (`//? if >=…`) **yalnızca `compat/` ve `fabric/`** içinde;
  `core/`, `config/`, `hud/`, `input/`, `screen/` koşulsuz. Her koşullu bloğa kısa neden yorumu.
- Ham OpenGL yok (26.2+ Vulkan). Sabit GLFW tuş kodu yok; `InputConstants` kullan (26.3+ SDL).
- Yükleyiciye özel kod (Fabric API çağrıları, Mod Menu) yalnızca `fabric/` içinde.
- Aktif sürümü değiştirdiysen işi bitirince `vcsVersion`'a (`26.2-fabric`) dön.

## Komutlar
- `./build.sh` → `dist/ekrandabuyuler-<sürüm>+mc26.2.jar` + `SHA256SUMS.txt`
- `./test.sh` → dil anahtarı eşitliği + sabit metin + kişisel yol denetimi + JUnit (`core/`, `config/`) + derleme
- `./test.sh client` → geliştirme istemcisi (`run/`, `lang:tr_tr`)
- `./test.sh gametest` → otomatik test dünyası, büyülü kılıç/kitap, görüntüler `build/ekran-goruntuleri/`
  (ekran izni gerekmez). Görsel değişiklikten sonra çalıştır ve görüntülere bak.
- `./test.sh gametest-modmenu` → aynı oyun testleri Mod Menu yüklüyken (görüntüler `build/ekran-goruntuleri/<düğüm>-modmenu/`)
- Yeni oyun testi sınıfı → `build.gradle.kts` içindeki `processGametestResources` listesine de ekle.
- 1.21–1.21.3'te Fabric'in oyun testi API'si yok: aynı test sınıfları, API'nin kullandığımız kadarını aynı adlarla
  veren uyum katmanıyla (`src/gametest/java/net/fabricmc/…`, `gametest/legacy/`) çalışır; testte yeni bir API çağrısı
  kullanırsan oraya da ekle. Yalnızca <1.21.4 düğümlerde derlenir, jar'a girmez.
- `./test.sh gametest-birlikte [düğüm]` → Ekranda Envanter'in o sürüm jar'ı ile birlikte (git'e girmeyen `yan-modlar/`
  üzerinden; jar `EKRANDA_ENVANTER_JAR` ya da `${EKRANDA_ENVANTER_DIR:-../EkrandaEnvanter}/dist/` içindeki
  `+mc<test.ee_title>` jar'ı; görüntüler `build/ekran-goruntuleri/<düğüm>-birlikte/`)
- `./test.sh gametest-max <düğüm> [birlikte|modmenu]` → grubun dağıtılacak jar'ı grubun en yüksek sürümünde
- `./test.sh tum-surumler` → bütün düğümlerde bütün testler + özet (`build/tum-surumler/ozet.md`). **Yalnızca sonda**
  (gerekirse bir kez ortada); geliştirirken yalnızca üzerinde çalışılan düğümün testleri.
- Her oyun testinde `test.sh` ön plandaki uygulamayı `lsappinfo` ile izler; test penceresi öne gelirse bildirir.
- `./test.sh gametest-referans` → referans modlarla (yan-modlar/referans/) a–e senaryoları, bizim liste kapalı;
  karşılaştırma: `python3 -I scripts/karsilastir.py <referans klasörü> <birlikte klasörü> <çıktı.png> "<başlık>" "<başlık>"`
- Oyun testi penceresi öne gelip odak almaz (yalnızca testte: `gametest/WindowFocusSetup` ön başlatma +
  `gametest/mixin/WindowFocusMixin`; 26.3+ SDL'de karşılığı; jar'a girmez).
- **`runDirectory = run/` yalnızca `client` çalıştırma ayarına verilir** (oyun testi kendi klasörünü her seferinde siler).

## Araç sürümleri
Gradle 9.9.3 · Loom 1.19.7 · Stonecutter 0.10.1 + loom-back-compat 0.4.3 · Fabric Loader 0.20.1 ·
Fabric API ve Mod Menu düğüme göre (`stonecutter.properties.toml`) · Java 25 (26.x) / 21 (1.21.x, Gradle
`~/.gradle/jdks`) · Mod Menu yalnızca `modCompileOnly`, `suggests`

## Tasarım ilkeleri
- Sade: az ayar, iyi varsayılanlar. Vanilya davranışını bozma: mod kapalıyken ya da büyüsüz eşyada görüntü vanilyayla aynı.
- Liste vanilya adıyla aynı zamanlamayla görünür ve kaybolur (`core/HighlightTimer` vanilya kuralının aynası).
- Varsayılan tuş B (26.2'de boş; F3+B oyun tarafından ayrılıyor, Ctrl+B anlatıcı). Ekranda Envanter J ve K kullanıyor.
  Yeni varsayılan tuş seçmeden önce 26.2 oyun jar'ındaki `Options` ile kontrol et.
- `core/` saf Java'dır (Minecraft importu yok) ve JUnit ile test edilir. Hesaplama mantığını oraya koy.
- Kodda tanımlayıcılar İngilizce, yorumlar kısa ve Türkçe.
