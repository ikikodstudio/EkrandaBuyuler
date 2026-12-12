# Senaryo görüntülerini (a–e) iki klasörden yan yana koyar: solda referans, sağda bizim.
# Ek kütüphane gerekmez; büyük görüntüler önce macOS'un sips aracıyla küçültülür (yoksa olduğu gibi okunur).
# Kullanım: python3 -I scripts/karsilastir.py <sol klasör> <sağ klasör> <çıktı.png> "<sol başlık>" "<sağ başlık>"
#           [a=sol notu|sağ notu ...]
import os, shutil, struct, subprocess, sys, tempfile, zlib

SCENARIOS = [
    ("a", "senaryo-a-bos-envanter", "(A) BOS ENVANTER"),
    ("b", "senaryo-b-dolu-envanter", "(B) DOLU ENVANTER"),
    ("c", "senaryo-c-zirh-emilim-bos-envanter", "(C) TAM ZIRH + 2 SIRA SARI KALP, BOS ENVANTER"),
    ("d", "senaryo-d-zirh-emilim-dolu-envanter", "(D) TAM ZIRH + 2 SIRA SARI KALP, DOLU ENVANTER"),
    ("e", "senaryo-e-yaratici", "(E) YARATICI"),
]


def load_png(path):
    data = open(path, 'rb').read()
    pos, idat = 8, b''
    while pos < len(data):
        n = struct.unpack('>I', data[pos:pos + 4])[0]
        t, d = data[pos + 4:pos + 8], data[pos + 8:pos + 8 + n]
        if t == b'IHDR':
            w, h, depth, ctype, _, _, inter = struct.unpack('>IIBBBBB', d)
            assert depth == 8 and ctype in (2, 6) and inter == 0, 'desteklenmeyen PNG: ' + path
            bpp = 4 if ctype == 6 else 3
        elif t == b'IDAT':
            idat += d
        pos += 12 + n
    raw, stride = zlib.decompress(idat), w * bpp
    rows, prev, i = [], bytearray(stride), 0
    for _ in range(h):
        f, line = raw[i], bytearray(raw[i + 1:i + 1 + stride])
        i += 1 + stride
        if f == 1:
            for x in range(bpp, stride): line[x] = (line[x] + line[x - bpp]) & 255
        elif f == 2:
            for x in range(stride): line[x] = (line[x] + prev[x]) & 255
        elif f == 3:
            for x in range(stride):
                a = line[x - bpp] if x >= bpp else 0
                line[x] = (line[x] + (a + prev[x]) // 2) & 255
        elif f == 4:
            for x in range(stride):
                a = line[x - bpp] if x >= bpp else 0
                b, c = prev[x], prev[x - bpp] if x >= bpp else 0
                pa, pb, pc = abs(b - c), abs(a - c), abs(a + b - 2 * c)
                line[x] = (line[x] + (a if pa <= pb and pa <= pc else b if pb <= pc else c)) & 255
        rgb = bytearray(w * 3)
        for x in range(w):
            rgb[x * 3:x * 3 + 3] = line[x * bpp:x * bpp + 3]
        rows.append(rgb)
        prev = line
    return w, h, rows


def save_png(path, w, h, rows):
    raw = b''.join(b'\x00' + bytes(r) for r in rows)

    def chunk(t, d):
        return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)

    png = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 2, 0, 0, 0))
    png += chunk(b'IDAT', zlib.compress(raw, 6)) + chunk(b'IEND', b'')
    open(path, 'wb').write(png)


