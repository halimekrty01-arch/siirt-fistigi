package siirtfistik.cekirdek.degerler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** {@link BirimFiyat} sınıfının kurallarını kanıtlayan testler (K15, K21, K28). */
class BirimFiyatTest {

    @Test
    void tlKg_ikidenFazlaOndaliktaHataVerir() {
        assertThrows(IllegalArgumentException.class, () -> BirimFiyat.tlKg(new BigDecimal("285.505")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-0.01", "-285.50"})
    void tlKg_sifirVeyaEksiFiyattaHataVerir(BigDecimal fiyat) {
        assertThrows(IllegalArgumentException.class, () -> BirimFiyat.tlKg(fiyat));
    }

    @ParameterizedTest
    @CsvSource({
        "285.50, 28550",
        "0.01,   1",
        "300,    30000",
    })
    void kurusKg_gidisDonusKayipsizdir(BigDecimal fiyat, long kurusKg) {
        BirimFiyat birimFiyat = BirimFiyat.tlKg(fiyat);

        assertEquals(kurusKg, birimFiyat.kurusKg());
        assertEquals(birimFiyat, BirimFiyat.kurusKgdan(kurusKg));
    }

    @Test
    void kurusKgdan_sifirDegeriniReddeder() {
        assertThrows(IllegalArgumentException.class, () -> BirimFiyat.kurusKgdan(0));
    }

    @ParameterizedTest
    @CsvSource({
        "123.456, 285.50, 35246.69",   // K15 örneği: 35.246,688 → 35.246,69
        "1,       285.50, 285.50",
        "0.001,   0.01,   0.00",       // 0,00001 TL → 0,00
        "0.5,     0.01,   0.01",       // 0,005 → yarım kuruş yukarı
        "0,       285.50, 0",
    })
    void tutar_fisTutariniKurusaBirKezYuvarlar(BigDecimal kilogram, BigDecimal fiyat, BigDecimal beklenen) {
        assertEquals(Para.tl(beklenen), BirimFiyat.tlKg(fiyat).tutar(Agirlik.kg(kilogram)));
    }

    @Test
    void null_reddedilir() {
        // C#'taki "iki yönlü çarpım" testinin yerine: Java'da çarpım tek yönlü
        // (fiyat.tutar(agirlik)); korunması gereken şey null'ın reddi.
        assertThrows(NullPointerException.class, () -> BirimFiyat.tlKg(null));
        assertThrows(NullPointerException.class,
                () -> BirimFiyat.tlKg(new BigDecimal("285.50")).tutar(null));
    }

    @Test
    void toString_kulturdenBagimsiz() {
        Locale onceki = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));

            assertEquals("285.50 TL/kg", BirimFiyat.tlKg(new BigDecimal("285.5")).toString());
        } finally {
            Locale.setDefault(onceki);
        }
    }
}
