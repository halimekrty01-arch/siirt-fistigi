package siirtfistik.veri;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.BirimFiyat;
import siirtfistik.cekirdek.degerler.Iban;
import siirtfistik.cekirdek.degerler.KimlikNo;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.degerler.Telefon;
import siirtfistik.cekirdek.model.Avans;
import siirtfistik.cekirdek.model.DepoGirisi;
import siirtfistik.cekirdek.model.DurumKaydi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.FisFiyati;
import siirtfistik.cekirdek.model.GunlukFiyat;
import siirtfistik.cekirdek.model.KaliteAnalizi;
import siirtfistik.cekirdek.model.KaliteSinifi;
import siirtfistik.cekirdek.model.KantarFisi;
import siirtfistik.cekirdek.model.KayitTuru;
import siirtfistik.cekirdek.model.KesintiParametresi;
import siirtfistik.cekirdek.model.Odeme;
import siirtfistik.cekirdek.model.Uretici;
import siirtfistik.veri.sqlite.SqliteVeritabani;

/**
 * Kayıt sınıflarının sözleşmesi (K43): {@code I...Kayitlari} arayüzlerinin
 * söz verdiği davranış (sıralama, tekillik, güncelleme). V2'de aynı testler
 * eski bellek sınıflarında da geçti; SQLite'a geçiş davranışı değiştirmedi.
 * Bellek sınıfları V3'te kaldırıldı; parametre yapısı yeni bir uygulama
 * eklenirse aynı testlerden geçsin diye duruyor. Değerler yazılıp okununca
 * birebir aynı dönmeli (kuruş, gram, baz puan, nanosaniye dahil).
 */
class KayitlarSozlesmeTest {

    static Stream<KayitOrtami> ortamlar() {
        return Stream.of(KayitOrtami.sqlite());
    }

    private static final LocalDateTime ZAMAN = LocalDateTime.of(2026, 12, 18, 10, 15, 30, 123_456_789);
    private static final LocalDate GUN = LocalDate.of(2026, 12, 18);

    private static BigDecimal s(String m) {
        return new BigDecimal(m);
    }

    private static Uretici ahmet(long id) {
        return new Uretici(id, "Ahmet Yılmaz", KimlikNo.ayristir("10000000146"), KayitTuru.URETICI,
                Optional.of(Telefon.ayristir("0532 000 00 01")), Optional.of("Kurtalan"),
                Optional.of(Iban.ayristir("TR469999900000000000001001")));
    }

    private static Uretici mehmet(long id) {
        return new Uretici(id, "Mehmet Demir", KimlikNo.ayristir("10000000382"), KayitTuru.ORTAK, Optional.empty(),
                Optional.empty(), Optional.empty());
    }

    private static KantarFisi fis(long id, long uretici, FisDurumu... durumlar) {
        List<DurumKaydi> gecmis = Stream.of(durumlar).map(d -> new DurumKaydi(d, ZAMAN.plusMinutes(d.ordinal()))).toList();
        return new KantarFisi(id, uretici, ZAMAN, id == 1 ? Optional.of("56 ABC 123") : Optional.empty(),
                Agirlik.kg(s("1250.500")), Agirlik.kg(s("15.933")), Agirlik.kg(s("1234.567")), gecmis);
    }

