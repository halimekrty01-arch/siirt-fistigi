package siirtfistik.cekirdek.degerler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** {@link Oran} sınıfının kurallarını kanıtlayan testler (K13, K21, K28). */
class OranTest {

    @ParameterizedTest
    @ValueSource(strings = {"12.345", "0.001"})
    void yuzde_ikidenFazlaOndaliktaHataVerir(BigDecimal yuzde) {
        assertThrows(IllegalArgumentException.class, () -> Oran.yuzde(yuzde));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-0.01", "100.01", "-50"})
    void yuzde_sifirIleYuzArasiDisindaHataVerir(BigDecimal yuzde) {
        assertThrows(IllegalArgumentException.class, () -> Oran.yuzde(yuzde));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "100", "12.5", "0.01"})
    void yuzde_sinirDegerleriVeAraDegerleriKabulEder(BigDecimal yuzde) {
        assertEquals(0, Oran.yuzde(yuzde).yuzdeDegeri().compareTo(yuzde));
    }

    @ParameterizedTest
    @CsvSource({
        "12.50, 1250",
        "0,     0",
        "100,   10000",
        "0.01,  1",
    })
    void bazPuan_gidisDonusKayipsizdir(BigDecimal yuzde, long bazPuan) {
        Oran oran = Oran.yuzde(yuzde);

        assertEquals(bazPuan, oran.bazPuan());
        assertEquals(oran, Oran.bazPuandan(bazPuan));
    }

    @Test
    void bazPuandan_bozukVeritabaniDegeriniReddeder() {
        // 10001 baz puan = %100,01: veritabanında bozuk değer sessizce kabul edilmez.
        assertThrows(IllegalArgumentException.class, () -> Oran.bazPuandan(10001));
    }

    @Test
    void esitlik_olcekFarkiOnemsizdir() {
        Oran a = Oran.yuzde(new BigDecimal("12.5"));
        Oran b = Oran.yuzde(new BigDecimal("12.50"));

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals("%12.50", a.toString());
    }

    @Test
    void null_reddedilir() {
        assertThrows(NullPointerException.class, () -> Oran.yuzde(null));
    }
}
