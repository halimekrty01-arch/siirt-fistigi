"""Kural bozma taraması (savunma: "testleriniz hatalı bir sürümü yakalar mı?").

Her satır bir iş kuralını bilerek bozar (cekirdek kaynak kodunda tek bir
metni değiştirir), cekirdek testlerini çalıştırır ve dosyayı HER DURUMDA geri
yükler. Sonuç:
  YAKALANDI     -> en az bir test kırıldı (iyi)
  YAKALANMADI   -> bütün testler geçti: test boşluğu ya da eşdeğer bozma
  EŞLEŞMEDİ     -> aranan metin kodda yok (kod değişmiş; listeyi güncelleyin)

Kullanım (proje kökünde; JAVA_HOME tanımlı olmalı):
  python araclar/kural_bozma_taramasi.py          # hepsi (~10 dk)
  python araclar/kural_bozma_taramasi.py 6 22 30  # yalnız bu numaralar
  python araclar/kural_bozma_taramasi.py taban    # hiçbir şey bozmadan: testler geçmeli

Önce `taban` çalıştırın: testler temiz kodda geçmiyorsa sonuçlar anlamsızdır.
Sonuçlar ve bulunan boşluklar: docs/SAVUNMA_REHBERI.md, "Kural bozma taraması".
"""
import io, os, subprocess, sys

sys.stdout.reconfigure(encoding="utf-8")
KOK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
C = os.path.join("cekirdek", "src", "main", "java", "siirtfistik", "cekirdek")
MVNW = os.path.join(KOK, "mvnw.cmd" if os.name == "nt" else "mvnw")

