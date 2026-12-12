#!/usr/bin/env bash
# Denetimler ve testler. Gerçek Minecraft klasörüne ASLA dokunmaz; istemci yalnızca ./run içinde çalışır.
#   ./test.sh [check] [düğüm]   → dil dosyası + sabit metin + kişisel yol denetimi, JUnit, derleme
#   ./test.sh client [düğüm]    → geliştirme istemcisini açar (gradlew runClient, çalışma klasörü ./run)
#   ./test.sh gametest [düğüm]  → otomatik istemci testi + ekran görüntüleri (build/ekran-goruntuleri/<düğüm>/)
#   ./test.sh gametest-modmenu [düğüm] → aynı test, Mod Menu yüklüyken
#   ./test.sh gametest-birlikte [düğüm] → Ekranda Envanter'in o sürüm jar'ı ile birlikte (jar: EKRANDA_ENVANTER_JAR
#       ya da ${EKRANDA_ENVANTER_DIR:-../EkrandaEnvanter}/dist/ içindeki "+mc<test.ee_title>" jar'ı;
#       git'e girmeyen yan-modlar/'a kopyalanır)
#   ./test.sh gametest-referans [düğüm] → görsel karşılaştırma: git'e girmeyen yan-modlar/referans/ içindeki jar'larla
#       (Held Item Info + Inventory HUD+) a–e senaryoları; bizim liste kapalı
#   ./test.sh gametest-max <düğüm> [birlikte|modmenu] → grubun dağıtılacak jar'ı grubun EN YÜKSEK sürümünde
#   ./test.sh tum-surumler      → bütün düğümlerde check + gametest + gametest-max + birlikte + modmenu, özet tablosu
# Her oyun testinde ön plandaki uygulama saniyede bir okunur (lsappinfo, izin gerektirmez); test penceresi öne
# gelirse bildirilir.
set -euo pipefail
cd "$(dirname "$0")"
source scripts/ortam.sh

kip="${1:-check}"
dugum="${2:-$VARSAYILAN_DUGUM}"
LANG_DIR="src/main/resources/assets/ekrandabuyuler/lang"

dil_denetimi() {
    echo "==> Dil dosyaları: tr_tr ve en_us anahtarları aynı mı?"
    python3 -I - "$LANG_DIR/tr_tr.json" "$LANG_DIR/en_us.json" <<'PY'
import json, sys
tr, en = (json.load(open(p, encoding="utf-8")) for p in sys.argv[1:3])
eksik_en, eksik_tr = sorted(set(tr) - set(en)), sorted(set(en) - set(tr))
bos = sorted(k for d in (tr, en) for k, v in d.items() if not str(v).strip())
for ad, liste in (("en_us'ta eksik", eksik_en), ("tr_tr'de eksik", eksik_tr), ("boş değer", bos)):
    for k in liste:
        print(f"   {ad}: {k}")
if eksik_en or eksik_tr or bos:
    sys.exit(1)
print(f"   tamam ({len(tr)} anahtar)")
PY
}

sabit_metin_denetimi() {
    echo "==> Kodda oyuncuya görünen sabit metin var mı? (Component.literal(\"...harf...\"))"
    # Bilinçli istisna gerekirse satır sonuna şu yorum eklenir:  // metin-denetimi: izinli
    if grep -rnE 'Component\.literal\("[^"]*[[:alpha:]]' src/main/java | grep -v 'metin-denetimi: izinli'; then
        echo "   HATA: yukarıdaki metinler dil dosyasına taşınmalı (Component.translatable)." >&2
        exit 1
    fi
    echo "   tamam"
}

kisisel_yol_denetimi() {
    echo "==> Depo dosyalarında kişisel yol var mı? (mutlak kullanıcı klasörü yolu, kullanıcı adı, ev klasörü)"
    # Git'e girecek bütün metin dosyaları (izlenen + yeni, .gitignore dışı). "~/..." serbesttir (kullanıcı adı içermez).
    python3 -I - "$(id -un)" "$HOME" <<'PY'
import re, subprocess, sys
kullanici, ev = sys.argv[1], sys.argv[2]
# Desenler parça parça yazılır ki bu betik kendini yakalamasın
desenler = [
    ("macOS kullanıcı klasörü", re.compile("/" + "Users/[^/\\s`'\")]+")),
    ("Linux ev klasörü", re.compile("/" + "home/[a-z_][a-z0-9_-]*")),
    ("Windows kullanıcı klasörü", re.compile("[A-Za-z]:\\\\" + "Users\\\\", re.I)),
]
sabitler = [("ev klasörü", ev)] if len(ev) > 1 else []
if len(kullanici) >= 4:
    sabitler.append(("kullanıcı adı", kullanici))
hata = 0
sys.stdout.reconfigure(line_buffering=True)
dosyalar = subprocess.run(["git", "ls-files", "-z", "--cached", "--others", "--exclude-standard"],
                          capture_output=True, check=True).stdout.decode("utf-8").split("\0")
if len(dosyalar) < 10:
    print("   HATA: dosya listesi alınamadı", file=sys.stderr)
    sys.exit(1)
for yol in dosyalar:
    if not yol:
        continue
    try:
        veri = open(yol, "rb").read()
    except OSError:
        continue  # silinmiş ama henüz commit edilmemiş dosya
    if b"\0" in veri[:8000]:
        continue  # ikili dosya (png, jar)
    metin = veri.decode("utf-8", "replace")
    for no, satir in enumerate(metin.splitlines(), 1):
        bulunan = [ad for ad, d in desenler if d.search(satir)] + [ad for ad, v in sabitler if v in satir]
        for ad in bulunan:
            print(f"   {yol}:{no}: {ad}")
            hata += 1
if hata:
    print("   HATA: depo dosyalarına mutlak/kişisel yol yazma; depo köküne göreli yol ya da ~/ kullan.", file=sys.stderr)
    sys.exit(1)
print("   tamam")
PY
}


