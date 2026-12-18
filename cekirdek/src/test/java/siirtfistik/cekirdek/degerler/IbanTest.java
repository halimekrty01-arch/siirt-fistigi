package siirtfistik.cekirdek.degerler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

/** IBAN biçimi ve mod-97 kontrolü. Örnek IBAN'lar kurgusal banka koduyla (99999) üretildi. */
class IbanTest {

    @ParameterizedTest
    @ValueSource(strings = {
        "TR469999900000000000001001",
        "tr46 9999 9000 0000 0000 0010 01",   // küçük harf ve boşluk
        "TR330006100519786457841326",         // yaygın belge örneği
    })
    void gecerliIbanKabulEdilir(String metin) {
        Iban.ayristir(metin);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "TR479999900000000000001001",   // kontrol hanesi yanlış
        "TR46999990000000000000100",    // 25 karakter
        "DE89370400440532013000",       // TR değil
        "",
    })
    void gecersizIbanReddedilir(String metin) {
        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class, () -> Iban.ayristir(metin));
        assertEquals(IsKuraliKodu.IBAN_GECERSIZ, ihlal.kod());
    }

    @Test
    void maskeleme() {
        assertEquals("TR46 **** 1001", Iban.ayristir("TR469999900000000000001001").maskeli());
    }
}
