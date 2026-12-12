# Ekranda Büyüler

[English](README.en.md)

Minecraft Java Edition 1.21 – 26.4 için istemci tarafı bir Fabric modu. Elindeki eşyayı değiştirdiğinde oyun, kısayol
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
- Ekran küçükse liste nişangâhın altında durur; kalp, zırh ve nefes sıralarının (ata binerken binek canının da)
  üstüne biner gibi olursa onların üstüne kalkar. Canlıya bakarken çıkan büyük saldırı göstergesinin de altında kalır.
- Eylem çubuğunda bir yazı varken (ör. ata binince çıkan "İnmek için Sol Shift tuşuna basın") liste yazının üstüne
  kalkar; yazı kaybolunca yerine döner.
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

## İndirme: Hangi Minecraft sürümüne hangi dosya?

Bütün dosyalar **[v0.2.0 sürümünün (GitHub Releases)](https://github.com/ikikodstudio/EkrandaBuyuler/releases/tag/v0.2.0)** altında.
Oyununun sürümünü başlatıcıda görürsün; tablodan ona denk gelen dosyayı indir. Her dosya yalnızca kendi satırındaki
sürümlerde açılır (yanlış dosyayı koyarsan Fabric oyun açılırken bunu söyler).

| Minecraft | Dosya | Fabric Loader (en az) |
|---|---|---|
| 26.4 | [`ekrandabuyuler-0.2.0+mc26.4.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc26.4.jar) | 0.20.0 |
| 26.3 | [`ekrandabuyuler-0.2.0+mc26.3.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc26.3.jar) | 0.19.3 |
| 26.2 | [`ekrandabuyuler-0.2.0+mc26.2.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc26.2.jar) | 0.18.4 |
| 26.1 – 26.1.2 | [`ekrandabuyuler-0.2.0+mc26.1-26.1.2.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc26.1-26.1.2.jar) | 0.18.4 |
| 1.21.11 | [`ekrandabuyuler-0.2.0+mc1.21.11.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc1.21.11.jar) | 0.17.3 |
| 1.21.9 – 1.21.10 | [`ekrandabuyuler-0.2.0+mc1.21.9-1.21.10.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc1.21.9-1.21.10.jar) | 0.17.0 |
| 1.21.6 – 1.21.8 | [`ekrandabuyuler-0.2.0+mc1.21.6-1.21.8.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc1.21.6-1.21.8.jar) | 0.16.13 |
| 1.21.5 | [`ekrandabuyuler-0.2.0+mc1.21.5.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc1.21.5.jar) | 0.16.10 |
| 1.21.2 – 1.21.4 | [`ekrandabuyuler-0.2.0+mc1.21.2-1.21.4.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc1.21.2-1.21.4.jar) | 0.16.8 |
| 1.21 – 1.21.1 | [`ekrandabuyuler-0.2.0+mc1.21-1.21.1.jar`](https://github.com/ikikodstudio/EkrandaBuyuler/releases/download/v0.2.0/ekrandabuyuler-0.2.0+mc1.21-1.21.1.jar) | 0.15.11 |

Her sürümde **Fabric API** de gerekir (oyun sürümüne uygun olanı).

İndirdiğin dosyayı doğrulamak istersen release'teki `SHA256SUMS.txt` dosyasını aynı klasöre indir ve şunu çalıştır
(Windows'ta: `certutil -hashfile <dosya> SHA256` çıktısını dosyadaki satırla karşılaştır):

```sh
sha256sum -c --ignore-missing SHA256SUMS.txt
```

## Kurulum

**Fabric başlatıcısıyla (resmî Minecraft başlatıcısı):**
1. [Fabric Loader](https://fabricmc.net/use/installer/)'ı oyun sürümün için kur.
2. [Fabric API](https://modrinth.com/mod/fabric-api)'nin oyun sürümüne uygun dosyasını `mods` klasörüne koy.
3. Tablodan indirdiğin `ekrandabuyuler-…jar` dosyasını `mods` klasörüne koy.
4. Oyunu Fabric profiliyle başlat.

**Modrinth App ile:**
1. Oyun sürümün ve Fabric yükleyicili bir profil (instance) oluştur ya da var olanı aç.
2. Fabric API'yi Modrinth App'in içerik aramasından bu profile ekle.
3. Profilin içerik (Content) bölümünde **Add content** düğmesinin yanındaki menüden **Add from file** (dosyadan ekle)
   seç ve indirdiğin jar'ı göster.
4. Profili başlat.

Mod yalnızca istemcide çalışır. Sunucuya kurulması gerekmez, çok oyunculu sunucularda da kullanılabilir;
sunucuya hiçbir şey göndermez.

## Geliştiriciler için

```sh
./build.sh                   # 26.2 jar'ı → dist/ (+ SHA256SUMS.txt); ./build.sh all → bütün sürümler
./test.sh                    # dil dosyası ve kişisel yol denetimleri + birim testleri + derleme
./test.sh client             # geliştirme istemcisi (run/ klasörü)
./test.sh gametest           # otomatik istemci testi; ekran görüntüleri build/ekran-goruntuleri/
./test.sh gametest-modmenu   # aynı test, Mod Menu yüklüyken
./test.sh gametest-birlikte  # Ekranda Envanter ile birlikte (jar: ../EkrandaEnvanter/dist/ ya da EKRANDA_ENVANTER_JAR)
./test.sh gametest-max 1.21-fabric  # bir grubun jar'ı o grubun en yüksek sürümünde (ör. 1.21.1)
./test.sh tum-surumler       # bütün sürümlerde bütün testler + özet tablosu (uzun sürer)
```

Komutlara düğüm adı verilebilir (ör. `./test.sh gametest 1.21.5-fabric`); verilmezse 26.2. Java 25 (26.x) ve
Java 21 (1.21.x) gerekir. Çoklu sürüm altyapısı: [Stonecutter](https://stonecutter.kikugie.dev/).
Ayrıntılı plan: [PLAN.md](PLAN.md) · Değişiklikler: [CHANGELOG.md](CHANGELOG.md)

## Lisans

MIT, bkz. [LICENSE](LICENSE). Bu mod Mojang Studios ya da Microsoft ile bağlantılı değildir.

Fikir Held Item Info modundan esinlendi; onun kodu, metinleri, renkleri ya da görselleri kullanılmadı. Kod, yazılar,
renkler ve simge sıfırdan yazıldı/çizildi.

## Yapay zekâ notu

Bu mod Claude Code (yapay zekâ) yardımıyla yapıldı; fikir, tasarım ve testler bana ait.
Simge de Claude Code yardımıyla piksel piksel çizildi (`scripts/simge-ciz.py`).
