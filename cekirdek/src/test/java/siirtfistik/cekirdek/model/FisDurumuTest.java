package siirtfistik.cekirdek.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Durumların iki iş sorusuna cevabı (K44). Stok ekranı "kantarda bekleyen"i,
 * ödeme "henüz fiyatlanmamış" fişleri bu cevaplarla ayırır; durumların
 * yazılış sırasıyla değil.
 */
class FisDurumuTest {

    @ParameterizedTest
    @CsvSource({
        "TARTILDI,          true,  true",
        "KALITE_BEKLIYOR,   true,  true",
        "KALITE_BELIRLENDI, false, true",
        "FIYATLANDI,        false, false",
        "ODEMEYE_HAZIR,     false, false",
    })
    void durumSorulari(FisDurumu durum, boolean kantardaBekliyor, boolean fiyatBekliyor) {
        assertEquals(kantardaBekliyor, durum.kantardaBekliyor(), "kantardaBekliyor");
        assertEquals(fiyatBekliyor, durum.fiyatBekliyor(), "fiyatBekliyor");
    }
}
