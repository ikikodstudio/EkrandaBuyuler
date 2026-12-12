# Ekranda Büyüler

[English](README.en.md)

Minecraft Java Edition 26.2 için istemci tarafı bir Fabric modu. Elindeki eşyayı değiştirdiğinde oyun, kısayol
çubuğunun üstünde eşyanın adını kısa bir süre gösterir; bu mod o adın hemen altına eşyanın **büyülerini** listeler.
Liste adla birlikte çıkar ve adla birlikte solup kaybolur. Büyüsüz eşyada ya da mod kapalıyken ekran oyunun kendi
görüntüsüyle aynıdır.

![7 büyülü kılıç: lanet en üstte, sığmayanlar "+3 daha"](docs/ekran-goruntuleri/yedi-buyu.png)

## Neler gösterir

- Eşyanın büyüleri ve seviyeleri (ör. "Keskinlik IV"); büyülü kitapta kitabın içindeki büyüler.
- Büyü adları oyunun kendi çevirisinden gelir; oyun hangi dildeyse liste de o dilde.
- **Lanetler en üstte** ve kırmızı, **en yüksek seviyedeki büyüler** altın renginde, diğerleri açık gri.
  Tek seviyeli büyüler (ör. Onarım) sade renkte kalır.
- Satır sayısı sınırlıdır (varsayılan 5). Sığmayanlar son satırda "+K daha" olarak yazılır (bu satır da sayıya dahil).
  En az bir büyü her zaman görünür; yalnızca "+K daha"dan oluşan bir liste olmaz.
- Ekran küçükse liste nişangâhın altında durur; kalp, zırh ve nefes sıralarının üstüne biner gibi olursa onların
  üstüne kalkar. Canlıya bakarken çıkan büyük saldırı göstergesinin de altında kalır.
- Eşyanın ipucunda büyüler gizlenmişse (ör. haritalardaki ödül eşyaları) liste gösterilmez.

![Büyülü kitap](docs/ekran-goruntuleri/buyulu-kitap.png)

## Tuş

| Tuş | Ne yapar |
|---|---|
| **B** | Ayar ekranını aç |

Ctrl+B (macOS'ta Cmd+B) oyunun anlatıcı kısayolu olduğu için o tuşla ayar ekranı açılmaz.
Tuş oyunun **Seçenekler → Kontroller → Tuş Atamaları** menüsünde, "Ekranda Büyüler" başlığı altında değiştirilebilir.
[Mod Menu](https://modrinth.com/mod/modmenu) kuruluysa ayar ekranı Modlar listesinden de açılır (zorunlu değil).

## Ayarlar (B)

![Ayar ekranı](docs/ekran-goruntuleri/ayar-ekrani.png)

- Büyü listesi açık/kapalı
- En fazla satır (1–10; varsayılan 5)
- Üç renk: sade, en yüksek seviye, lanet. Her düğme 10 hazır renk arasında döner; sağdaki önizleme hemen değişir.
- Varsayılana dön

Ayarlar oyunun `config/ekrandabuyuler.json` dosyasına yazılır. Hazır renkler dışında bir renk istersen dosyada
`normalColor`, `maxLevelColor` ya da `curseColor` değerine `#RRGGBB` biçiminde yaz.

## Ekranda Envanter ile birlikte

[Ekranda Envanter](https://github.com/ikikodstudio/EkrandaEnvanter) ile birlikte kullanılabilir: liste, onun
panellerinde **gerçekten bir şey çizilen** yerlerin üstüne binmez. Envanter boşsa ya da panel kapalıysa (J) o alan
serbesttir; panel yerleşim düzenleyiciyle başka yere taşınmışsa liste yeni yerine göre davranır.

![Ekranda Envanter ile birlikte](docs/ekran-goruntuleri/ekranda-envanter-ile.png)

## İndirme

Dosya **[v0.1.0 sürümünün (GitHub Releases)](https://github.com/ikikodstudio/EkrandaBuyuler/releases/tag/v0.1.0)**
altında. Bu sürüm yalnızca Minecraft 26.2 içindir.

| Minecraft | Dosya | Fabric Loader (en az) |
|---|---|---|
| 26.2 | [`ekrandabuyuler-0.1.0+mc26.2.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.1.0/ekrandabuyuler-0.1.0+mc26.2.jar) | 0.18.4 |

**Fabric API** de gerekir (26.2 sürümü).

İndirdiğin dosyayı doğrulamak istersen release'teki `SHA256SUMS.txt` dosyasını aynı klasöre indir ve şunu çalıştır
(Windows'ta: `certutil -hashfile <dosya> SHA256` çıktısını dosyadaki satırla karşılaştır):

```sh
sha256sum -c --ignore-missing SHA256SUMS.txt
```

## Kurulum

**Fabric başlatıcısıyla (resmî Minecraft başlatıcısı):**
1. [Fabric Loader](https://fabricmc.net/use/installer/)'ı Minecraft 26.2 için kur.
2. [Fabric API](https://modrinth.com/mod/fabric-api)'nin 26.2 dosyasını `mods` klasörüne koy.
3. İndirdiğin `ekrandabuyuler-…jar` dosyasını `mods` klasörüne koy.
4. Oyunu Fabric profiliyle başlat.

**Modrinth App ile:**
1. Minecraft 26.2 ve Fabric yükleyicili bir profil (instance) oluştur ya da var olanı aç.
2. Fabric API'yi Modrinth App'in içerik aramasından bu profile ekle.
3. Profilin içerik (Content) bölümünde **Add content** düğmesinin yanındaki menüden **Add from file** (dosyadan ekle)
   seç ve indirdiğin jar'ı göster.
4. Profili başlat.

Mod yalnızca istemcide çalışır. Sunucuya kurulması gerekmez, çok oyunculu sunucularda da kullanılabilir;
sunucuya hiçbir şey göndermez.

## Geliştiriciler için

```sh
./build.sh                   # jar → dist/ (+ SHA256SUMS.txt)
./test.sh                    # dil dosyası ve kişisel yol denetimleri + birim testleri + derleme
./test.sh client             # geliştirme istemcisi (run/ klasörü)
./test.sh gametest           # otomatik istemci testi; ekran görüntüleri build/ekran-goruntuleri/
./test.sh gametest-modmenu   # aynı test, Mod Menu yüklüyken
./test.sh gametest-birlikte  # Ekranda Envanter ile birlikte (jar: ../EkrandaEnvanter/dist/ ya da EKRANDA_ENVANTER_JAR)
```

Java 25 gerekir. Çoklu sürüm altyapısı: [Stonecutter](https://stonecutter.kikugie.dev/).
Ayrıntılı plan: [PLAN.md](PLAN.md) · Değişiklikler: [CHANGELOG.md](CHANGELOG.md)

## Lisans

MIT, bkz. [LICENSE](LICENSE). Bu mod Mojang Studios ya da Microsoft ile bağlantılı değildir.

Fikir Held Item Info modundan esinlendi; onun kodu, metinleri, renkleri ya da görselleri kullanılmadı. Kod, yazılar,
renkler ve simge sıfırdan yazıldı/çizildi.

## Yapay zekâ notu

Bu mod Claude Code (yapay zekâ) yardımıyla yapıldı; fikir, tasarım ve testler bana ait.
Simge de Claude Code yardımıyla piksel piksel çizildi (`scripts/simge-ciz.py`).
