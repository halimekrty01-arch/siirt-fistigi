package siirtfistik.cekirdek.degerler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * {@link Para} sınıfının kurallarını kanıtlayan testler (K20, K28).
 *
 * <p>JUnit, {@code @CsvSource}/{@code @ValueSource} içindeki metni parametre
 * tipine ({@link BigDecimal}) kendisi ve yerel ayardan bağımsız çevirir.
 */
class ParaTest {

    /** Testlerde okunabilirlik için kısa yazım: tl("12.34"). */
    private static Para tl(String tutar) {
        return Para.tl(new BigDecimal(tutar));
    }

    @Test
    void toplamaKayanNoktaHatasiYapmaz() {
        // double ile 0.1 + 0.2 = 0.30000000000000004 olur; BigDecimal ile tam 0.30.
        assertEquals(tl("0.30"), tl("0.10").topla(tl("0.20")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12.345", "0.001", "-1.999"})
    void tl_ikidenFazlaOndalikliTutardaHataVerir(BigDecimal tutar) {
        assertThrows(IllegalArgumentException.class, () -> Para.tl(tutar));
    }

    @ParameterizedTest
    @ValueSource(strings = {"12.34", "12.3", "12", "-5.50", "0"})
    void tl_enFazlaIkiOndalikliTutariKabulEder(BigDecimal tutar) {
        // compareTo: değer aynı mı? (ölçek Para içinde 2'ye sabitlendiği için equals kullanılmaz)
        assertEquals(0, Para.tl(tutar).tutar().compareTo(tutar));
    }

    @ParameterizedTest
    @CsvSource({
        "0.005,     0.01",
        "10.125,    10.13",
        "10.124,    10.12",
        "35246.688, 35246.69",
        "-0.005,    -0.01",   // sıfırdan uzağa: eksi tarafta da büyür
        "-10.124,   -10.12",
    })
    void yuvarla_yarimKurusuSifirdanUzagaYuvarlar(BigDecimal girdi, BigDecimal beklenen) {
        assertEquals(Para.tl(beklenen), Para.yuvarla(girdi));
    }

    @ParameterizedTest
    @CsvSource({
        "20.50,  2,   0.41",   // S9 örneği: toplamda kesinti
        "10.25,  2,   0.21",   // 0,205 → yarım kuruş yukarı
        "100,    0,   0",
        "100,    100, 100",
        "-10.25, 2,   -0.21",
    })
    void yuzdesi_oranKadariniKurusaYuvarlar(BigDecimal tutar, BigDecimal yuzde, BigDecimal beklenen) {
        assertEquals(Para.tl(beklenen), Para.tl(tutar).yuzdesi(Oran.yuzde(yuzde)));
    }

    @Test
    void cikarma_negatifSonucaIzinVerir() {
        Para sonuc = tl("100").cikar(tl("150.25"));

        assertEquals(tl("-50.25"), sonuc);
        assertEquals(tl("50.25"), sonuc.negatif());
    }

    @Test
    void esitlik_olcekFarkiOnemsizdir() {
        // Java tuzağı: new BigDecimal("1.5").equals(new BigDecimal("1.50")) == false.
        // Para ölçeği 2'ye sabitlediği için bu tuzak kapanır.
        Para a = tl("1.5");
        Para b = tl("1.50");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals("1.50 TL", a.toString());
        assertEquals("1.50 TL", b.toString());
    }

    @ParameterizedTest
    @CsvSource({
        "12345.67, 1234567",
        "0.01,     1",
        "100,      10000",
        "-7.05,    -705",
    })
    void kurus_gidisDonusKayipsizdir(BigDecimal tutar, long kurus) {
        Para para = Para.tl(tutar);

        assertEquals(kurus, para.kurus());
        assertEquals(para, Para.kurustan(kurus));
    }

    @Test
    void hepsiniTopla_listeyiToplar() {
        List<Para> liste = List.of(tl("10.25"), tl("10.25"), tl("-0.50"));

        assertEquals(tl("20.00"), Para.hepsiniTopla(liste));
    }

    @Test
    void hepsiniTopla_bosListeSifirdir() {
        assertEquals(Para.SIFIR, Para.hepsiniTopla(List.of()));
    }

    @Test
    void null_hicbirKapidanGiremez() {
        // C#'taki default(Para) sorununun Java karşılığı null'dur: hemen reddedilir.
        assertThrows(NullPointerException.class, () -> Para.tl(null));
        assertThrows(NullPointerException.class, () -> Para.yuvarla(null));
        assertThrows(NullPointerException.class, () -> tl("1").topla(null));
        assertFalse(tl("0").equals(null));
    }

    @Test
    void karsilastirma_tutaraGoreYapilir() {
        Para az = tl("9.99");
        Para cok = tl("10");

        assertTrue(az.kucuktur(cok));
        assertTrue(cok.buyuktur(az));
        assertTrue(az.kucukVeyaEsittir(tl("9.99")));
        assertTrue(cok.buyukVeyaEsittir(tl("10.00")));
        assertTrue(az.compareTo(cok) < 0);
    }

    @Test
    void toString_turkceYerelAyardaDaNoktaKullanir() {
        Locale onceki = Locale.getDefault();
        try {
            // Türkçe yerel ayarda varsayılan ondalık ayırıcı virgüldür.
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));

            assertEquals("1234.56 TL", tl("1234.56").toString());
            assertEquals("-0.01 TL", tl("-0.01").toString());
        } finally {
            Locale.setDefault(onceki);
        }
    }
}
