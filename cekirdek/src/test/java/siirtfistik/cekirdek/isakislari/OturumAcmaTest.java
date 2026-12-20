package siirtfistik.cekirdek.isakislari;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.ParolaOzeti;
import siirtfistik.cekirdek.kayitlar.IKullaniciKayitlari;
import siirtfistik.cekirdek.model.Kullanici;
import siirtfistik.cekirdek.model.Rol;

class OturumAcmaTest {

    private static final class Kayitlar implements IKullaniciKayitlari {
        private final List<Kullanici> liste = new ArrayList<>();

        @Override
        public void ekle(Kullanici k) {
            liste.add(k);
        }

        @Override
        public Optional<Kullanici> bul(String ad) {
            return liste.stream().filter(k -> k.kullaniciAdi().equals(ad)).findFirst();
        }

        @Override
        public List<Kullanici> hepsi() {
            return List.copyOf(liste);
        }
    }

    private final Kayitlar kayitlar = new Kayitlar();
    private final OturumAcma oturum = new OturumAcma(kayitlar);

    OturumAcmaTest() {
        kayitlar.ekle(new Kullanici("ayse", "Ayşe Muhasebe", Rol.MUHASEBE,
                ParolaOzeti.olustur("dogru", new SecureRandom())));
    }

    @Test
    void dogruBilgi_kullaniciDoner() {
        assertEquals(Rol.MUHASEBE, oturum.dogrula("ayse", "dogru").orElseThrow().rol());
    }

    @Test
    void kullaniciAdi_buyukKucukHarfVeBoslukDuyarsiz() {
        assertTrue(oturum.dogrula("  AYSE ", "dogru").isPresent());
    }

    @Test
    void yanlisParola_ileOlmayanKullanici_ayniCevap() {
        assertEquals(Optional.empty(), oturum.dogrula("ayse", "yanlis"));
        assertEquals(Optional.empty(), oturum.dogrula("yok", "dogru"));
        assertEquals(Optional.empty(), oturum.dogrula("", "dogru"));
        assertEquals(Optional.empty(), oturum.dogrula(null, null));
    }
}