# toml'dan düğüm özelliği okur: toml_oku <düğüm> <anahtar> (ör. test.ee_title); yoksa boş
toml_oku() {
    python3 -I -c '
import sys, tomllib
d = tomllib.load(open("stonecutter.properties.toml", "rb")).get(sys.argv[1], {})
for k in sys.argv[2].split("."):
    d = d.get(k, {}) if isinstance(d, dict) else {}
print(d if isinstance(d, str) else "")
' "$1" "$2"
}

# Bütün düğümler, toml'daki sırayla (1.21 → 26.4)
tum_dugumler() {
    python3 -I -c '
import tomllib
t = tomllib.load(open("stonecutter.properties.toml", "rb"))
print(" ".join(k for k, v in t.items() if isinstance(v, dict) and k.endswith("-fabric")))
'
}

# Test penceresi öne geldi mi? Ön plandaki uygulamanın süreci oyun testiyse (geliştirme başlatıcısı) kaydedilir.
ODAK_PID=""
ODAK_DOSYA=""
odak_izle_basla() {
    ODAK_DOSYA="build/odak/$1.txt"
    mkdir -p build/odak && : > "$ODAK_DOSYA"
    command -v lsappinfo >/dev/null || return 0
    (
        while true; do
            pid=$(lsappinfo info -only pid "$(lsappinfo front 2>/dev/null)" 2>/dev/null \
                | grep -oE 'pid ?= ?[0-9]+' | grep -oE '[0-9]+' | head -n 1 || true)
            if [ -n "$pid" ] && ps -o command= -p "$pid" 2>/dev/null | grep -qE 'fabric[.]client[.]gametest'; then
                date '+%H:%M:%S' >> "$ODAK_DOSYA"
            fi
            sleep 1
        done
    ) &
    ODAK_PID=$!
}
odak_izle_bitir() {
    if [ -n "$ODAK_PID" ]; then
        kill "$ODAK_PID" 2>/dev/null || true
        wait "$ODAK_PID" 2>/dev/null || true
    fi
    ODAK_PID=""
    if [ -s "$ODAK_DOSYA" ]; then
        echo "Pencere odağı: UYARI — test penceresi öne geldi ($(wc -l < "$ODAK_DOSYA" | tr -d ' ') sn, ilk $(head -n 1 "$ODAK_DOSYA"))"
    else
        echo "Pencere odağı: test penceresi öne gelmedi"
    fi
}
trap '[ -n "$ODAK_PID" ] && kill "$ODAK_PID" 2>/dev/null; true' EXIT

