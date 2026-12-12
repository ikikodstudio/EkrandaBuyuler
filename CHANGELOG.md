# Değişiklikler / Changelog

## 0.2.0 (yayımlandı / released: 2026-12-12) · Minecraft 1.21 – 26.4 · Fabric

**Türkçe**
- Desteklenen sürümler: Minecraft 1.21'den 26.4'e kadar hepsi, 10 dosya. 1.21 – 1.21.1, **1.21.2 – 1.21.4 (tek
  dosya)**, 1.21.5, 1.21.6 – 1.21.8, 1.21.9 – 1.21.10, 1.21.11, 26.1 – 26.1.2, 26.2, 26.3, 26.4. Hangi sürüme hangi
  dosya: README.
- Eylem çubuğunda bir yazı varken (ör. ata binince çıkan "İnmek için Sol Shift tuşuna basın") liste yazının üstüne
  kalkar, yazı kaybolunca yerine döner. Yer olmasa da en az bir büyü görünür.
- Binek canı: ata binerken sağdaki binek canı sıraları da (30 kalpli atta 3 sıra) engel sayılır; liste üstlerine
  binmez.
- 1.21 – 1.21.4'te o sürümlerin ipucu gizleme bileşenlerine (`hide_tooltip`, büyülerde `show_in_tooltip`) uyulur.
- Ekranda Envanter ile birlikte bütün sürümlerde denendi (her sürümde onun o sürüme ait dosyasıyla).

**English**
- Supported versions: every Minecraft version from 1.21 to 26.4, 10 files. 1.21 – 1.21.1, **1.21.2 – 1.21.4 (one
  file)**, 1.21.5, 1.21.6 – 1.21.8, 1.21.9 – 1.21.10, 1.21.11, 26.1 – 26.1.2, 26.2, 26.3, 26.4. Which file for which
  version: README.
- While the action bar shows a message (e.g. "Press Left Shift to Dismount" after mounting a horse), the list moves
  above it and goes back once the message is gone. At least one enchantment is still shown.
- Mount health: while riding, the mount's health rows on the right (3 rows for a 30-heart horse) are treated as an
  obstacle too; the list never overlaps them.
- On 1.21 – 1.21.4 the tooltip hiding components of those versions (`hide_tooltip`, `show_in_tooltip` on
  enchantments) are respected.
- Tested together with Ekranda Envanter on every version (with its file for that version).

## 0.1.0 (yayımlandı / released: 2026-12-12) · Minecraft 26.2 · Fabric

**Türkçe**
- İlk sürüm.
- Elindeki eşyanın büyüleri, kısayol çubuğunun üstünde eşyanın adının hemen altında listelenir; liste adla birlikte
  çıkar ve adla birlikte solar. Büyülü kitaplarda kitabın içindeki büyüler.
- Lanetler en üstte ve kırmızı, en yüksek seviyedeki büyüler altın, diğerleri açık gri.
- En fazla satır (varsayılan 5); sığmayanlar "+K daha". En az bir büyü her zaman görünür.
- Liste nişangâhın, büyük saldırı göstergesinin ve kalp/zırh/nefes sıralarının üstüne binmez.
- İpucunda gizlenen büyüler gösterilmez.
- Ayar ekranı (B; Ctrl/Cmd+B ile açılmaz): liste aç/kapat, en fazla satır, üç renk (10 hazır renk), canlı önizleme,
  varsayılana dön. Mod Menu kuruluysa oradan da açılır.
- Ekranda Envanter ile birlikte: liste yalnızca onun gerçekten çizdiği alanlardan kaçar (boş ya da kapalı panel serbest
  alan; taşınmış panel de doğru).
- Türkçe ve İngilizce.

**English**
- First release.
- The held item's enchantments are listed right under its name above the hotbar; the list appears and fades out with
  the name. For enchanted books, the enchantments stored in the book.
- Curses on top in red, maximum-level enchantments in gold, the rest in light gray.
- Maximum lines (default 5); the rest is shown as "+K more". At least one enchantment is always shown.
- The list never overlaps the crosshair, the large attack indicator or the heart/armor/air rows.
- Enchantments hidden in the tooltip are not shown.
- Settings screen (B; not opened by Ctrl/Cmd+B): list on/off, maximum lines, three colors (10 presets), live preview,
  reset to defaults. Also opens from Mod Menu if installed.
- Together with Ekranda Envanter: the list only avoids what that mod actually draws (an empty or hidden panel is free
  space; moved panels work too).
- Turkish and English.
