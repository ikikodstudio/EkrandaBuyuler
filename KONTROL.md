# Ekranda Büyüler 0.1.0: elle kontrol listesi

Gerçek oyunda (Minecraft 26.2, Fabric) deneyeceğin kısa liste. Bir maddede sorun görürsen yanına not düş
(ne yaptın, ne bekledin, ne oldu); mümkünse ekran görüntüsü al.

Jar: `dist/ekrandabuyuler-0.1.0+mc26.2.jar`

## 0. Hazırlık
- [ ] Profilde Fabric Loader (0.18.4+) ve Fabric API'nin 26.2 sürümü var
- [ ] Jar'ı profile ekledin (Modrinth App: Content → Add content yanındaki menü → Add from file)
- [ ] Oyun açıldı; ana menüde hata ya da çökme yok
- [ ] Mod Menu kuruluysa Modlar listesinde "Ekranda Büyüler" simgesiyle görünüyor (zorunlu değil)

## 1. Hayatta kalma
- [ ] Büyülü bir kılıca geçince adın altında büyüler çıkıyor; ad ve liste birlikte solup kayboluyor
- [ ] En yüksek seviyedeki büyü altın, diğerleri açık gri; tek seviyeli büyüde (Onarım) seviye yazmıyor
- [ ] Lanetli eşyada lanet en üstte ve kırmızı
- [ ] 5'ten fazla büyüde son satır "+K daha"
- [ ] Büyüsüz eşyada yalnızca oyunun kendi adı var (mod yokmuş gibi)
- [ ] Zırh giyip emilim (altın elma) ve su altındayken liste kalplerin, zırh sırasının ve kabarcıkların üstünde kalıyor
- [ ] Bir canlıya bakarken kılıç dolunca çıkan büyük saldırı göstergesi listeyle çakışmıyor

## 2. Yaratıcı
- [ ] Yaratıcı kipte ad ve liste biraz daha aşağıda (can çubuğu yok), çakışma yok
- [ ] Yaratıcı envanterden alınan büyülü eşyada da liste çıkıyor

## 3. Büyülü kitap
- [ ] Büyülü kitaba geçince kitabın içindeki büyüler listeleniyor

## 4. Ayar ekranı
- [ ] **B** ayar ekranını açıyor; arka plan bulanık ve koyu (oyunun kendi ekranları gibi)
- [ ] "Büyü listesi" kapalıyken liste çıkmıyor, açınca geri geliyor
- [ ] "En fazla satır" değişince önizleme ve oyundaki liste değişiyor
- [ ] Renk düğmeleri sıradaki renge geçiyor; önizleme hemen değişiyor
- [ ] "Varsayılana dön" her şeyi ilk hâline getiriyor
- [ ] Oyunu kapatıp açınca ayarlar korunuyor
- [ ] Mod Menu kuruluysa Modlar listesinden de ayar ekranı açılıyor

## 5. B tuşu ve değiştirme
- [ ] Seçenekler → Kontroller → Tuş Atamaları'nda "Ekranda Büyüler" başlığı altında "Ayar ekranını aç: B" var
- [ ] Tuşu başka bir harfe değiştirince yeni tuş ekranı açıyor, B artık açmıyor
- [ ] Sohbet yazarken B'ye basmak ekranı açmıyor
- [ ] Tuşu yeniden B yap

## 6. Ctrl+B
- [ ] Ctrl+B (macOS'ta Cmd+B) ayar ekranını **açmıyor**; oyunun anlatıcısı açılıp kapanıyor
- [ ] Anlatıcıyı yeniden kapat

## 7. Ekranda Envanter ile birlikte
- [ ] Profile Ekranda Envanter'i de ekleyince ikisi birlikte açılıyor
- [ ] Envanterin yalnız kılıç varken (ana envanter boş) liste 5 satır; boş panel yüzünden kısalmıyor
- [ ] Ana envanter doluyken liste panelin altında kalıyor, üst üste binmiyor (küçük pencerede 3 satıra iner)
- [ ] Tam zırh + emilim (altın elma) ile liste zırh sırasının üstünde; en az bir büyü görünüyor, yalnızca "+K daha" asla
- [ ] J ile envanter panelini kapatınca liste yine tam boyda
- [ ] Ekranda Envanter'in yerleşim düzenleyicisiyle (K → Panelleri taşı…) envanter panelini başka yere taşıyınca liste
      yeni yerine göre davranıyor; panel adın hizasına taşınırsa liste panelin üstüne kalkıyor
- [ ] Ekranda Envanter'in K tuşu ve bizim B tuşu birbirini etkilemiyor

## 8. Dil değişimi: Türkçe → İngilizce → Almanca
- [ ] Türkçe: büyü adları ve "+K daha" Türkçe, ayar ekranı Türkçe
- [ ] English: büyü adları İngilizce, "+K more", ayar ekranı İngilizce
- [ ] Deutsch: büyü adları Almanca (oyunun çevirisi); modun kendi yazıları (ayar ekranı, "+K more") İngilizce
- [ ] Dil değiştirdikten sonra hata ya da çökme yok
