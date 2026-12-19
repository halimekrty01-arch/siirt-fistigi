package siirtfistik.cekirdek.hesaplayicilar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.model.KesintiParametresi;
import siirtfistik.cekirdek.model.Odeme.AvansMahsubu;
import siirtfistik.cekirdek.model.Odeme.KesintiSatiri;

/** K16 zinciri ve avans mahsubu (Gİ-15, Gİ-16; VARSAYIM S10). */
class OdemeHesaplayiciTest {

    private static final LocalDate GUN = LocalDate.of(2026, 9, 20);
    private static final LocalDate MART = LocalDate.of(2026, 3, 10);
    private static final LocalDate MAYIS = LocalDate.of(2026, 5, 15);

    private static Para tl(String s) {
        return Para.tl(new BigDecimal(s));
    }

    private static FisTutari fis(long id, String tl) {
        return new FisTutari(id, tl(tl));
    }

    @Test
    void kabulOrnegi_gi16_enEskiAvansOnce_netSifir_mayisAvansindan2000Kalir() {
        OdemeDokumu d = OdemeHesaplayici.hesapla(List.of(fis(1, "8000")), GUN, List.of(), List.of(
                new AcikAvans(2, MAYIS, tl("4000")), new AcikAvans(1, MART, tl("6000"))));

        assertEquals(List.of(new AvansMahsubu(1, tl("6000")), new AvansMahsubu(2, tl("2000"))), d.avansMahsuplari());
        assertEquals(tl("8000"), d.mahsupToplami());
        assertEquals(Para.SIFIR, d.netOdeme());
    }

    @Test
    void kabulOrnegi_gi15_zincir_satirlarToplamiNetOdemeyeKurusuKurusunaEsit() {
        KesintiParametresi stopaj = new KesintiParametresi(1, "Stopaj", Oran.yuzde(new BigDecimal("2")),
                GUN.minusYears(1), Optional.empty());
        OdemeDokumu d = OdemeHesaplayici.hesapla(List.of(fis(1, "10.25"), fis(2, "10.25")), GUN, List.of(stopaj),
                List.of(new AcikAvans(1, MART, tl("5.00"))));

        assertEquals(tl("20.50"), d.odemeBrutu());
        assertEquals(List.of(new KesintiSatiri("Stopaj", Oran.yuzde(new BigDecimal("2")), tl("0.41"))), d.kesintiler());
        assertEquals(tl("20.09"), d.netAlacak());
        assertEquals(tl("15.09"), d.netOdeme());
        assertEquals(d.netOdeme(), d.odemeBrutu().cikar(d.kesintiToplami()).cikar(d.mahsupToplami()));
    }

    @Test
    void avansAlacaktanKucukse_tamamiMahsup_kalanOdenir() {
        OdemeDokumu d = OdemeHesaplayici.hesapla(List.of(fis(1, "12000")), GUN, List.of(),
                List.of(new AcikAvans(1, MART, tl("6000")), new AcikAvans(2, MAYIS, tl("4000"))));

        assertEquals(tl("10000"), d.mahsupToplami());
        assertEquals(tl("2000"), d.netOdeme());
    }

    @Test
    void ayniGunAvanslar_kucukNumaraOnce() {
        OdemeDokumu d = OdemeHesaplayici.hesapla(List.of(fis(1, "100")), GUN, List.of(),
                List.of(new AcikAvans(7, MART, tl("80")), new AcikAvans(3, MART, tl("50"))));

        // küçük numara (3) küçük tutarlı: "büyük tutar önce" kuralı burada farklı sonuç verirdi
        assertEquals(List.of(new AvansMahsubu(3, tl("50")), new AvansMahsubu(7, tl("50"))), d.avansMahsuplari());
    }

    /**
     * Sıra tarihe göredir, tutara göre değil: eski avans küçük, yeni avans büyük.
     * Önceki testlerin hepsinde en eski avans aynı zamanda en büyüğüydü; bu yüzden
     * "en büyük avans önce" kuralı hiçbir testi kırmıyordu (savunma provası, ölçüldü).
     */
    @Test
    void avansSirasiTariheGore_tutaraGoreDegil() {
        OdemeDokumu d = OdemeHesaplayici.hesapla(List.of(fis(1, "3000")), GUN, List.of(),
                List.of(new AcikAvans(2, MAYIS, tl("5000")), new AcikAvans(1, MART, tl("1000"))));

        assertEquals(List.of(new AvansMahsubu(1, tl("1000")), new AvansMahsubu(2, tl("2000"))), d.avansMahsuplari());
        assertEquals(Para.SIFIR, d.netOdeme());
    }

    @Test
    void kesintiAvanstanOnce_brutUzerinden() {
        KesintiParametresi k = new KesintiParametresi(1, "A", Oran.yuzde(new BigDecimal("10")), GUN, Optional.empty());
        OdemeDokumu d = OdemeHesaplayici.hesapla(List.of(fis(1, "1000")), GUN, List.of(k),
                List.of(new AcikAvans(1, MART, tl("500"))));

        assertEquals(tl("100.00"), d.kesintiToplami()); // avans düşülmüş 500'ün %10'u (50) değil
        assertEquals(tl("400.00"), d.netOdeme());
    }

    @Test
    void avansYoksa_netOdemeNetAlacak() {
        OdemeDokumu d = OdemeHesaplayici.hesapla(List.of(fis(1, "250.75")), GUN, List.of(), List.of());

        assertEquals(List.of(), d.avansMahsuplari());
        assertEquals(tl("250.75"), d.netOdeme());
    }

    @Test
    void fissizOdeme_reddedilir() {
        assertThrows(IllegalArgumentException.class, () -> OdemeHesaplayici.hesapla(List.of(), GUN, List.of(), List.of()));
    }

    @Test
    void sinir_kalaniEksiAvansReddedilir_sifirKabul() {
        IllegalArgumentException h = assertThrows(IllegalArgumentException.class, () -> OdemeHesaplayici.hesapla(
                List.of(fis(1, "1000")), GUN, List.of(), List.of(new AcikAvans(7, MART, tl("-0.01")))));
        assertEquals("Avans #7 kalanı eksi: -0.01 TL", h.getMessage());

        OdemeDokumu d = OdemeHesaplayici.hesapla(List.of(fis(1, "1000")), GUN, List.of(),
                List.of(new AcikAvans(7, MART, Para.SIFIR)));
        assertEquals(tl("1000"), d.netOdeme());
        assertEquals(List.of(), d.avansMahsuplari());   // "0 TL mahsup" satırı yazılmaz
    }

    @Test
    void sinir_kesintilerBrutuTamTuketir_avansAcikKalir_netSifir() {
        KesintiParametresi hepsi = new KesintiParametresi(1, "A", Oran.yuzde(new BigDecimal("100")), GUN, Optional.empty());

        OdemeDokumu d = OdemeHesaplayici.hesapla(List.of(fis(1, "100")), GUN, List.of(hepsi),
                List.of(new AcikAvans(7, MART, tl("50"))));

        assertEquals(tl("100"), d.kesintiToplami());
        assertEquals(Para.SIFIR, d.netAlacak());
        assertEquals(List.of(), d.avansMahsuplari());   // mahsup edilecek alacak yok; avans açık kalır
        assertEquals(Para.SIFIR, d.netOdeme());
    }
}