M = [
 ('Para yarım kuruş: HALF_UP→HALF_EVEN', 'degerler/Para.java', 'YUVARLAMA_KURALI = RoundingMode.HALF_UP', 'YUVARLAMA_KURALI = RoundingMode.HALF_EVEN'),
 ('Ağırlık yarım gram: HALF_UP→HALF_EVEN', 'degerler/Agirlik.java', 'YUVARLAMA_KURALI = RoundingMode.HALF_UP', 'YUVARLAMA_KURALI = RoundingMode.HALF_EVEN'),
 ('Oran %100 reddedilir', 'degerler/Oran.java', 'yuzde.compareTo(EN_COK) > 0', 'yuzde.compareTo(EN_COK) >= 0'),
 ('IBAN mod-97 denetimi yok', 'degerler/Iban.java', '!new BigInteger(sayi.toString()).mod(DOKSAN_YEDI).equals(BigInteger.ONE)', 'false'),
 ('TC 11. hane denetimi yok', 'degerler/TcKimlikNo.java', 'd[9] == onuncu && d[10] == toplam % 10', 'd[9] == onuncu'),
 ('TC 10. hane denetimi yok', 'degerler/TcKimlikNo.java', 'd[9] == onuncu && d[10] == toplam % 10', 'd[10] == toplam % 10'),
 ('TC 0 ile başlayabilir', 'degerler/TcKimlikNo.java', " || s.charAt(0) == '0'", ''),
 ('Telefon cep (5) şartı yok', 'degerler/Telefon.java', 's.matches("5\\\\d{9}")', 's.matches("\\\\d{10}")'),
 ('Dönem bitiş günü hariç', 'hesaplayicilar/Donem.java', '!gun.isBefore(baslangic) && !gun.isAfter(bitis)', '!gun.isBefore(baslangic) && gun.isBefore(bitis)'),
 ('Dönem başlangıç günü hariç', 'hesaplayicilar/Donem.java', '!gun.isBefore(baslangic) && !gun.isAfter(bitis)', 'gun.isAfter(baslangic) && !gun.isAfter(bitis)'),
 ('Dönem ters tarih kabul', 'hesaplayicilar/Donem.java', 'if (baslangic.isAfter(bitis))', 'if (false)'),
 ('Kesinti bitiş günü hariç', 'hesaplayicilar/KesintiHesaplayici.java', 'p.bitis().map(b -> !gun.isAfter(b))', 'p.bitis().map(b -> gun.isBefore(b))'),
 ('Kesinti başlangıç günü hariç', 'hesaplayicilar/KesintiHesaplayici.java', 'return !gun.isBefore(p.baslangic()) &&', 'return gun.isAfter(p.baslangic()) &&'),
 ('Süresiz kesinti geçersiz', 'hesaplayicilar/KesintiHesaplayici.java', '.orElse(true);', '.orElse(false);'),
 ('Kesinti = brüt reddedilir', 'hesaplayicilar/KesintiHesaplayici.java', 'if (toplam.buyuktur(odemeBrutu))', 'if (toplam.buyukVeyaEsittir(odemeBrutu))'),
 ('Kesinti brütü aşabilir', 'hesaplayicilar/KesintiHesaplayici.java', 'if (toplam.buyuktur(odemeBrutu))', 'if (false)'),
 ('Aynı tür iki oran sessizce', 'hesaplayicilar/KesintiHesaplayici.java', 'if (gorulenTurler.contains(p.tur()))', 'if (false)'),
 ('Net 0 kg kabul (kalite)', 'hesaplayicilar/NetAgirlikHesaplayici.java', 'if (net.kucukVeyaEsittir(Agirlik.SIFIR))', 'if (net.kucuktur(Agirlik.SIFIR))'),
 ('Brüt 0 kabul', 'hesaplayicilar/NetAgirlikHesaplayici.java', 'if (brut.kucukVeyaEsittir(Agirlik.SIFIR))', 'if (brut.kucuktur(Agirlik.SIFIR))'),
 ('Dara 0 reddedilir', 'hesaplayicilar/NetAgirlikHesaplayici.java', 'if (dara.kucuktur(Agirlik.SIFIR))', 'if (dara.kucukVeyaEsittir(Agirlik.SIFIR))'),
 ('Dara = brüt kabul', 'hesaplayicilar/NetAgirlikHesaplayici.java', 'if (dara.buyukVeyaEsittir(brut))', 'if (dara.buyuktur(brut))'),
 ('Mahsup alacağı aşabilir (net eksi)', 'hesaplayicilar/OdemeHesaplayici.java', 'Para mahsup = a.kalan().kucuktur(kalanAlacak) ? a.kalan() : kalanAlacak;', 'Para mahsup = a.kalan();'),
 ('Sıfır mahsup satırı yazılır', 'hesaplayicilar/OdemeHesaplayici.java', 'if (mahsup.buyuktur(Para.SIFIR))', 'if (mahsup.buyukVeyaEsittir(Para.SIFIR))'),
 ('Eksi kalanlı avans sessizce', 'hesaplayicilar/OdemeHesaplayici.java', 'if (a.kalan().kucuktur(Para.SIFIR))', 'if (false)'),
 ('Stok: tarihteki giriş hariç', 'hesaplayicilar/StokHesaplayici.java', 'filter(g -> !g.tarih().isAfter(tarih))', 'filter(g -> g.tarih().isBefore(tarih))'),
 ('Stok: tarih süzgeci yok', 'hesaplayicilar/StokHesaplayici.java', 'filter(g -> !g.tarih().isAfter(tarih))', 'filter(g -> true)'),
 ('Kantarda bekleyen: tarih süzgeci yok', 'hesaplayicilar/StokHesaplayici.java', '.filter(f -> !f.tartimZamani().toLocalDate().isAfter(tarih))', '.filter(f -> true)'),
 ('Fiyat: sınıf eşleşmesi yok', 'kurallar/FiyatBelirlemeKurali.java', 'f.tarih().equals(gun) && f.kaliteSinifiKodu().equals(analiz.kaliteSinifiKodu())', 'f.tarih().equals(gun)'),
 ('Fiyat: gün eşleşmesi yok', 'kurallar/FiyatBelirlemeKurali.java', 'f.tarih().equals(gun) && f.kaliteSinifiKodu().equals(analiz.kaliteSinifiKodu())', 'f.kaliteSinifiKodu().equals(analiz.kaliteSinifiKodu())'),
 ('Fiyat: analiz başka fişin', 'kurallar/FiyatBelirlemeKurali.java', 'if (analiz.fisId() != fis.id())', 'if (false)'),
 ('Açık avans: kalanı 0 olan da listede', 'isakislari/AvansDurumu.java', '.filter(a -> a.kalan().buyuktur(Para.SIFIR))', '.filter(a -> a.kalan().buyukVeyaEsittir(Para.SIFIR))'),
 ('Avans 0 TL kabul', 'isakislari/AvansKaydi.java', 'if (!girdi.tutar().buyuktur(Para.SIFIR))', 'if (girdi.tutar().kucuktur(Para.SIFIR))'),
 ('Avans bugünkü tarih reddedilir', 'isakislari/AvansKaydi.java', 'if (girdi.verilisTarihi().isAfter(bugun))', 'if (!girdi.verilisTarihi().isBefore(bugun))'),
 ('Avans gelecek tarih kabul', 'isakislari/AvansKaydi.java', 'if (girdi.verilisTarihi().isAfter(bugun))', 'if (false)'),
 ('Fiyatlandırma durum denetimi yok', 'isakislari/FisFiyatlandirma.java', 'if (fis.durum() != FisDurumu.KALITE_BELIRLENDI)', 'if (false)'),
 ('Fiyat girişi pasif sınıfa', 'isakislari/FiyatGirisi.java', 'siniflar.bul(kod).filter(s -> s.aktif()).isEmpty()', 'siniflar.bul(kod).isEmpty()'),
 ('Kalite durum denetimi yok', 'isakislari/KaliteSiniflandirma.java', 'if (fis.durum() != FisDurumu.KALITE_BEKLIYOR)', 'if (false)'),
 ('Kalite pasif sınıfa', 'isakislari/KaliteSiniflandirma.java', 'siniflar.bul(kod).filter(s -> s.aktif()).isEmpty()', 'siniflar.bul(kod).isEmpty()'),
 ('Bugünkü tartım sayısı: gün süzgeci yok', 'isakislari/KantarTartimi.java', '.filter(f -> f.tartimZamani().toLocalDate().equals(gun))', '.filter(f -> true)'),
 ('Kesinti bitiş = başlangıç reddedilir', 'isakislari/KesintiParametresiGirisi.java', 'bitis.get().isBefore(baslangic)', '!bitis.get().isAfter(baslangic)'),
 ('Kesinti türü büyük/küçük harf duyarlı', 'isakislari/KesintiParametresiGirisi.java', 'return a.strip().toLowerCase(TURKCE).equals(b.strip().toLowerCase(TURKCE));', 'return a.strip().equals(b.strip());'),
 ('Kesinti aralıkları uç günde çakışmaz', 'isakislari/KesintiParametresiGirisi.java', 'return !b1.isAfter(son2) && !b2.isAfter(son1);', 'return b1.isBefore(son2) && b2.isBefore(son1);'),
 ('Ödeme: ödenmiş fiş tekrar girer', 'isakislari/UreticiOdemesi.java', '.filter(f -> f.durum() == FisDurumu.FIYATLANDI)', '.filter(f -> !f.durum().fiyatBekliyor())'),
]


