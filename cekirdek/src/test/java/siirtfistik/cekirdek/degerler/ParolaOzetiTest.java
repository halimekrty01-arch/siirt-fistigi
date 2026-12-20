package siirtfistik.cekirdek.degerler;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import org.junit.jupiter.api.Test;

class ParolaOzetiTest {

    private static final SecureRandom RASTGELE = new SecureRandom();

    @Test
    void dogruParola_kabul_yanlisParola_ret() {
        ParolaOzeti o = ParolaOzeti.olustur("fıstık-2026", RASTGELE);
        assertTrue(o.dogrula("fıstık-2026"));
        assertFalse(o.dogrula("fistik-2026"));
        assertFalse(o.dogrula(""));
        assertFalse(o.dogrula(null));
    }

    @Test
    void metinGidisDonus_ayniParolayiDogrular() {
        ParolaOzeti o = ParolaOzeti.olustur("parola", RASTGELE);
        ParolaOzeti okunan = ParolaOzeti.metindenOku(o.metin());
        assertTrue(okunan.dogrula("parola"));
        assertFalse(okunan.dogrula("Parola"));
    }

    @Test
    void ayniParola_farkliTuz_farkliMetin() {
        assertNotEquals(ParolaOzeti.olustur("a", RASTGELE).metin(), ParolaOzeti.olustur("a", RASTGELE).metin());
    }

    @Test
    void metindeParolaYok_toStringGizli() {
        ParolaOzeti o = ParolaOzeti.olustur("gizli-parola", RASTGELE);
        assertFalse(o.metin().contains("gizli-parola"));
        assertFalse(o.toString().contains("gizli"+"-parola"));
    }

    @Test
    void bozukMetin_reddedilir() {
        assertThrows(IllegalArgumentException.class, () -> ParolaOzeti.metindenOku("duz-parola"));
    }
}
