# Ekranda Büyüler 0.2.0: elle kontrol listesi

İki sürümde kısa deneme: **1.21.1** (en eski grup, mixin'li ve karartılmış sürüm) ve **26.4** (en yeni). Bir maddede
sorun görürsen yanına not düş (ne yaptın, ne bekledin, ne oldu); mümkünse ekran görüntüsü al.
Tam liste (her madde ayrıntılı): [KONTROL.md](KONTROL.md) (0.1.0, 26.2).

Jar'ları profile sen eklersin; geliştirme tarafı profillere dokunmaz.

---

## A. Minecraft 1.21.1 · Modrinth "Ekranda Envanter 1.21 Test" profili

Jar: `dist/ekrandabuyuler-0.2.0+mc1.21-1.21.1.jar` (bu dosya 1.21 ve 1.21.1 içindir)

### A0. Hazırlık
- [ ] Profilde Fabric Loader 0.15.11+ ve Fabric API'nin 1.21.1 sürümü var
- [ ] Jar'ı profile ekledin (Content → Add content yanındaki menü → Add from file)
- [ ] Profilde eski bir `ekrandabuyuler-…` jar'ı varsa kaldırdın (iki sürüm birlikte olmasın)
- [ ] Oyun açıldı; ana menüde hata ya da çökme yok

### A1. Liste
- [ ] Büyülü kılıca geçince adın altında büyüler çıkıyor; ad ve liste birlikte solup kayboluyor
- [ ] 7 büyülü eşyada lanet en üstte ve kırmızı, en yüksek seviye altın, son satır "+K daha"
- [ ] Büyülü kitapta kitabın içindeki büyüler listeleniyor
- [ ] Büyüsüz eşyada yalnızca oyunun kendi adı var (mod yokmuş gibi)
- [ ] Yaratıcı kipte ad ve liste biraz daha aşağıda, çakışma yok

### A2. Engeller
- [ ] Zırh + emilim (altın elma) ve su altındayken liste kalplerin, zırh sırasının ve kabarcıkların üstünde
      (1.21.1'de kabarcıklar kalp çiziminin içinde; konumları yine aynı olmalı)
- [ ] **Eylem çubuğu (yeni):** bir ata (eyerli) binince alttaki "İnmek için Sol Shift tuşuna basın" yazısı çıkıyor;
      7 büyülü kılıca geç: liste yazının **üstünde**, yazıyla üst üste binmiyor
- [ ] Yazı kaybolunca (birkaç saniye) liste normal yerine iniyor; atın kalp sıraları varsa onların üstünde kalıyor
- [ ] Bir canlıya bakarken çıkan büyük saldırı göstergesi listeyle çakışmıyor

### A3. Ayar ekranı ve tuş
- [ ] **B** ayar ekranını açıyor; değişiklikler önizlemede ve oyunda hemen görünüyor
- [ ] Ctrl+B (macOS'ta Cmd+B) ayar ekranını açmıyor (anlatıcı açılıp kapanıyor; yeniden kapat)
- [ ] Seçenekler → Kontroller → Tuş Atamaları'nda "Ekranda Büyüler" başlığı altında "Ayar ekranını aç: B" var
- [ ] Mod Menu kuruluysa Modlar listesinden de ayar ekranı açılıyor (zorunlu değil)

### A4. Ekranda Envanter ile birlikte (profilde zaten var)
- [ ] İkisi birlikte açılıyor
- [ ] Ana envanter doluyken liste panelin altında kalıyor, üst üste binmiyor; yer yoksa 1 büyü + "+K daha"
- [ ] J ile envanter panelini kapatınca liste yine tam boyda
- [ ] Ekranda Envanter'in K tuşu ve bizim B tuşu birbirini etkilemiyor

### A5. Dil
- [ ] English: büyü adları İngilizce, "+K more", ayar ekranı İngilizce; geri Türkçe'ye dönünce hata yok

---

## B. Minecraft 26.4

Jar: `dist/ekrandabuyuler-0.2.0+mc26.4.jar`

### B0. Hazırlık
- [ ] Profilde Fabric Loader 0.20.0+ ve Fabric API'nin 26.4 sürümü var
- [ ] Jar'ı profile ekledin; eski `ekrandabuyuler-…` jar'ı yok
- [ ] Oyun açıldı; ana menüde hata ya da çökme yok

### B1. Liste
- [ ] Büyülü kılıca geçince adın altında büyüler çıkıyor; ad ve liste birlikte solup kayboluyor
- [ ] 7 büyülü eşyada lanet en üstte, "+K daha" son satırda
- [ ] Büyülü kitapta kitabın içindeki büyüler; büyüsüz eşyada yalnızca oyunun adı

### B2. Engeller
- [ ] Zırh + emilim ve su altında liste durum çubuklarının üstünde
- [ ] **Eylem çubuğu (yeni):** ata binince "İnmek için Sol Shift tuşuna basın" yazısı varken liste yazının üstünde;
      yazı kaybolunca liste yerine dönüyor
- [ ] Atın kalp sıraları (binek canı) varken liste onların üstünde

### B3. Ayar ekranı ve tuş
- [ ] **B** ayar ekranını açıyor; Ctrl+B (macOS'ta Cmd+B) açmıyor
- [ ] Tuş Atamaları'nda "Ekranda Büyüler" başlığı ve "Ayar ekranını aç: B" var

### B4. Ekranda Envanter ile birlikte (26.4 dosyasıyla)
- [ ] İkisi birlikte açılıyor; dolu envanterde liste panelin altında, yer yoksa 1 büyü + "+K daha"
- [ ] Panel yerleşim düzenleyiciyle taşınınca liste yeni yerine göre davranıyor