    /** Yabancı anahtarlar için: 2 üretici, 2 sınıf, 3 fiş. */
    private static void hazirla(KayitOrtami o) {
        o.ureticiler().ekle(ahmet(o.ureticiler().yeniId()));
        o.ureticiler().ekle(mehmet(o.ureticiler().yeniId()));
        o.siniflar().ekle(new KaliteSinifi("ZAFER", "Zafer", true));
        o.siniflar().ekle(new KaliteSinifi("ANA", "Ana", false));
        o.fisler().ekle(fis(o.fisler().yeniId(), 1, FisDurumu.TARTILDI));
        o.fisler().ekle(fis(o.fisler().yeniId(), 2, FisDurumu.TARTILDI));
        o.fisler().ekle(fis(o.fisler().yeniId(), 1, FisDurumu.TARTILDI));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ortamlar")
    void uretici_bosAlanlarDahilKayipsiz_kimlikNoIleBulunur_sirali(KayitOrtami o) {
        assertEquals(1, o.ureticiler().yeniId());
        o.ureticiler().ekle(ahmet(1));
        assertEquals(2, o.ureticiler().yeniId());
        o.ureticiler().ekle(mehmet(2));

        assertEquals(Optional.of(ahmet(1)), o.ureticiler().bul(1));
        assertEquals(Optional.of(mehmet(2)), o.ureticiler().kimlikNoIleBul(KimlikNo.ayristir("10000000382")));
        assertEquals(Optional.empty(), o.ureticiler().bul(9));
        assertEquals(List.of(ahmet(1), mehmet(2)), o.ureticiler().hepsi());

        Uretici degisen = new Uretici(1, "Ahmet Kaya", ahmet(1).kimlikNo(), KayitTuru.TUCCAR, Optional.empty(),
                Optional.of("Baykan"), Optional.empty());
        o.ureticiler().guncelle(degisen);
        assertEquals(Optional.of(degisen), o.ureticiler().bul(1));
        assertEquals(List.of(degisen, mehmet(2)), o.ureticiler().hepsi());
        assertThrows(IllegalArgumentException.class, () -> o.ureticiler().guncelle(mehmet(9)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ortamlar")
    void fis_durumGecmisiVeZamanKayipsiz_guncellenir_ureticiyeGoreSuzulur(KayitOrtami o) {
        hazirla(o);
        KantarFisi ilerlemis = fis(1, 1, FisDurumu.TARTILDI, FisDurumu.KALITE_BELIRLENDI, FisDurumu.FIYATLANDI);
        o.fisler().guncelle(ilerlemis);

        assertEquals(Optional.of(ilerlemis), o.fisler().bul(1));
        assertEquals(FisDurumu.FIYATLANDI, o.fisler().bul(1).orElseThrow().durum());
        assertEquals(Optional.of(fis(2, 2, FisDurumu.TARTILDI)), o.fisler().bul(2));
        assertEquals(List.of(1L, 3L), o.fisler().ureticininFisleri(1).stream().map(KantarFisi::id).toList());
        assertEquals(List.of(1L, 2L, 3L), o.fisler().hepsi().stream().map(KantarFisi::id).toList());
        assertThrows(IllegalArgumentException.class, () -> o.fisler().guncelle(fis(9, 1, FisDurumu.TARTILDI)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ortamlar")
    void kaliteSinifi_eklenmeSirasi_pasifKorunur_ayniKodReddedilir(KayitOrtami o) {
        hazirla(o);
        assertEquals(List.of("ZAFER", "ANA"), o.siniflar().hepsi().stream().map(KaliteSinifi::kod).toList());
        assertEquals(Optional.of(new KaliteSinifi("ANA", "Ana", false)), o.siniflar().bul("ANA"));
        assertThrows(RuntimeException.class, () -> o.siniflar().ekle(new KaliteSinifi("ANA", "Başka", true)));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ortamlar")
    void kaliteAnalizi_girisSirasi_fisBasinaBir(KayitOrtami o) {
        hazirla(o);
        KaliteAnalizi ucuncu = new KaliteAnalizi(3, ZAMAN, "ZAFER", Oran.yuzde(s("12.50")), Oran.yuzde(s("0.25")),
                Agirlik.kg(s("10.001")), Agirlik.kg(s("2")), Agirlik.kg(s("1222.566")));
        KaliteAnalizi ilk = new KaliteAnalizi(1, ZAMAN, "ANA", Oran.yuzde(s("0")), Oran.yuzde(s("100")),
                Agirlik.SIFIR, Agirlik.SIFIR, Agirlik.kg(s("1234.567")));
        o.analizler().ekle(ucuncu);
        o.analizler().ekle(ilk);

        assertEquals(List.of(ucuncu, ilk), o.analizler().hepsi());
        assertEquals(Optional.of(ucuncu), o.analizler().fisinAnalizi(3));
        assertEquals(Optional.empty(), o.analizler().fisinAnalizi(2));
        assertThrows(RuntimeException.class, () -> o.analizler().ekle(ilk));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ortamlar")
    void gunlukFiyat_tariheSonraGiriseGoreSirali_gunVeSinifBasinaBir(KayitOrtami o) {
        hazirla(o);
        GunlukFiyat yarin = new GunlukFiyat(GUN.plusDays(1), "ZAFER", BirimFiyat.tlKg(s("290.00")));
        GunlukFiyat bugunAna = new GunlukFiyat(GUN, "ANA", BirimFiyat.tlKg(s("250.10")));
        GunlukFiyat bugunZafer = new GunlukFiyat(GUN, "ZAFER", BirimFiyat.tlKg(s("285.50")));
        o.gunlukFiyatlar().ekle(yarin);
        o.gunlukFiyatlar().ekle(bugunAna);
        o.gunlukFiyatlar().ekle(bugunZafer);

        assertEquals(List.of(bugunAna, bugunZafer, yarin), o.gunlukFiyatlar().hepsi());
        assertEquals(List.of(bugunAna, bugunZafer), o.gunlukFiyatlar().gununFiyatlari(GUN));
        assertEquals(Optional.of(bugunZafer), o.gunlukFiyatlar().bul(GUN, "ZAFER"));
        assertEquals(Optional.empty(), o.gunlukFiyatlar().bul(GUN.minusDays(1), "ZAFER"));
        assertThrows(RuntimeException.class,
                () -> o.gunlukFiyatlar().ekle(new GunlukFiyat(GUN, "ANA", BirimFiyat.tlKg(s("1")))));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ortamlar")
    void fisFiyati_tutarAynenSaklanir_girisSirasi_fisBasinaBir(KayitOrtami o) {
        hazirla(o);
        FisFiyati ikinci = new FisFiyati(2, ZAMAN, GUN, "ZAFER", Agirlik.kg(s("736.077")), BirimFiyat.tlKg(s("285.50")),
                Para.tl(s("210149.98")));
        FisFiyati ilk = new FisFiyati(1, ZAMAN, GUN, "ANA", Agirlik.kg(s("1")), BirimFiyat.tlKg(s("0.01")), Para.tl(s("0.01")));
        o.fisFiyatlari().ekle(ikinci);
        o.fisFiyatlari().ekle(ilk);

        assertEquals(List.of(ikinci, ilk), o.fisFiyatlari().hepsi());
        assertEquals(Optional.of(ikinci), o.fisFiyatlari().fisinFiyati(2));
        assertThrows(RuntimeException.class, () -> o.fisFiyatlari().ekle(ilk));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ortamlar")
    void avans_ureticininkiVerilisTarihineGore_hepsiEklenmeSirasi(KayitOrtami o) {
        hazirla(o);
        Avans yeni = new Avans(o.avanslar().yeniId(), 1, GUN, Para.tl(s("4000")));
        Avans eski = new Avans(o.avanslar().yeniId(), 1, GUN.minusDays(40), Para.tl(s("2500.50")));
        Avans baska = new Avans(o.avanslar().yeniId(), 2, GUN.minusDays(90), Para.tl(s("1")));
        o.avanslar().ekle(yeni);
        o.avanslar().ekle(eski);
        o.avanslar().ekle(baska);

        assertEquals(List.of(eski, yeni), o.avanslar().ureticininAvanslari(1));
        assertEquals(List.of(yeni, eski, baska), o.avanslar().hepsi());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ortamlar")
    void kesintiParametresi_bitirilir_bitisKayipsiz(KayitOrtami o) {
        KesintiParametresi stopaj = new KesintiParametresi(o.kesintiler().yeniId(), "Gelir vergisi stopajı",
                Oran.yuzde(s("2")), GUN.minusDays(30), Optional.empty());
        KesintiParametresi borsa = new KesintiParametresi(o.kesintiler().yeniId(), "Borsa", Oran.yuzde(s("0.30")), GUN,
                Optional.empty());
        o.kesintiler().ekle(stopaj);
        o.kesintiler().ekle(borsa);
        KesintiParametresi bitmis = new KesintiParametresi(1, stopaj.tur(), stopaj.oran(), stopaj.baslangic(),
                Optional.of(GUN.minusDays(1)));
        o.kesintiler().guncelle(bitmis);

        assertEquals(Optional.of(bitmis), o.kesintiler().bul(1));
        assertEquals(List.of(bitmis, borsa), o.kesintiler().hepsi());
        assertThrows(IllegalArgumentException.class, () -> o.kesintiler().guncelle(new KesintiParametresi(9, "x",
                Oran.yuzde(s("1")), GUN, Optional.empty())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ortamlar")
    void odeme_listeAlanlariSirasiylaKayipsiz_ureticiyeGoreSuzulur(KayitOrtami o) {
        hazirla(o);
        Avans a1 = new Avans(o.avanslar().yeniId(), 1, GUN.minusDays(60), Para.tl(s("6000")));
        Avans a2 = new Avans(o.avanslar().yeniId(), 1, GUN.minusDays(20), Para.tl(s("4000")));
        o.avanslar().ekle(a1);
        o.avanslar().ekle(a2);
        Odeme ahmetin = new Odeme(o.odemeler().yeniId(), 1, GUN, List.of(3L, 1L), Para.tl(s("228147.99")),
                List.of(new Odeme.KesintiSatiri("Stopaj", Oran.yuzde(s("2")), Para.tl(s("4562.96"))),
                        new Odeme.KesintiSatiri("Borsa", Oran.yuzde(s("0.30")), Para.tl(s("684.44")))),
                List.of(new Odeme.AvansMahsubu(1, Para.tl(s("6000"))), new Odeme.AvansMahsubu(2, Para.tl(s("4000")))),
                Para.tl(s("212900.59")));
        Odeme mehmetin = new Odeme(o.odemeler().yeniId(), 2, GUN, List.of(2L), Para.tl(s("10")), List.of(), List.of(),
                Para.tl(s("10")));
        o.odemeler().ekle(ahmetin);
        o.odemeler().ekle(mehmetin);

        assertEquals(List.of(ahmetin, mehmetin), o.odemeler().hepsi());
        assertEquals(List.of(mehmetin), o.odemeler().ureticininOdemeleri(2));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ortamlar")
    void depoGirisi_fisinGirisiBulunur_eklenmeSirasi(KayitOrtami o) {
        hazirla(o);
        DepoGirisi g1 = new DepoGirisi(o.depoGirisleri().yeniId(), GUN.minusDays(3), 2, "ZAFER", Agirlik.kg(s("736.077")));
        DepoGirisi g2 = new DepoGirisi(o.depoGirisleri().yeniId(), GUN, 1, "ANA", Agirlik.kg(s("0.001")));
        o.depoGirisleri().ekle(g1);
        o.depoGirisleri().ekle(g2);

        assertEquals(Optional.of(g2), o.depoGirisleri().fisinGirisi(1));
        assertEquals(Optional.empty(), o.depoGirisleri().fisinGirisi(3));
        assertEquals(List.of(g1, g2), o.depoGirisleri().hepsi());
        // Fiş başına bir depo girişi (K40, depo_girisi.fis_id UNIQUE): aynı fişe ikinci giriş reddedilir.
        assertThrows(RuntimeException.class, () -> o.depoGirisleri().ekle(
                new DepoGirisi(o.depoGirisleri().yeniId(), GUN, 1, "ANA", Agirlik.kg(s("1")))));
        assertEquals(List.of(g1, g2), o.depoGirisleri().hepsi());
    }

    // ------------------------------------------------ yalnızca SQLite

    @Test
    void sqlite_odemeYariYoldaHataVerirse_hicbirParcasiKalmaz() {
        DataSource ds = SqliteVeritabani.bellek();
        KayitOrtami o = KayitOrtami.sqlite(ds);
        hazirla(o);
        Odeme olmayanFisli = new Odeme(o.odemeler().yeniId(), 1, GUN, List.of(1L, 99L), Para.tl(s("10")), List.of(),
                List.of(), Para.tl(s("10")));

        assertThrows(RuntimeException.class, () -> o.odemeler().ekle(olmayanFisli));
        JdbcClient jdbc = JdbcClient.create(ds);
        assertEquals(0, jdbc.sql("SELECT COUNT(*) FROM odeme").query(Long.class).single());
        assertEquals(0, jdbc.sql("SELECT COUNT(*) FROM odeme_fisi").query(Long.class).single());
    }

    @Test
    void sqlite_ayniFisIkiOdemeyeGiremez() {
        KayitOrtami o = KayitOrtami.sqlite();
        hazirla(o);
        o.odemeler().ekle(new Odeme(o.odemeler().yeniId(), 1, GUN, List.of(1L), Para.tl(s("1")), List.of(), List.of(),
                Para.tl(s("1"))));

        assertThrows(RuntimeException.class, () -> o.odemeler().ekle(new Odeme(o.odemeler().yeniId(), 1, GUN,
                List.of(1L), Para.tl(s("1")), List.of(), List.of(), Para.tl(s("1")))));
    }
}
