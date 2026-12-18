package siirtfistik.cekirdek.degerler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

class TelefonTest {

    @ParameterizedTest
    @ValueSource(strings = {"0532 123 45 67", "05321234567", "5321234567", "+90 532 123 4567", "905321234567", "(0532) 123-45-67"})
    void farkliYazimlarAyniNumarayaCevrilir(String metin) {
        Telefon telefon = Telefon.ayristir(metin);

        assertEquals("5321234567", telefon.deger());
        assertEquals("0532 123 45 67", telefon.toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0484 223 45 67", "053212345", "abc", ""})
    void cepOlmayanNumaraReddedilir(String metin) {
        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class, () -> Telefon.ayristir(metin));
        assertEquals(IsKuraliKodu.TELEFON_GECERSIZ, ihlal.kod());
    }
}