# oyun_testi <gradle projesi> <görüntü klasörü adı> [gradle argümanları...]
# Geçici test dünyası versions/<proje>/build/run/clientGameTest altında kurulur ve silinir. Oyun penceresi birkaç
# saniye görünür (öne gelmez); ekran görüntülerini oyun kendisi dosyaya yazar (ekran izni gerekmez).
oyun_testi() {
    local proje="$1" ad="$2"
    shift 2
    local calisma="versions/$proje/build/run/clientGameTest" durum=0
    odak_izle_basla "$ad"
    ./gradlew "$@" ":$proje:runClientGameTest" || durum=$?
    echo
    odak_izle_bitir
    local hedef="build/ekran-goruntuleri/$ad"
    rm -rf "$hedef" && mkdir -p "$hedef"
    cp "$calisma"/screenshots/*.png "$hedef"/ 2>/dev/null || true
    echo "Zamanlayıcı eşleşmesi (TimerSyncTest):"
    grep -ho '\[sayaç\].*' "$calisma"/logs/latest.log 2>/dev/null || echo "   (bulunamadı)"
    echo "Ekran görüntüleri: $hedef/ ($(ls -1 "$hedef"/*.png 2>/dev/null | wc -l | tr -d ' ') dosya)"
    return $durum
}

# Ekranda Envanter'in düğüme uyan jar'ını yan-modlar/'a koyar (yan-modlar/referans/ yerinde kalır).
# ee_jar_hazirla <düğüm> [max]: max ile grubun en yüksek sürümünü kapsayan jar (test.max_ee_title, yoksa test.ee_title)
ee_jar_hazirla() {
    local baslik jar="${EKRANDA_ENVANTER_JAR:-}"
    baslik="$(toml_oku "$1" test.ee_title)"
    if [ "${2:-}" = max ] && [ -n "$(toml_oku "$1" test.max_ee_title)" ]; then baslik="$(toml_oku "$1" test.max_ee_title)"; fi
    if [ -z "$jar" ]; then
        jar="$(ls -1t "${EKRANDA_ENVANTER_DIR:-../EkrandaEnvanter}"/dist/ekrandaenvanter-*+mc"$baslik".jar 2>/dev/null | head -n 1 || true)"
    fi
    if [ -z "$jar" ] || [ ! -f "$jar" ]; then
        echo "HATA: Ekranda Envanter jar'ı bulunamadı (+mc$baslik). EKRANDA_ENVANTER_JAR ya da EKRANDA_ENVANTER_DIR ver," >&2
        echo "      ya da ../EkrandaEnvanter içinde ./build.sh all çalıştır." >&2
        return 1
    fi
    mkdir -p yan-modlar && rm -f yan-modlar/*.jar
    cp "$jar" yan-modlar/
    echo "==> Yan mod: $(basename "$jar")"
}

check_calistir() {
    dil_denetimi
    sabit_metin_denetimi
    kisisel_yol_denetimi
    echo "==> JUnit testleri ve derleme ($1)"
    ./gradlew ":$1:test" ":$1:build" ":$1:compileGametestJava"
    echo "==> Test özeti"
    python3 -I -c '
import glob, sys, xml.etree.ElementTree as ET
t = f = 0
for p in glob.glob(sys.argv[1] + "/*.xml"):
    r = ET.parse(p).getroot()
    t += int(r.get("tests")); f += int(r.get("failures")) + int(r.get("errors"))
print(f"   {t} test, {f} hata")
' versions/"$1"/build/test-results/test
}

# gametest_max <düğüm> [birlikte|modmenu]; grubun en yüksek sürümü tanımlı değilse çıkış 2 (özet "—")
gametest_max() {
    local d="$1" ek="${2:-}" max_mc max_api mm
    max_mc="$(toml_oku "$d" test.max_mc)"
    max_api="$(toml_oku "$d" test.max_fabric_api)"
    # Grup, EE'nin iki grubuna yayılıyorsa en yüksek sürümün Mod Menu'sü ayrı (test.max_modmenu)
    mm="$(toml_oku "$d" test.max_modmenu)"
    [ -n "$mm" ] || mm="$(toml_oku "$d" deps.modmenu)"
    if [ -z "$max_mc" ] || [ -z "$max_api" ]; then
        echo "[$d] bölümünde test.max_mc / test.max_fabric_api yok (karartılmamış tek sürümlü grup): atlandı" >&2
        return 2
    fi
    local args=(--no-configuration-cache -Pekranda.maxOf="$d" -Pekranda.maxMc="$max_mc"
        -Pekranda.maxFabricApi="$max_api" -Pekranda.maxModMenu="$mm")
    local ad="$d-max"
    case "$ek" in
        birlikte) ee_jar_hazirla "$d" max || return 1; args+=(-Pekranda.yanModlar=true); ad="$d-max-birlikte" ;;
        modmenu) args+=(-Pekranda.modmenu=true); ad="$d-max-modmenu" ;;
        "") ;;
        *) echo "HATA: bilinmeyen ek: $ek (birlikte|modmenu)" >&2; return 2 ;;
    esac
    echo "==> $d jar'ı, Minecraft $max_mc üzerinde (Fabric API $max_api) ${ek:+[$ek]}"
    # Eski adlı jar kalmasın (jar adı sürüm aralığını taşır; -max düğümü klasörde tek jar bekler)
    rm -rf versions/"$d"/build/libs
    ./gradlew ":$d:build"
    # Yapılandırma az önce derlenen jar'ı okur: önbelleğe alınmış yapılandırma kullanılmasın (--no-configuration-cache)
    oyun_testi "$d-max" "$ad" "${args[@]}"
}

# tum_surumler: her adım ayrı günlüğe yazılır; biri kalsa da sonrakiler sürer. Özet: build/tum-surumler/ozet.md
tum_surumler() {
    local kok="build/tum-surumler"
    rm -rf "$kok" && mkdir -p "$kok"
    local ozet="$kok/ozet.md"
    {
        echo "| Düğüm | Minecraft | Jar | check | gametest | max | birlikte | max+birlikte | modmenu | Pencere öne geldi | Sayaç |"
        echo "|---|---|---|---|---|---|---|---|---|---|---|"
    } > "$ozet"
    adim() {  # adim <düğüm> <ad> <test.sh argümanları...> → geçti / KALDI / — (atlandı)
        local d="$1" a="$2" kod=0
        shift 2
        echo "==> [$d] $a" >&2
        "$0" "$@" > "$kok/$d-$a.log" 2>&1 || kod=$?
        case "$kod" in 0) echo "geçti" ;; 2) echo "—" ;; *) echo "KALDI" ;; esac
    }
    local d c g m b mb mm odak sayac jar
    for d in $(tum_dugumler); do
        rm -rf versions/"$d"/build/libs  # eski adlı jar kalmasın
        c=$(adim "$d" check check "$d")
        # check jar'ı derler (max adımı libs/ klasörünü silip yeniden derler; ad aynı)
        jar=$(ls -1 versions/"$d"/build/libs/*.jar 2>/dev/null | grep -v -- '-sources\.jar$' | head -n 1 | xargs -n 1 basename 2>/dev/null || true)
        g=$(adim "$d" gametest gametest "$d")
        sayac=$(grep -ho '\[sayaç\].*' "$kok/$d-gametest.log" 2>/dev/null | tail -n 1 | sed 's/|/\\|/g' || true)
        m=$(adim "$d" max gametest-max "$d")
        b=$(adim "$d" birlikte gametest-birlikte "$d")
        mb=$(adim "$d" max-birlikte gametest-max "$d" birlikte)
        mm=$(adim "$d" modmenu gametest-modmenu "$d")
        odak=$(cat "$kok/$d"-*.log | grep -c 'test penceresi öne geldi' || true)
        echo "| $d | $(toml_oku "$d" mod.mc_title) | ${jar:-?} | $c | $g | $m | $b | $mb | $mm | $([ "$odak" = 0 ] && echo hayır || echo "EVET ($odak test)") | ${sayac:-?} |" >> "$ozet"
    done
    echo
    cat "$ozet"
    echo
    echo "Günlükler: $kok/"
    ! grep -q 'KALDI' "$ozet"
}

case "$kip" in
    check)
        check_calistir "$dugum"
        echo
        echo "TÜM DENETİMLER GEÇTİ"
        ;;
    client)
        # Geliştirme istemcisi projedeki ./run klasörünü kullanır; ilk açılışta dili Türkçe yap.
        mkdir -p run
        [ -f run/options.txt ] || echo "lang:tr_tr" > run/options.txt
        ./gradlew ":$dugum:runClient"
        ;;
    gametest)
        oyun_testi "$dugum" "$dugum"
        ;;
    gametest-modmenu)
        # Aynı oyun testi, Mod Menu yüklüyken (modun Mod Menu girişi de denenir). Mod Menu jar'a girmez.
        oyun_testi "$dugum" "$dugum-modmenu" -Pekranda.modmenu=true
        ;;
    gametest-birlikte)
        # Ekranda Envanter'in jar'ı yalnızca yan-modlar/ üzerinden oyun testine eklenir; gerçek Minecraft
        # klasörüne ya da Modrinth profillerine dokunulmaz. Yol depo köküne göreli ya da ortam değişkeninden.
        ee_jar_hazirla "$dugum"
        oyun_testi "$dugum" "$dugum-birlikte" -Pekranda.yanModlar=true
        ;;
    gametest-referans)
        # Jar'lar elle indirilir (Modrinth, 26.2 Fabric) ve yan-modlar/referans/ içine konur; kaynak kodlarına bakılmaz.
        if ! ls yan-modlar/referans/*.jar >/dev/null 2>&1; then
            echo "HATA: yan-modlar/referans/ içinde jar yok (Held Item Info ve Inventory HUD+, 26.2 Fabric)." >&2
            exit 1
        fi
        echo "==> Referans modlar: $(cd yan-modlar/referans && ls -1 *.jar | tr '\n' ' ')"
        oyun_testi "$dugum" "$dugum-referans" -Pekranda.yanModlar=referans
        ;;
    gametest-max)
        [ -n "${2:-}" ] || { echo "Kullanım: ./test.sh gametest-max <düğüm> [birlikte|modmenu]" >&2; exit 2; }
        gametest_max "$dugum" "${3:-}"
        ;;
    tum-surumler)
        tum_surumler
        ;;
    *)
        echo "Kullanım: ./test.sh [check|client|gametest|gametest-modmenu|gametest-birlikte|gametest-referans|gametest-max|tum-surumler] [düğüm]" >&2
        exit 2
        ;;
esac
