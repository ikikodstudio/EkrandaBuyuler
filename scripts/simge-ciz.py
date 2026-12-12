# Ekranda Büyüler simge seçenekleri: 32x32 özgün piksel çizim -> 128x128 PNG (en yakın komşu büyütme)
# ve üçünü yan yana gösteren karşılaştırma görüntüsü (oyun içi küçük boy önizlemeleriyle).
# 3b: kullanıcının seçtiği 3. seçenek, Ekranda Envanter simgesindeki manzara zemininde (aynı aile görünümü);
# Ekranda Envanter simgesiyle yan yana karşılaştırma da üretilir (EE simgesi yalnızca okunur).
# Ek kütüphane gerekmez (PNG saf Python ile okunur/yazılır).
# Kullanım: python3 -I scripts/simge-ciz.py [çıktı klasörü] [Ekranda Envanter icon.png]
import os, struct, sys, zlib

N = 32


def hexc(h, a=255):
    h = h.lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


T = (0, 0, 0, 0)


class Img:
    def __init__(self, w, h, fill=T):
        self.w, self.h = w, h
        self.p = [[fill] * w for _ in range(h)]

    def px(self, x, y, col):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.p[y][x] = over(col, self.p[y][x])

    def rect(self, x0, y0, x1, y1, col):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.px(x, y, col)

    def blit(self, src, x0, y0, scale=1):
        for y in range(src.h * scale):
            for x in range(src.w * scale):
                self.px(x0 + x, y0 + y, src.p[y // scale][x // scale])

    def scaled(self, scale):
        out = Img(self.w * scale, self.h * scale)
        out.blit(self, 0, 0, scale)
        return out

    def save(self, path):
        raw = b''.join(b'\x00' + b''.join(bytes(c) for c in row) for row in self.p)

        def chunk(t, d):
            return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)

        png = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', self.w, self.h, 8, 6, 0, 0, 0))
        png += chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b'')
        with open(path, 'wb') as f:
            f.write(png)


