package siirtfistik.cekirdek.isakislari;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.ParolaOzeti;
import siirtfistik.cekirdek.model.Kullanici;
import siirtfistik.cekirdek.model.Rol;

class OturumAcmaTest {

    private final BellekKullaniciKayitlari kayitlar = new BellekKullaniciKayitlari();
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

    @Test
    void pasifKullanici_dogruParolaylaDaGiremez() {
        Kullanici ayse = kayitlar.bul("ayse").orElseThrow();
        kayitlar.guncelle(new Kullanici("ayse", ayse.adSoyad(), ayse.rol(), ayse.parola(), false));
        assertEquals(Optional.empty(), oturum.dogrula("ayse", "dogru"));
    }
}
