"""Kural bozma taraması (savunma: "testleriniz hatalı bir sürümü yakalar mı?").

Her satır bir kuralı bilerek bozar (kaynak kodda ya da şemada tek bir metni
değiştirir), o modülün ve ona bağlı modüllerin testlerini çalıştırır
(cekirdek → cekirdek; veri → veri + api; api → api) ve dosyayı HER DURUMDA
geri yükler. Sonuç:
  YAKALANDI     -> en az bir test kırıldı (iyi)
  YAKALANMADI   -> bütün testler geçti: test boşluğu ya da eşdeğer bozma
  EŞLEŞMEDİ     -> aranan metin kodda yok (kod değişmiş; listeyi güncelleyin)

Kullanım (proje kökünde; JAVA_HOME tanımlı olmalı):
  python araclar/kural_bozma_taramasi.py          # hepsi (~25 dk)
  python araclar/kural_bozma_taramasi.py 6 22 30  # yalnız bu numaralar
  python araclar/kural_bozma_taramasi.py taban    # hiçbir şey bozmadan: testler geçmeli
  python araclar/kural_bozma_taramasi.py kara-kutu [numaralar]
      # aynı bozmalar, ama YALNIZCA kara kutu (HTTP) testleri çalışır:
      # KaraKutuKabulTest + KaraKutuSinirTest + ZamanaBagliKabulTest. "Hatalı bir sürümü dışarıdan,
      # koda bakmadan fark eder miyiz?" sorusunun ölçüsü (~45 dk).
  python araclar/kural_bozma_taramasi.py dis-paket [numaralar]
      # aynı bozmalar; bozulmuş kod jar olarak derlenir, GERÇEK sunucu boş bir
      # veritabanıyla açılır ve YALNIZCA bağımsız doğrulama paketi (dogrulama/,
      # Node, yalnız HTTP; K50) çalışır. Java test kodu hiç kullanılmaz:
      # "başka bir dilde, koddan habersiz yazılmış testler bu sürümü yakalar mı?" (~70 dk).

Önce `taban` çalıştırın: testler temiz kodda geçmiyorsa sonuçlar anlamsızdır.
Sonuçlar ve bulunan boşluklar: docs/SAVUNMA_REHBERI.md, "Kural bozma taraması".
"""
import io, os, subprocess, sys

sys.stdout.reconfigure(encoding="utf-8")
KOK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MVNW = os.path.join(KOK, "mvnw.cmd" if os.name == "nt" else "mvnw")