def load_png(path):
    """8 bit RGBA/RGB, taramasız PNG okur (Ekranda Envanter simgesi için yeterli)."""
    data = open(path, 'rb').read()
    assert data[:8] == b'\x89PNG\r\n\x1a\n', path
    pos, idat, w = 8, b'', 0
    while pos < len(data):
        n = struct.unpack('>I', data[pos:pos + 4])[0]
        t, d = data[pos + 4:pos + 8], data[pos + 8:pos + 8 + n]
        if t == b'IHDR':
            w, h, depth, ctype, _, _, inter = struct.unpack('>IIBBBBB', d)
            assert depth == 8 and ctype in (2, 6) and inter == 0, 'desteklenmeyen PNG'
            bpp = 4 if ctype == 6 else 3
        elif t == b'IDAT':
            idat += d
        pos += 12 + n
    raw, stride = zlib.decompress(idat), w * bpp
    img, prev, i = Img(w, h), bytearray(stride), 0
    for y in range(h):
        f, line = raw[i], bytearray(raw[i + 1:i + 1 + stride])
        i += 1 + stride
        for x in range(stride):
            a = line[x - bpp] if x >= bpp else 0
            b = prev[x]
            c = prev[x - bpp] if x >= bpp else 0
            if f == 1: line[x] = (line[x] + a) & 255
            elif f == 2: line[x] = (line[x] + b) & 255
            elif f == 3: line[x] = (line[x] + (a + b) // 2) & 255
            elif f == 4:
                pa, pb, pc = abs(b - c), abs(a - c), abs(a + b - 2 * c)
                line[x] = (line[x] + (a if pa <= pb and pa <= pc else b if pb <= pc else c)) & 255
        img.p[y] = [tuple(line[x * bpp:x * bpp + 3]) + ((line[x * bpp + 3],) if bpp == 4 else (255,))
                    for x in range(w)]
        prev = line
    return img


def sample(img, size):
    """En yakın komşu küçültme (piksel çizimlerde ızgaraya tam oturur)."""
    out = Img(size, size)
    for y in range(size):
        for x in range(size):
            out.p[y][x] = img.p[y * img.h // size + img.h // size // 2][x * img.w // size + img.w // size // 2]
    return out


def over(src, dst):
    """Saydamlıklı üst üste bindirme (src, dst'nin üstüne)."""
    sa = src[3] / 255
    if sa >= 1 or dst[3] == 0:
        return src if sa > 0 else dst
    if sa == 0:
        return dst
    da = dst[3] / 255
    oa = sa + da * (1 - sa)
    rgb = tuple(round((src[i] * sa + dst[i] * da * (1 - sa)) / oa) for i in range(3))
    return rgb + (round(oa * 255),)


# --- Ortak parçalar --------------------------------------------------------------------------------------------

# Köşeleri yuvarlatılmış koyu mor zemin + çerçeve (bizim renkler)
BG, BG2 = hexc('#241B38'), hexc('#2B2143')
EDGE, EDGE_HI = hexc('#100A1C'), hexc('#4A3B72')


def panel_bg(c):
    c.rect(1, 1, 30, 30, BG)
    for y in range(17, 31, 2):
        c.rect(1, y, 30, y, BG2)  # alt yarıda hafif doku
    for i in range(2, 30):
        c.px(i, 0, EDGE); c.px(i, 31, EDGE); c.px(0, i, EDGE); c.px(31, i, EDGE)
        c.px(i, 1, EDGE_HI); c.px(1, i, EDGE_HI)
    for (x, y) in ((1, 1), (30, 1), (1, 30), (30, 30)):
        c.px(x, y, EDGE)


# Kılıç renkleri (kendi paletimiz: buz mavisi bıçak, mor kabza)
BLADE = (hexc('#E6FBFF'), hexc('#7FDBF2'), hexc('#2C86A8'))
GUARD = (hexc('#C9A6FF'), hexc('#7A52C7'))
HANDLE = hexc('#5A3A22')
POMMEL = hexc('#F2C14E')


def sword(c, hx, hy, blade, handle=2, guard=2, glow=None):
    """Sağ üste bakan çapraz kılıç; (hx, hy) kabzanın bıçağa değdiği yer."""
    light, mid, dark = BLADE
    for t in range(1, blade + 1):
        x, y = hx + t, hy - t
        if glow:
            c.px(x - 2, y, glow); c.px(x, y + 2, glow); c.px(x - 1, y - 1, glow); c.px(x + 1, y + 1, glow)
        c.px(x, y, mid if t < blade else light)
        if t < blade:
            c.px(x - 1, y, light)
            c.px(x, y + 1, dark)
    # Siper: bıçağa dik çizgi
    for k in range(-guard, guard + 1):
        c.px(hx + k, hy + k, GUARD[1])
        c.px(hx + k - 1, hy + k, GUARD[0] if k < guard else GUARD[1])
    # Sap ve topuz
    for t in range(1, handle + 1):
        c.px(hx - t, hy + t, HANDLE)
    c.px(hx - handle - 1, hy + handle + 1, POMMEL)
    c.px(hx - handle - 2, hy + handle + 1, POMMEL)
    c.px(hx - handle - 1, hy + handle + 2, POMMEL)


def sparkle(c, x, y, col, big=False):
    c.px(x, y, col)
    a = (col[0], col[1], col[2], 150)
    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        c.px(x + dx, y + dy, a)
    if big:
        for dx, dy in ((2, 0), (-2, 0), (0, 2), (0, -2)):
            c.px(x + dx, y + dy, (col[0], col[1], col[2], 80))


GOLD, GRAY, RED = hexc('#F2C14E'), hexc('#C9CCD6'), hexc('#FF5C5C')


# --- 1: Kısayol yuvası + liste --------------------------------------------------------------------------------

def option1():
    c = Img(N, N)
    panel_bg(c)
    # Üç satır: altın (en yüksek seviye), gri (sade), kırmızı (lanet); ortalı, kısalan
    for (y, x0, x1, col) in ((4, 6, 25, GOLD), (8, 8, 23, GRAY), (12, 10, 21, RED)):
        c.rect(x0, y, x1, y + 1, col)
        c.rect(x0 + 1, y + 2, x1 + 1, y + 2, (0, 0, 0, 110))  # gölge
    # Vurgulu kısayol yuvası (seçili yuva çerçevesi)
    c.rect(8, 15, 23, 30, hexc('#ECEAF4'))
    c.rect(9, 16, 22, 29, hexc('#8E89A6'))
    c.rect(10, 17, 21, 28, hexc('#3A3350'))
    c.rect(10, 17, 21, 17, hexc('#2A2440'))
    c.rect(10, 17, 10, 28, hexc('#2A2440'))
    sword(c, 14, 24, blade=6, handle=2, guard=2)
    return c


# --- 2: Açık büyü kitabı --------------------------------------------------------------------------------------

def option2():
    c = Img(N, N)
    panel_bg(c)
    cover, cover_d = hexc('#4B3A9E'), hexc('#2A1F66')
    page, page_d, page_dd = hexc('#F4ECD8'), hexc('#DCCFB0'), hexc('#B8A784')
    # Kapak (sayfaların altından ve yanlarından taşar)
    c.rect(3, 15, 28, 27, cover)
    c.rect(3, 27, 28, 27, cover_d)
    c.rect(15, 26, 16, 28, cover_d)
    # Sayfalar: dış kenarlar yüksek, ortada sırta doğru iner
    for x in range(4, 28):
        d = min(abs(x - 15), abs(x - 16))
        top = 14 if d >= 3 else 15 + (2 - d) // 1 - 1
        bottom = 25 if d >= 2 else 26
        c.rect(x, top, x, bottom, page)
        c.px(x, bottom, page_d)
    c.rect(15, 15, 15, 26, page_dd)
    c.rect(16, 15, 16, 26, page_d)
    # Sayfalarda renkli satırlar: solda altın/gri/kırmızı, sağda gri
    for (y, x0, x1, col) in ((17, 6, 13, GOLD), (19, 6, 12, GRAY), (21, 6, 11, RED), (23, 6, 12, GRAY)):
        c.rect(x0, y, x1, y, col)
    for (y, x0, x1) in ((17, 18, 25), (19, 18, 24), (21, 18, 25), (23, 18, 23)):
        c.rect(x0, y, x1, y, hexc('#9C93B5'))
    # Yükselen kıvılcımlar
    sparkle(c, 15, 10, hexc('#FFFFFF'), big=True)
    sparkle(c, 9, 7, hexc('#C9A6FF'))
    sparkle(c, 22, 6, hexc('#7FDBF2'))
    sparkle(c, 19, 11, hexc('#C9A6FF'))
    sparkle(c, 11, 3, hexc('#F2C14E'))
    c.px(25, 10, hexc('#7FDBF2', 200))
    c.px(6, 11, hexc('#F2C14E', 200))
    return c


# --- 3: Parlayan kılıç + seviye rozeti ------------------------------------------------------------------------

def option3():
    c = Img(N, N)
    panel_bg(c)
    sword(c, 9, 22, blade=17, handle=3, guard=3, glow=hexc('#7FDBF2', 60))
    sparkle(c, 25, 4, hexc('#FFFFFF'), big=True)
    sparkle(c, 7, 9, hexc('#C9A6FF'))
    sparkle(c, 15, 4, hexc('#7FDBF2'))
    # Rozet: altın zemin, koyu "V"
    gold, gold_l, gold_d, ink = hexc('#F2C14E'), hexc('#FFE08A'), hexc('#A8761C'), hexc('#4A2A08')
    c.rect(19, 19, 29, 29, gold)
    c.rect(20, 18, 28, 18, gold); c.rect(20, 30, 28, 30, gold_d)
    c.rect(18, 20, 18, 28, gold); c.rect(30, 20, 30, 28, gold_d)
    c.rect(20, 19, 28, 19, gold_l); c.rect(19, 20, 19, 27, gold_l)
    c.rect(29, 21, 29, 29, gold_d); c.rect(20, 29, 28, 29, gold_d)
    for (x, y) in ((21, 21), (21, 22), (22, 23), (22, 24), (23, 25), (23, 26), (24, 27),
                   (27, 21), (27, 22), (26, 23), (26, 24), (25, 25), (25, 26)):
        c.px(x, y, ink)
    return c


# --- 3b: seçilen 3. seçenek, Ekranda Envanter'in manzara zemininde -------------------------------------------

# Ekranda Envanter simgesindeki zemin (aynı ailenin iki modu): gökyüzü, çimen, toprak, koyu çerçeve
SKY = [hexc('#6FA4FF'), hexc('#7DAEFF'), hexc('#8CB8FF'), hexc('#9BC2FF')]
GRASS, GRASS_D, DIRT = hexc('#5DA03A'), hexc('#4E8A2F'), hexc('#7A5534')
FRAME = hexc('#0E1118')
OUTLINE = hexc('#16122A')


def landscape_bg(c):
    for y in range(1, 20):
        c.rect(1, y, 30, y, SKY[min(3, (y - 1) // 5)])
    c.rect(1, 20, 30, 21, GRASS)
    for y in range(22, 31):
        c.rect(1, y, 30, y, GRASS_D if y < 24 else DIRT)
    for (x, y) in ((3, 22), (9, 23), (16, 22), (22, 23), (27, 22), (5, 26), (12, 28), (19, 27), (25, 29),
                   (8, 30), (28, 26)):
        c.px(x, y, hexc('#3E6E25') if y < 24 else hexc('#5E3F25'))
    for i in range(2, 30):
        c.px(i, 0, FRAME); c.px(i, 31, FRAME); c.px(0, i, FRAME); c.px(31, i, FRAME)
    for (x, y) in ((1, 1), (30, 1), (1, 30), (30, 30)):
        c.px(x, y, FRAME)


def outlined(layer):
    """Katmandaki şeklin çevresine 1 px koyu çizgi (açık zeminde küçük boyda da seçilsin)."""
    out = Img(N, N)
    for y in range(N):
        for x in range(N):
            if layer.p[y][x][3] < 200 and any(
                    0 <= x + dx < N and 0 <= y + dy < N and layer.p[y + dy][x + dx][3] >= 200
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                out.p[y][x] = OUTLINE
    out.blit(layer, 0, 0)
    return out


def badge(c):
    gold, gold_l, gold_d, ink = hexc('#F2C14E'), hexc('#FFE08A'), hexc('#A8761C'), hexc('#4A2A08')
    c.rect(19, 19, 29, 29, gold)
    c.rect(20, 18, 28, 18, gold); c.rect(20, 30, 28, 30, gold_d)
    c.rect(18, 20, 18, 28, gold); c.rect(30, 20, 30, 28, gold_d)
    c.rect(20, 19, 28, 19, gold_l); c.rect(19, 20, 19, 27, gold_l)
    c.rect(29, 21, 29, 29, gold_d); c.rect(20, 29, 28, 29, gold_d)
    for (x, y) in ((21, 21), (21, 22), (22, 23), (22, 24), (23, 25), (23, 26), (24, 27),
                   (27, 21), (27, 22), (26, 23), (26, 24), (25, 25), (25, 26)):
        c.px(x, y, ink)


def option3_landscape():
    c = Img(N, N)
    landscape_bg(c)
    blade = Img(N, N)
    sword(blade, 9, 22, blade=17, handle=3, guard=3)
    c.blit(outlined(blade), 0, 0)
    sparkle(c, 25, 4, hexc('#FFFFFF'), big=True)
    sparkle(c, 7, 9, hexc('#FFFFFF'))
    sparkle(c, 15, 4, hexc('#FFFFFF'))
    b = Img(N, N)
    badge(b)
    # Rozet sağ alt köşeye dayanır; çerçeveyle birleşmesin diye dış çizgisi yalnızca iç tarafta kalır
    c.blit(outlined(b), 0, 0)
    landscape_frame_only(c)
    return c


def landscape_frame_only(c):
    for i in range(2, 30):
        c.px(i, 31, FRAME); c.px(31, i, FRAME)
    c.px(30, 30, FRAME)


def family(ee, eb):
    """Ekranda Envanter (solda) ve Ekranda Büyüler (sağda): 128 px ve 32 px; altta Mod Menu listesi taklidi
    (iki mod alt alta) GUI ölçeği 1 (32 px simge) ve 2 (64 px simge)."""
    img = Img(400, 450)
    for y in range(img.h):
        t = y / img.h
        sky, grass = (120, 150, 190), (70, 95, 60)
        col = tuple(round(sky[i] * (1 - t) + grass[i] * t) for i in range(3)) + (255,)
        img.p[y] = [col] * img.w
    for i, icon in enumerate((ee, eb)):
        x0 = 50 + i * 172
        img.blit(icon, x0, 20, 4)              # 128 px
        img.blit(icon, x0 + 48, 160, 1)        # 32 px (oyundaki gerçek boy)
    mod_row(img, ee, 50, 210, 1)
    mod_row(img, eb, 50, 246, 1)
    mod_row(img, ee, 50, 300, 2)
    mod_row(img, eb, 50, 372, 2)
    return img


# --- Karşılaştırma görüntüsü ----------------------------------------------------------------------------------

DIGITS = {
    '1': [".X.", "XX.", ".X.", ".X.", "XXX"],
    '2': ["XX.", "..X", ".X.", "X..", "XXX"],
    '3': ["XX.", "..X", ".X.", "..X", "XX."],
}


def digit(img, ch, x0, y0, scale, col):
    for y, row in enumerate(DIGITS[ch]):
        for x, v in enumerate(row):
            if v == 'X':
                img.rect(x0 + x * scale, y0 + y * scale, x0 + (x + 1) * scale - 1, y0 + (y + 1) * scale - 1, col)


def mod_row(img, icon, x0, y0, scale):
    """Mod Menu listesindeki bir satırın taklidi: koyu şerit, 32x32 simge, yanında yazı yerine çubuklar."""
    s = scale
    img.rect(x0, y0, x0 + 150 * s - 1, y0 + 36 * s - 1, hexc('#000000', 150))
    img.blit(icon, x0 + 2 * s, y0 + 2 * s, s)
    img.rect(x0 + 38 * s, y0 + 5 * s, x0 + 100 * s, y0 + 11 * s - 1, hexc('#FFFFFF', 230))
    img.rect(x0 + 38 * s, y0 + 16 * s, x0 + 130 * s, y0 + 21 * s - 1, hexc('#A0A0A0', 200))
    img.rect(x0 + 38 * s, y0 + 25 * s, x0 + 90 * s, y0 + 30 * s - 1, hexc('#A0A0A0', 200))


def comparison(icons):
    col_w, pad = 320, 24
    img = Img(col_w * len(icons) + pad, 520, hexc('#3C4A3A'))
    # Arka plan: bulanık oyun dünyası yerine yumuşak gökyüzü/çimen geçişi
    for y in range(img.h):
        t = y / img.h
        sky, grass = (120, 150, 190), (70, 95, 60)
        col = tuple(round(sky[i] * (1 - t) + grass[i] * t) for i in range(3)) + (255,)
        for x in range(img.w):
            img.p[y][x] = col
    for i, icon in enumerate(icons):
        x0 = pad + i * col_w
        digit(img, str(i + 1), x0 + 116, 12, 8, hexc('#FFFFFF'))
        img.blit(icon, x0 + 76, 64, 4)            # 128x128
        mod_row(img, icon, x0, 214, 1)            # oyun içi: GUI ölçeği 1 (32 px)
        mod_row(img, icon, x0, 270, 2)            # oyun içi: GUI ölçeği 2 (64 px), 1920x1080'de yaygın
        img.blit(icon, x0 + 20, 430, 2)           # açık zeminde 64 px
        light = Img(36, 36, hexc('#E8E8E8'))
        img.blit(light, x0 + 160, 428, 2)
        img.blit(icon, x0 + 164, 432, 2)
    return img


if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else 'docs/simge-secenekleri'
    os.makedirs(out, exist_ok=True)
    icons = [option1(), option2(), option3()]
    for i, icon in enumerate(icons, 1):
        icon.scaled(4).save(os.path.join(out, f'secenek-{i}.png'))
    comparison(icons).save(os.path.join(out, 'karsilastirma.png'))
    chosen = option3_landscape()
    chosen.scaled(4).save(os.path.join(out, 'secenek-3b.png'))
    ee_path = sys.argv[2] if len(sys.argv) > 2 else '../EkrandaEnvanter/src/main/resources/assets/ekrandaenvanter/icon.png'
    if os.path.exists(ee_path):
        family(sample(load_png(ee_path), N), chosen).save(os.path.join(out, 'aile-karsilastirma.png'))
    print('yazıldı:', out)
