package siirtfistik.cekirdek.hesaplayicilar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.Avans;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.Odeme;
import siirtfistik.cekirdek.model.Odeme.AvansMahsubu;
import siirtfistik.cekirdek.model.Odeme.KesintiSatiri;

/**
 * Raporlar (Gİ-21; K41). Örnekler müşteriden değil — VARSAYIM örneği (S13);
 * rakamlar elle hesaplandı.
 */
class RaporHesaplayicilariTest {

    private static final LocalDate MART_1 = LocalDate.of(2026, 3, 1);
    private static final LocalDate MART_31 = LocalDate.of(2026, 3, 31);
    private static final Donem MART = new Donem(MART_1, MART_31);

    private static Para tl(String s) {
        return Para.tl(new BigDecimal(s));
    }

    private static Agirlik kg(String s) {
        return Agirlik.kg(new BigDecimal(s));
    }

    private static RaporTeslimati fis(long id, long uretici, LocalDate gun, String tartim, String kesin, String tutar) {
        return new RaporTeslimati(id, uretici, gun, FisDurumu.TARTILDI, kg(tartim), Optional.ofNullable(kesin).map(k -> "A"),
                Optional.ofNullable(kesin).map(RaporHesaplayicilariTest::kg), Optional.ofNullable(tutar).map(RaporHesaplayicilariTest::tl));
    }

    private static Odeme odeme(long id, long uretici, LocalDate gun, String brut, List<KesintiSatiri> k, List<AvansMahsubu> m,
            String net) {
        return new Odeme(id, uretici, gun, List.of(id), tl(brut), k, m, tl(net));
    }

    private static KesintiSatiri kesinti(String tur, String oran, String tutar) {
        return new KesintiSatiri(tur, Oran.yuzde(new BigDecimal(oran)), tl(tutar));
    }

    @Test
    void donem_baslangicBitistenSonraOlamaz_ucGunlerDahil() {
        assertEquals(IsKuraliKodu.RAPOR_TARIHLERI_GECERSIZ,
                assertThrows(IsKuraliIhlali.class, () -> new Donem(MART_31, MART_1)).kod());
        assertEquals(true, MART.icerir(MART_1));
        assertEquals(true, MART.icerir(MART_31));
        assertEquals(false, MART.icerir(MART_31.plusDays(1)));
        assertEquals(false, MART.icerir(MART_1.minusDays(1)));
        assertEquals(true, new Donem(MART_1, MART_1).icerir(MART_1));
    }

    @Test
    void alimToplami_olmayanDegerSifirSayilmaz_ayriSayilir() {
        AlimToplami t = AlimToplami.topla(List.of(
                fis(1, 1, MART_1, "100.500", "90.250", "2000.10"),
                fis(2, 1, MART_1, "50", "45.001", null),
                fis(3, 1, MART_1, "10.001", null, null)));

        assertEquals(new AlimToplami(3, kg("160.501"), 2, kg("135.251"), 1, tl("2000.10")), t);
    }

    @Test
    void gunlukAlim_teslimGununeGore_donemDisiGirmez_bosGunYok() {
        GunlukAlimOzeti o = GunlukAlimHesaplayici.hesapla(MART, List.of(
                fis(1, 1, MART_1, "100", "90", "1000"),
                fis(2, 2, MART_1, "200", null, null),
                fis(3, 1, LocalDate.of(2026, 3, 15), "50", "45", "500.50"),
                fis(4, 1, MART_31.plusDays(1), "999", "999", "9999"),
                fis(5, 1, MART_1.minusDays(1), "999", "999", "9999")));

        assertEquals(2, o.gunler().size());
        assertEquals(MART_1, o.gunler().get(0).gun());
        assertEquals(new AlimToplami(2, kg("300"), 1, kg("90"), 1, tl("1000")), o.gunler().get(0).toplam());
        assertEquals(new AlimToplami(3, kg("350"), 2, kg("135"), 2, tl("1500.50")), o.toplam());
    }

    @Test
    void kesintiOzeti_turBasinaToplam_odemeGununeGore_harfFarkiBirlesir() {
        KesintiOzeti o = KesintiOzetiHesaplayici.hesapla(MART, List.of(
                odeme(1, 1, MART_1, "20.50", List.of(kesinti("Stopaj", "2", "0.41"), kesinti("Borsa", "0.20", "0.04")),
                        List.of(), "20.05"),
                odeme(2, 2, MART_31, "100.00", List.of(kesinti("STOPAJ ", "2", "2.00")), List.of(), "98.00"),
                odeme(3, 1, MART_31.plusDays(1), "500.00", List.of(kesinti("Stopaj", "2", "10.00")), List.of(), "490.00")));

        assertEquals(2, o.odemeSayisi());
        assertEquals(tl("120.50"), o.odemeBrutuToplami());
        assertEquals(List.of(new KesintiOzeti.Tur("Stopaj", tl("2.41"), 2), new KesintiOzeti.Tur("Borsa", tl("0.04"), 1)),
                o.turler());
        assertEquals(tl("2.45"), o.kesintiToplami());
    }

    @Test
    void ureticiDokumu_donemdekiKayitlar_toplamlar_sirali() {
        UreticiDokumu d = UreticiDokumuHesaplayici.hesapla(1, MART,
                List.of(fis(2, 1, LocalDate.of(2026, 3, 20), "50", "45", "450"), fis(1, 1, MART_1, "100", "90", "900"),
                        fis(3, 1, LocalDate.of(2026, 2, 28), "7", "7", "70")),
                List.of(new Avans(1, 1, LocalDate.of(2026, 2, 1), tl("100")), new Avans(2, 1, MART_1, tl("300"))),
                List.of(odeme(1, 1, MART_31, "1350", List.of(kesinti("Stopaj", "2", "27")),
                        List.of(new AvansMahsubu(1, tl("100")), new AvansMahsubu(2, tl("300"))), "923")));

        assertEquals(List.of(1L, 2L), d.teslimatlar().stream().map(RaporTeslimati::fisId).toList());
        assertEquals(new AlimToplami(2, kg("150"), 2, kg("135"), 2, tl("1350")), d.teslimatToplami());
        assertEquals(1, d.avanslar().size());
        assertEquals(tl("300"), d.avansToplami());
        assertEquals(tl("1350"), d.odemeBrutuToplami());
        assertEquals(tl("27"), d.kesintiToplami());
        assertEquals(tl("400"), d.mahsupToplami());
        assertEquals(tl("923"), d.netOdemeToplami());
        assertEquals(tl("400"), d.odemeler().get(0).mahsupToplami());
        assertEquals(d.netOdemeToplami(), d.odemeBrutuToplami().cikar(d.kesintiToplami()).cikar(d.mahsupToplami()));
    }

    @Test
    void ureticiDokumu_baskaUreticininKaydiReddedilir() {
        assertThrows(IllegalArgumentException.class, () -> UreticiDokumuHesaplayici.hesapla(1, MART,
                List.of(fis(1, 2, MART_1, "1", null, null)), List.of(), List.of()));
    }
}
