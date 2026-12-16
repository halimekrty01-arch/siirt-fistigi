package siirtfistik.cekirdek.degerler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** {@link Agirlik} sınıfının kurallarını kanıtlayan testler (K13, K21, K28). */
class AgirlikTest {

    private static Agirlik kg(String kilogram) {
        return Agirlik.kg(new BigDecimal(kilogram));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1.2345", "0.0001"})
    void kg_uctenFazlaOndaliktaHataVerir(BigDecimal kilogram) {
        assertThrows(IllegalArgumentException.class, () -> Agirlik.kg(kilogram));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1234.567", "1234.5", "0", "-2.250"})
    void kg_enFazlaUcOndalikliDegeriKabulEder(BigDecimal kilogram) {
        assertEquals(0, Agirlik.kg(kilogram).kilogram().compareTo(kilogram));
    }

    @ParameterizedTest
    @CsvSource({
        "1.0005,     1.001",
        "1.0004,     1.000",
        "-0.0005,    -0.001",   // sıfırdan uzağa
        "154.320875, 154.321",
    })
    void yuvarla_yarimGramiSifirdanUzagaYuvarlar(BigDecimal girdi, BigDecimal beklenen) {
        assertEquals(Agirlik.kg(beklenen), Agirlik.yuvarla(girdi));
    }

    @ParameterizedTest
    @CsvSource({
        "1234.567, 1234567",
        "0.001,    1",
        "-2.25,    -2250",
    })
    void gram_gidisDonusKayipsizdir(BigDecimal kilogram, long gram) {
        Agirlik agirlik = Agirlik.kg(kilogram);

        assertEquals(gram, agirlik.gram());
        assertEquals(agirlik, Agirlik.gramdan(gram));
    }

    @ParameterizedTest
    @CsvSource({
        "1234.567, 12.50, 154.321",   // 154,320875 → 154,321
        "1000,     7,     70",
        "1000,     0,     0",
        "1000,     100,   1000",
    })
    void yuzdesi_oranKadariniGramaYuvarlar(BigDecimal kilogram, BigDecimal yuzde, BigDecimal beklenen) {
        assertEquals(Agirlik.kg(beklenen), Agirlik.kg(kilogram).yuzdesi(Oran.yuzde(yuzde)));
    }

    @Test
    void toplamaCikarma_kesinVeNegatifSerbest() {
        assertEquals(kg("1237.75"), kg("1250.5").cikar(kg("12.75")));
        assertEquals(kg("1263.25"), kg("1250.5").topla(kg("12.75")));
        assertEquals(kg("-0.5"), kg("1").cikar(kg("1.5")));
        assertEquals(kg("0.5"), kg("-0.5").negatif());
    }

    @Test
    void hepsiniTopla_listeyiToplar_bosListeSifirdir() {
        assertEquals(kg("1000.001"), Agirlik.hepsiniTopla(List.of(kg("500"), kg("500.001"))));
        assertEquals(Agirlik.SIFIR, Agirlik.hepsiniTopla(List.of()));
    }

    @Test
    void karsilastirma_kilogramaGoreYapilir() {
        assertTrue(kg("15.933").kucuktur(kg("1250.5")));
        assertTrue(kg("1250.5").buyuktur(kg("15.933")));
        assertTrue(kg("1.5").kucukVeyaEsittir(kg("1.500")));
        assertTrue(kg("1.5").buyukVeyaEsittir(kg("1.500")));
    }

    @Test
    void null_hicbirKapidanGiremez() {
        assertThrows(NullPointerException.class, () -> Agirlik.kg(null));
        assertThrows(NullPointerException.class, () -> Agirlik.yuvarla(null));
        assertThrows(NullPointerException.class, () -> kg("1").yuzdesi(null));
    }

    @Test
    void toString_kulturdenBagimsizVeUcOndalikli() {
        Locale onceki = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));

            assertEquals("1234.500 kg", kg("1234.5").toString());
        } finally {
            Locale.setDefault(onceki);
        }
    }
}