M = [
 ('Para yarım kuruş: HALF_UP→HALF_EVEN', 'cekirdek/src/main/java/siirtfistik/cekirdek/degerler/Para.java', 'YUVARLAMA_KURALI = RoundingMode.HALF_UP', 'YUVARLAMA_KURALI = RoundingMode.HALF_EVEN'),
 ('Ağırlık yarım gram: HALF_UP→HALF_EVEN', 'cekirdek/src/main/java/siirtfistik/cekirdek/degerler/Agirlik.java', 'YUVARLAMA_KURALI = RoundingMode.HALF_UP', 'YUVARLAMA_KURALI = RoundingMode.HALF_EVEN'),
 ('Oran %100 reddedilir', 'cekirdek/src/main/java/siirtfistik/cekirdek/degerler/Oran.java', 'yuzde.compareTo(EN_COK) > 0', 'yuzde.compareTo(EN_COK) >= 0'),
 ('IBAN mod-97 denetimi yok', 'cekirdek/src/main/java/siirtfistik/cekirdek/degerler/Iban.java', '!new BigInteger(sayi.toString()).mod(DOKSAN_YEDI).equals(BigInteger.ONE)', 'false'),
 ('TC 11. hane denetimi yok', 'cekirdek/src/main/java/siirtfistik/cekirdek/degerler/TcKimlikNo.java', 'd[9] == onuncu && d[10] == toplam % 10', 'd[9] == onuncu'),
 ('TC 10. hane denetimi yok', 'cekirdek/src/main/java/siirtfistik/cekirdek/degerler/TcKimlikNo.java', 'd[9] == onuncu && d[10] == toplam % 10', 'd[10] == toplam % 10'),
 ('TC 0 ile başlayabilir', 'cekirdek/src/main/java/siirtfistik/cekirdek/degerler/TcKimlikNo.java', " || s.charAt(0) == '0'", ''),
 ('Telefon cep (5) şartı yok', 'cekirdek/src/main/java/siirtfistik/cekirdek/degerler/Telefon.java', 's.matches("5\\\\d{9}")', 's.matches("\\\\d{10}")'),
 ('Dönem bitiş günü hariç', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/Donem.java', '!gun.isBefore(baslangic) && !gun.isAfter(bitis)', '!gun.isBefore(baslangic) && gun.isBefore(bitis)'),
 ('Dönem başlangıç günü hariç', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/Donem.java', '!gun.isBefore(baslangic) && !gun.isAfter(bitis)', 'gun.isAfter(baslangic) && !gun.isAfter(bitis)'),
 ('Dönem ters tarih kabul', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/Donem.java', 'if (baslangic.isAfter(bitis))', 'if (false)'),
 ('Kesinti bitiş günü hariç', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/KesintiHesaplayici.java', 'p.bitis().map(b -> !gun.isAfter(b))', 'p.bitis().map(b -> gun.isBefore(b))'),
 ('Kesinti başlangıç günü hariç', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/KesintiHesaplayici.java', 'return !gun.isBefore(p.baslangic()) &&', 'return gun.isAfter(p.baslangic()) &&'),
 ('Süresiz kesinti geçersiz', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/KesintiHesaplayici.java', '.orElse(true);', '.orElse(false);'),
 ('Kesinti = brüt reddedilir', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/KesintiHesaplayici.java', 'if (toplam.buyuktur(odemeBrutu))', 'if (toplam.buyukVeyaEsittir(odemeBrutu))'),
 ('Kesinti brütü aşabilir', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/KesintiHesaplayici.java', 'if (toplam.buyuktur(odemeBrutu))', 'if (false)'),
 ('Aynı tür iki oran sessizce', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/KesintiHesaplayici.java', 'if (gorulenTurler.contains(p.tur()))', 'if (false)'),
 ('Net 0 kg kabul (kalite)', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/NetAgirlikHesaplayici.java', 'if (net.kucukVeyaEsittir(Agirlik.SIFIR))', 'if (net.kucuktur(Agirlik.SIFIR))'),
 ('Brüt 0 kabul', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/NetAgirlikHesaplayici.java', 'if (brut.kucukVeyaEsittir(Agirlik.SIFIR))', 'if (brut.kucuktur(Agirlik.SIFIR))'),
 ('Dara 0 reddedilir', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/NetAgirlikHesaplayici.java', 'if (dara.kucuktur(Agirlik.SIFIR))', 'if (dara.kucukVeyaEsittir(Agirlik.SIFIR))'),
 ('Dara = brüt kabul', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/NetAgirlikHesaplayici.java', 'if (dara.buyukVeyaEsittir(brut))', 'if (dara.buyuktur(brut))'),
 ('Mahsup alacağı aşabilir (net eksi)', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/OdemeHesaplayici.java', 'Para mahsup = a.kalan().kucuktur(kalanAlacak) ? a.kalan() : kalanAlacak;', 'Para mahsup = a.kalan();'),
 ('Sıfır mahsup satırı yazılır', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/OdemeHesaplayici.java', 'if (mahsup.buyuktur(Para.SIFIR))', 'if (mahsup.buyukVeyaEsittir(Para.SIFIR))'),
 ('Eksi kalanlı avans sessizce', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/OdemeHesaplayici.java', 'if (a.kalan().kucuktur(Para.SIFIR))', 'if (false)'),
 ('Stok: tarihteki giriş hariç', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/StokHesaplayici.java', 'filter(g -> !g.tarih().isAfter(tarih))', 'filter(g -> g.tarih().isBefore(tarih))'),
 ('Stok: tarih süzgeci yok', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/StokHesaplayici.java', 'filter(g -> !g.tarih().isAfter(tarih))', 'filter(g -> true)'),
 ('Kantarda bekleyen: tarih süzgeci yok', 'cekirdek/src/main/java/siirtfistik/cekirdek/hesaplayicilar/StokHesaplayici.java', '.filter(f -> !f.tartimZamani().toLocalDate().isAfter(tarih))', '.filter(f -> true)'),
 ('Fiyat: sınıf eşleşmesi yok', 'cekirdek/src/main/java/siirtfistik/cekirdek/kurallar/FiyatBelirlemeKurali.java', 'f.tarih().equals(gun) && f.kaliteSinifiKodu().equals(analiz.kaliteSinifiKodu())', 'f.tarih().equals(gun)'),
 ('Fiyat: gün eşleşmesi yok', 'cekirdek/src/main/java/siirtfistik/cekirdek/kurallar/FiyatBelirlemeKurali.java', 'f.tarih().equals(gun) && f.kaliteSinifiKodu().equals(analiz.kaliteSinifiKodu())', 'f.kaliteSinifiKodu().equals(analiz.kaliteSinifiKodu())'),
 ('Fiyat: analiz başka fişin', 'cekirdek/src/main/java/siirtfistik/cekirdek/kurallar/FiyatBelirlemeKurali.java', 'if (analiz.fisId() != fis.id())', 'if (false)'),
 ('Açık avans: kalanı 0 olan da listede', 'cekirdek/src/main/java/siirtfistik/cekirdek/isakislari/AvansDurumu.java', '.filter(a -> a.kalan().buyuktur(Para.SIFIR))', '.filter(a -> a.kalan().buyukVeyaEsittir(Para.SIFIR))'),
 ('Avans 0 TL kabul', 'cekirdek/src/main/java/siirtfistik/cekirdek/isakislari/AvansKaydi.java', 'if (!girdi.tutar().buyuktur(Para.SIFIR))', 'if (girdi.tutar().kucuktur(Para.SIFIR))'),
 ('Avans bugünkü tarih reddedilir', 'cekirdek/src/main/java/siirtfistik/cekirdek/isakislari/AvansKaydi.java', 'if (girdi.verilisTarihi().isAfter(bugun))', 'if (!girdi.verilisTarihi().isBefore(bugun))'),
 ('Avans gelecek tarih kabul', 'cekirdek/src/main/java/siirtfistik/cekirdek/isakislari/AvansKaydi.java', 'if (girdi.verilisTarihi().isAfter(bugun))', 'if (false)'),
 ('Fiyatlandırma durum denetimi yok', 'cekirdek/src/main/java/siirtfistik/cekirdek/isakislari/FisFiyatlandirma.java', 'if (fis.durum() != FisDurumu.KALITE_BELIRLENDI)', 'if (false)'),
 ('Fiyat girişi pasif sınıfa', 'cekirdek/src/main/java/siirtfistik/cekirdek/isakislari/FiyatGirisi.java', 'siniflar.bul(kod).filter(s -> s.aktif()).isEmpty()', 'siniflar.bul(kod).isEmpty()'),
 ('Kalite durum denetimi yok', 'cekirdek/src/main/java/siirtfistik/cekirdek/isakislari/KaliteSiniflandirma.java', 'if (fis.durum() != FisDurumu.KALITE_BEKLIYOR)', 'if (false)'),
 ('Kalite pasif sınıfa', 'cekirdek/src/main/java/siirtfistik/cekirdek/isakislari/KaliteSiniflandirma.java', 'siniflar.bul(kod).filter(s -> s.aktif()).isEmpty()', 'siniflar.bul(kod).isEmpty()'),
 ('Bugünkü tartım sayısı: gün süzgeci yok', 'cekirdek/src/main/java/siirtfistik/cekirdek/isakislari/KantarTartimi.java', '.filter(f -> f.tartimZamani().toLocalDate().equals(gun))', '.filter(f -> true)'),
 ('Kesinti bitiş = başlangıç reddedilir', 'cekirdek/src/main/java/siirtfistik/cekirdek/isakislari/KesintiParametresiGirisi.java', 'bitis.get().isBefore(baslangic)', '!bitis.get().isAfter(baslangic)'),
 ('Kesinti türü büyük/küçük harf duyarlı', 'cekirdek/src/main/java/siirtfistik/cekirdek/isakislari/KesintiParametresiGirisi.java', 'return a.strip().toLowerCase(TURKCE).equals(b.strip().toLowerCase(TURKCE));', 'return a.strip().equals(b.strip());'),
 ('Kesinti aralıkları uç günde çakışmaz', 'cekirdek/src/main/java/siirtfistik/cekirdek/isakislari/KesintiParametresiGirisi.java', 'return !b1.isAfter(son2) && !b2.isAfter(son1);', 'return b1.isBefore(son2) && b2.isBefore(son1);'),
 ('Ödeme: ödenmiş fiş tekrar girer', 'cekirdek/src/main/java/siirtfistik/cekirdek/isakislari/UreticiOdemesi.java', '.filter(f -> f.durum() == FisDurumu.FIYATLANDI)', '.filter(f -> !f.durum().fiyatBekliyor())'),
 ('API: iş kuralı ihlali 422 yerine 400', 'api/src/main/java/siirtfistik/api/ortak/HataYakalayici.java', 'ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)', 'ResponseEntity.status(HttpStatus.BAD_REQUEST)'),
 ('API: olmayan kayıt 404 yerine 422', 'api/src/main/java/siirtfistik/api/ortak/HataYakalayici.java', 'ResponseEntity.status(HttpStatus.NOT_FOUND)', 'ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)'),
 ('API: kısıt ihlali 409 yerine 500', 'api/src/main/java/siirtfistik/api/ortak/HataYakalayici.java', 'ResponseEntity.status(HttpStatus.CONFLICT)', 'ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)'),
 ('API: okunamayan gövde 400 yerine 422', 'api/src/main/java/siirtfistik/api/ortak/HataYakalayici.java', 'ResponseEntity.badRequest().body(new HataYaniti("GECERSIZ_ISTEK", "İstek gövdesi okunamadı."', 'ResponseEntity.unprocessableContent().body(new HataYaniti("GECERSIZ_ISTEK", "İstek gövdesi okunamadı."'),
 ('API: hata alanı yanlış (brut → dara)', 'api/src/main/java/siirtfistik/api/ortak/HataYakalayici.java', 'case BRUT_SIFIR_VEYA_EKSI -> "brut";', 'case BRUT_SIFIR_VEYA_EKSI -> "dara";'),
 ('API: kimlik no maskesiz', 'api/src/main/java/siirtfistik/api/uretici/UreticiYaniti.java', 'u.kimlikNo().maskeli(),', 'u.kimlikNo().deger(),'),
 ('API: IBAN maskesiz', 'api/src/main/java/siirtfistik/api/uretici/UreticiYaniti.java', 'u.iban().map(i -> i.maskeli())', 'u.iban().map(i -> i.deger())'),
 ('API: güncellemede kimlik no kabul', 'api/src/main/java/siirtfistik/api/uretici/UreticiController.java', 'if (istek.kimlikNo() != null) {', 'if (false) {'),
 ('API: gönderilmeyen IBAN silinir', 'api/src/main/java/siirtfistik/api/uretici/UreticiController.java', 'istek.iban() != null, istek.iban()', 'true, istek.iban()'),
 ('API: güncellemede olmayan üretici 404 değil', 'api/src/main/java/siirtfistik/api/uretici/UreticiController.java', 'if (kayitlar.bul(id).isEmpty()) {', 'if (false) {'),
 ('API: fiş listesi en eski başta', 'api/src/main/java/siirtfistik/api/kantar/KantarController.java', 'return kaynak.reversed().stream()', 'return kaynak.stream()'),
 ('API: ödeme listesi en eski başta', 'api/src/main/java/siirtfistik/api/odeme/OdemeController.java', 'return l.reversed().stream()', 'return l.stream()'),
 ('Veri: tek işlem yok (ya hep ya hiç)', 'veri/src/main/java/siirtfistik/veri/sqlite/SqliteCalismaBirimi.java', 'return islem.execute(durum -> is.get());', 'return is.get();'),
 ('Veri: okurken dara yerine brüt', 'veri/src/main/java/siirtfistik/veri/sqlite/SqliteKantarFisiKayitlari.java', 'Agirlik.gramdan(brut), Agirlik.gramdan(dara), Agirlik.gramdan(net)', 'Agirlik.gramdan(brut), Agirlik.gramdan(brut), Agirlik.gramdan(net)'),
 ('Veri: net ödeme yerine brüt yazılır', 'veri/src/main/java/siirtfistik/veri/sqlite/SqliteOdemeKayitlari.java', 'o.netOdeme().kurus())', 'o.odemeBrutu().kurus())'),
 ('Veri: fiş tutarı yanlış sütundan', 'veri/src/main/java/siirtfistik/veri/sqlite/SqliteFisFiyatiKayitlari.java', 'Para.kurustan(rs.getLong("tutar_kurus"))', 'Para.kurustan(rs.getLong("birim_fiyat_kurus_kg"))'),
 ('Veri: avanslar tarihe göre sıralanmaz', 'veri/src/main/java/siirtfistik/veri/sqlite/SqliteAvansKayitlari.java', 'WHERE uretici_id = ? ORDER BY verilis_tarihi, id"', 'WHERE uretici_id = ? ORDER BY id"'),
 ('Veri: yabancı anahtar denetimi kapalı', 'veri/src/main/java/siirtfistik/veri/sqlite/SqliteVeritabani.java', 'ayar.enforceForeignKeys(true);', 'ayar.enforceForeignKeys(false);'),
 ('Şema: bir fiş iki ödemeye girebilir', 'veri/src/main/resources/siirtfistik/veri/sema.sql', '    fis_id   INTEGER NOT NULL UNIQUE REFERENCES kantar_fisi (id),', '    fis_id   INTEGER NOT NULL REFERENCES kantar_fisi (id),'),
 ('Şema: bir fişe iki analiz', 'veri/src/main/resources/siirtfistik/veri/sema.sql', '    fis_id                       INTEGER NOT NULL UNIQUE REFERENCES kantar_fisi (id),', '    fis_id                       INTEGER NOT NULL REFERENCES kantar_fisi (id),'),
 ('Şema: bir fişe iki fiyat', 'veri/src/main/resources/siirtfistik/veri/sema.sql', '    fis_id               INTEGER NOT NULL UNIQUE REFERENCES kantar_fisi (id),', '    fis_id               INTEGER NOT NULL REFERENCES kantar_fisi (id),'),
 ('Şema: bir fişe iki depo girişi', 'veri/src/main/resources/siirtfistik/veri/sema.sql', '    fis_id             INTEGER NOT NULL UNIQUE REFERENCES kantar_fisi (id),', '    fis_id             INTEGER NOT NULL REFERENCES kantar_fisi (id),'),
 ('Şema: aynı kimlik no iki üretici', 'veri/src/main/resources/siirtfistik/veri/sema.sql', '    kimlik_no   TEXT NOT NULL UNIQUE,', '    kimlik_no   TEXT NOT NULL,'),
]


# Bilinçli olarak testsiz bırakılan davranışlar: yakalanmaması beklenir, sayılmaz.
# Bir test eklemek belgede olmayan bir sözü sessizce vermek olurdu (Hyrum).
BILINCLI = {
    54: "ödeme listesinin sırası API Sözleşmesi'nde söz verilmedi (MIMARI §10.2, Hyrum)",
}

# Kara kutu kipinde dışarıdan GÖRÜLEMEYEN bozmalar: davranış HTTP'den aynı
# kalır, çünkü başka bir katman aynı kuralı ayrıca korur (derinlemesine
# savunma) ya da durum dışarıdan üretilemez. Bunları iç testler yakalar
# (tam taramada hepsi YAKALANDI); kara kutu sayısına katılmaz.
GORULEMEZ = {
    16: "aynı türde çakışan oran girişte reddedilir (KesintiParametresiGirisi)",
    22: "kalanı 0 olan avans hesaplayıcıya hiç gelmez (AvansDurumu süzer)",
    23: "eksi kalanlı avans hiçbir akışla oluşamaz",
    28: "kayıtlar fiyatları zaten o günle getirir (gununFiyatlari)",
    29: "iş akışı fişin kendi analizini verir",
    30: "kalanı 0 olan avans hesaplayıcıda da 0 mahsup üretmez",
    35: "API'de pasif sınıf yok, sınıf pasifleştirilemez",
    37: "API'de pasif sınıf yok, sınıf pasifleştirilemez",
    45: "kısıt ihlali yalnızca eşzamanlı yazmada oluşur (tek kullanıcı, S32)",
    55: "yarıda kalan işlem HTTP'den tetiklenemez",
    59: "ödeme hesabı avansları ayrıca tarihe göre sıralar",
    60: "iş akışları olmayan üreticiyi/fişi önceden reddeder",
    61: "iş akışı ödenmiş fişi ödemeye almaz",
    62: "iş akışı ikinci analizi reddeder",
    63: "iş akışı ikinci fiyatlandırmayı reddeder",
    64: "depo girişi analizle birlikte bir kez yazılır",
    65: "iş akışı aynı kimlik noyu reddeder",
}

# Bozulan modülün testleri ve ona bağlı modüllerinki çalışır.
MODULLER = {"cekirdek": "cekirdek", "veri": "veri,api", "api": "api"}

# Kara kutu kipi: bütün modüller tek reaktörde derlenir (bozulmuş kod dahil),
# yalnızca HTTP üzerinden sınayan test sınıfları çalışır.
KARA_KUTU = ["-pl", "cekirdek,veri,api", "test", "-Dtest=KaraKutuKabulTest,KaraKutuSinirTest,ZamanaBagliKabulTest",
             "-Dsurefire.failIfNoSpecifiedTests=false"]


def komut(dosya, kara_kutu):
    if kara_kutu:
        return [MVNW, "-B", "-o", "-q", *KARA_KUTU]
    return [MVNW, "-B", "-o", "-q", "-pl", MODULLER[dosya.split("/")[0]], "test"]


def hazirla():
    """api ve veri testleri cekirdek/veri'yi yerel depodan (~/.m2) alır: önce güncel hâli kurulur."""
    p = subprocess.run([MVNW, "-B", "-o", "-q", "install", "-DskipTests"], cwd=KOK, capture_output=True,
                       text=True, encoding="utf-8", errors="replace", shell=(os.name == "nt"))
    if p.returncode != 0:
        sys.exit("Hazırlık (install) başarısız:\n" + (p.stdout + p.stderr)[-800:])


def dis_paket(yol, asil, bozuk):
    """Bozulmuş kodu jar'a derler, dosyayı geri yükler, sunucuyu açıp dogrulama/ paketini çalıştırır."""
    io.open(yol, "w", encoding="utf-8", newline="").write(bozuk)
    try:
        p = subprocess.run([MVNW, "-B", "-o", "-q", "install", "-DskipTests"], cwd=KOK, capture_output=True,
                           text=True, encoding="utf-8", errors="replace", shell=(os.name == "nt"))
    finally:
        io.open(yol, "w", encoding="utf-8", newline="").write(asil)
    if p.returncode != 0:
        return p
    return subprocess.run(["node", os.path.join("araclar", "dogrula.mjs")], cwd=KOK, capture_output=True,
                          text=True, encoding="utf-8", errors="replace",
                          env={**os.environ, "DOGRULAMA_PORT": "8097"})


def calistir(secim):
    taban = "taban" in secim
    kara_kutu = "kara-kutu" in secim or "dis-paket" in secim
    dis = "dis-paket" in secim
    numaralar = {int(x) for x in secim if x.isdigit()}
    liste = [("TABAN (bozma yok)", "cekirdek/src/main/java/siirtfistik/cekirdek/degerler/Para.java", "RoundingMode.HALF_UP", "RoundingMode.HALF_UP")] if taban else M
    yakalanmayan = 0
    hazirla()
    for i, (ad, dosya, eski, yeni) in enumerate(liste):
        if numaralar and i not in numaralar:
            continue
        yol = os.path.join(KOK, *dosya.split("/"))
        asil = io.open(yol, encoding="utf-8", newline="").read()
        if asil.count(eski) < 1 or (not taban and asil.count(eski) != 1):
            print(f"{i:2} {ad}: EŞLEŞMEDİ", flush=True)
            continue
        if dis:
            p = dis_paket(yol, asil, asil.replace(eski, yeni, 1))
        else:
            io.open(yol, "w", encoding="utf-8", newline="").write(asil.replace(eski, yeni, 1))
            try:
                p = subprocess.run(komut(dosya, kara_kutu), cwd=KOK,
                                   capture_output=True, text=True, encoding="utf-8", errors="replace",
                                   shell=(os.name == "nt"))
            finally:
                io.open(yol, "w", encoding="utf-8", newline="").write(asil)
        cikti = p.stdout + p.stderr
        if p.returncode != 0 and "COMPILATION ERROR" in cikti:
            durum = "DERLENMEDİ (bozma geçersiz; listeyi düzeltin)"
        elif p.returncode == 0 and kara_kutu and i in GORULEMEZ:
            durum = "dışarıdan görülemez — " + GORULEMEZ[i]
        elif p.returncode == 0 and not taban and i in BILINCLI:
            durum = "yakalanmadı — BİLİNÇLİ: " + BILINCLI[i]
        elif p.returncode == 0:
            durum = "testler geçti" if taban else "YAKALANMADI"
            yakalanmayan += 0 if taban else 1
        elif dis:
            kirik = [s[2:].split(" (")[0] for s in cikti.splitlines()
                     if s.startswith("✖ ") and "failing tests" not in s]
            kirik = list(dict.fromkeys(kirik))
            # Bozuk sürüm hiç açılamıyorsa her dış test de kırılır: yakalanmış sayılır.
            durum = ("YAKALANDI (" + "; ".join(k[:60] for k in kirik[:2]) + ")") if kirik \
                else "YAKALANDI (sunucu açılamadı)" if "acilmadi" in cikti \
                else "ÇALIŞMADI: " + cikti.strip()[-200:]
        elif "Tests run" not in cikti and "[ERROR]" not in cikti:
            durum = "ÇALIŞMADI: " + cikti.strip()[-200:]
        else:
            kirik = sorted({s.split("[ERROR]   ")[1].split(":")[0] for s in cikti.splitlines()
                            if s.startswith("[ERROR]   ") and "Test." in s})
            durum = "YAKALANDI (" + ", ".join(kirik[:3]) + ")"
        print(f"{i:2} {ad}: {durum}", flush=True)
    if dis:
        hazirla()   # jar'lar bozulmamış koda döner
    if not taban:
        ek = " (yalnız bağımsız doğrulama paketiyle)" if dis else " (yalnız kara kutu testleriyle)" if kara_kutu else ""
        print(f"Yakalanmayan: {yakalanmayan}" + ek)
    return yakalanmayan


if __name__ == "__main__":
    sys.exit(1 if calistir(sys.argv[1:]) else 0)
