package siirtfistik.cekirdek.degerler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

/** TC kimlik no ve vergi no ayrıştırma. Örnek numaralar kurgusaldır. */
class KimlikNoTest {

    @ParameterizedTest
    @ValueSource(strings = {"10000000146", "10000000214", "100 000 003 82"})
    void tc_kontrolHaneleriTutanNumaraKabulEdilir(String metin) {
        KimlikNo kimlik = KimlikNo.ayristir(metin);

        assertInstanceOf(TcKimlikNo.class, kimlik);
        assertEquals("TC", kimlik.tur());
    }

    @ParameterizedTest
    @CsvSource({
        "10000000147, TC_KIMLIK_NO_GECERSIZ",   // son hane yanlış
        "10000000157, TC_KIMLIK_NO_GECERSIZ",   // 10. hane yanlış, 11. hane tutuyor
        "00000000146, TC_KIMLIK_NO_GECERSIZ",   // sıfırla başlar (kontrol haneleri de tutmuyor)
        "01234567840, TC_KIMLIK_NO_GECERSIZ",   // sıfırla başlar, kontrol haneleri TUTUYOR: yalnız bu kural reddeder
        "123456789,   KIMLIK_NO_GECERSIZ",      // 9 hane
        "1000000014a, KIMLIK_NO_GECERSIZ",      // harf
        "'',          KIMLIK_NO_GECERSIZ",
    })
    void gecersizNumaralarReddedilir(String metin, IsKuraliKodu beklenen) {
        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class, () -> KimlikNo.ayristir(metin));
        assertEquals(beklenen, ihlal.kod());
    }

    @Test
    void vergiNo_onHaneKabulEdilir() {
        KimlikNo kimlik = KimlikNo.ayristir("1234567890");

        assertInstanceOf(VergiNo.class, kimlik);
        assertEquals("VKN", kimlik.tur());
    }

    @Test
    void maskelemeOrtayiGizler() {
        assertEquals("100******46", KimlikNo.ayristir("10000000146").maskeli());
        assertEquals("12******90", KimlikNo.ayristir("1234567890").maskeli());
    }

    @Test
    void ayniNumaraEsittir() {
        assertEquals(KimlikNo.ayristir("10000000146"), KimlikNo.ayristir("100 0000 0146"));
    }
}