def calistir(secim):
    taban = "taban" in secim
    numaralar = {int(x) for x in secim if x.isdigit()}
    liste = [("TABAN (bozma yok)", "degerler/Para.java", "RoundingMode.HALF_UP", "RoundingMode.HALF_UP")] if taban else M
    yakalanmayan = 0
    for i, (ad, dosya, eski, yeni) in enumerate(liste):
        if numaralar and i not in numaralar:
            continue
        yol = os.path.join(KOK, C, *dosya.split("/"))
        asil = io.open(yol, encoding="utf-8", newline="").read()
        if asil.count(eski) < 1 or (not taban and asil.count(eski) != 1):
            print(f"{i:2} {ad}: EŞLEŞMEDİ", flush=True)
            continue
        io.open(yol, "w", encoding="utf-8", newline="").write(asil.replace(eski, yeni, 1))
        try:
            p = subprocess.run([MVNW, "-B", "-o", "-q", "-pl", "cekirdek", "test"], cwd=KOK,
                               capture_output=True, text=True, encoding="utf-8", errors="replace",
                               shell=(os.name == "nt"))
        finally:
            io.open(yol, "w", encoding="utf-8", newline="").write(asil)
        cikti = p.stdout + p.stderr
        if p.returncode == 0:
            durum = "testler geçti" if taban else "YAKALANMADI"
            yakalanmayan += 0 if taban else 1
        elif "Tests run" not in cikti and "[ERROR]" not in cikti:
            durum = "ÇALIŞMADI: " + cikti.strip()[-200:]
        else:
            kirik = sorted({s.split("[ERROR]   ")[1].split(":")[0] for s in cikti.splitlines()
                            if s.startswith("[ERROR]   ") and "Test." in s})
            durum = "YAKALANDI (" + ", ".join(kirik[:3]) + ")"
        print(f"{i:2} {ad}: {durum}", flush=True)
    if not taban:
        print(f"Yakalanmayan: {yakalanmayan}")
    return yakalanmayan


if __name__ == "__main__":
    sys.exit(1 if calistir(sys.argv[1:]) else 0)