# 5x7 piksel yazı (yalnızca ASCII büyük harf, rakam ve birkaç işaret)
FONT = {
    'A': ["01110", "10001", "10001", "11111", "10001", "10001", "10001"],
    'B': ["11110", "10001", "10001", "11110", "10001", "10001", "11110"],
    'C': ["01111", "10000", "10000", "10000", "10000", "10000", "01111"],
    'D': ["11110", "10001", "10001", "10001", "10001", "10001", "11110"],
    'E': ["11111", "10000", "10000", "11110", "10000", "10000", "11111"],
    'F': ["11111", "10000", "10000", "11110", "10000", "10000", "10000"],
    'G': ["01111", "10000", "10000", "10011", "10001", "10001", "01111"],
    'H': ["10001", "10001", "10001", "11111", "10001", "10001", "10001"],
    'I': ["11111", "00100", "00100", "00100", "00100", "00100", "11111"],
    'J': ["00111", "00010", "00010", "00010", "00010", "10010", "01100"],
    'K': ["10001", "10010", "10100", "11000", "10100", "10010", "10001"],
    'L': ["10000", "10000", "10000", "10000", "10000", "10000", "11111"],
    'M': ["10001", "11011", "10101", "10101", "10001", "10001", "10001"],
    'N': ["10001", "11001", "10101", "10011", "10001", "10001", "10001"],
    'O': ["01110", "10001", "10001", "10001", "10001", "10001", "01110"],
    'P': ["11110", "10001", "10001", "11110", "10000", "10000", "10000"],
    'R': ["11110", "10001", "10001", "11110", "10100", "10010", "10001"],
    'S': ["01111", "10000", "10000", "01110", "00001", "00001", "11110"],
    'T': ["11111", "00100", "00100", "00100", "00100", "00100", "00100"],
    'U': ["10001", "10001", "10001", "10001", "10001", "10001", "01110"],
    'V': ["10001", "10001", "10001", "10001", "10001", "01010", "00100"],
    'W': ["10001", "10001", "10001", "10101", "10101", "11011", "10001"],
    'X': ["10001", "10001", "01010", "00100", "01010", "10001", "10001"],
    'Y': ["10001", "10001", "01010", "00100", "00100", "00100", "00100"],
    'Z': ["11111", "00001", "00010", "00100", "01000", "10000", "11111"],
    '0': ["01110", "10011", "10101", "10101", "10101", "11001", "01110"],
    '1': ["00100", "01100", "00100", "00100", "00100", "00100", "01110"],
    '2': ["01110", "10001", "00001", "00110", "01000", "10000", "11111"],
    '3': ["11110", "00001", "00001", "01110", "00001", "00001", "11110"],
    '4': ["00010", "00110", "01010", "10010", "11111", "00010", "00010"],
    '5': ["11111", "10000", "11110", "00001", "00001", "10001", "01110"],
    '6': ["01110", "10000", "10000", "11110", "10001", "10001", "01110"],
    '7': ["11111", "00001", "00010", "00100", "01000", "01000", "01000"],
    '8': ["01110", "10001", "10001", "01110", "10001", "10001", "01110"],
    '9': ["01110", "10001", "10001", "01111", "00001", "00001", "01110"],
    ' ': ["00000"] * 7,
    ':': ["00000", "00100", "00100", "00000", "00100", "00100", "00000"],
    '+': ["00000", "00100", "00100", "11111", "00100", "00100", "00000"],
    '-': ["00000", "00000", "00000", "11111", "00000", "00000", "00000"],
    '(': ["00010", "00100", "01000", "01000", "01000", "00100", "00010"],
    ')': ["01000", "00100", "00010", "00010", "00010", "00100", "01000"],
    ',': ["00000", "00000", "00000", "00000", "00110", "00100", "01000"],
    '.': ["00000", "00000", "00000", "00000", "00000", "01100", "01100"],
    '/': ["00001", "00010", "00010", "00100", "01000", "01000", "10000"],
    '"': ["01010", "01010", "00000", "00000", "00000", "00000", "00000"],
}


def text(rows, x0, y0, s, scale, col):
    x = x0
    for ch in s.upper():
        g = FONT.get(ch, FONT[' '])
        for gy, line in enumerate(g):
            for gx, v in enumerate(line):
                if v == '1':
                    for yy in range(scale):
                        r = rows[y0 + gy * scale + yy]
                        for xx in range(scale):
                            p = (x + gx * scale + xx) * 3
                            if 0 <= p < len(r) - 2:
                                r[p:p + 3] = bytes(col)
        x += 6 * scale


def shrink(src, width, tmp):
    if shutil.which('sips'):
        out = os.path.join(tmp, os.path.basename(src))
        subprocess.run(['sips', '--resampleWidth', str(width), src, '--out', out], check=True,
                       stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        return out
    return src


def main():
    left_dir, right_dir, out, left_title, right_title = sys.argv[1:6]
    notes = {}
    for arg in sys.argv[6:]:
        key, val = arg.split('=', 1)
        notes[key] = val.split('|')
    W, PAD, HEAD = 854, 16, 52
    tmp = tempfile.mkdtemp()
    images = {}
    for key, name, _ in SCENARIOS:
        for side, d in (('L', left_dir), ('R', right_dir)):
            p = os.path.join(d, name + '.png')
            images[key, side] = load_png(shrink(p, W, tmp)) if os.path.exists(p) else None
    ih = max(img[1] for img in images.values() if img)
    total_w = PAD * 3 + W * 2
    row_h = HEAD + ih + PAD
    total_h = 70 + row_h * len(SCENARIOS)
    canvas = [bytearray(bytes((24, 26, 34)) * total_w) for _ in range(total_h)]
    white, yellow, gray = (255, 255, 255), (255, 214, 92), (190, 196, 210)
    text(canvas, PAD, 16, left_title, 3, yellow)
    text(canvas, PAD * 2 + W, 16, right_title, 3, yellow)
    for i, (key, _, label) in enumerate(SCENARIOS):
        y0 = 70 + i * row_h
        text(canvas, PAD, y0 + 4, label, 3, white)
        for j, side in enumerate(('L', 'R')):
            x0 = PAD + j * (W + PAD)
            note = notes.get(key, ['', ''])[j]
            if note:
                text(canvas, x0, y0 + 32, note, 2, gray)
            img = images[key, side]
            if not img:
                continue
            w, h, rows = img
            for yy in range(h):
                canvas[y0 + HEAD + yy][x0 * 3:(x0 + w) * 3] = rows[yy]
    save_png(out, total_w, total_h, canvas)
    shutil.rmtree(tmp, ignore_errors=True)
    print('yazıldı:', out)


if __name__ == '__main__':
    main()
