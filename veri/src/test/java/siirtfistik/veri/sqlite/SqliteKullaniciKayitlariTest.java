package siirtfistik.veri.sqlite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import siirtfistik.cekirdek.degerler.ParolaOzeti;
import siirtfistik.cekirdek.model.Kullanici;
import siirtfistik.cekirdek.model.Rol;

/** Kullanıcı kayıtları (K54): gidiş-dönüş, büyük/küçük harf, benzersizlik, parola düz metin değil. */
class SqliteKullaniciKayitlariTest {

    private final DataSource ds = SqliteVeritabani.bellek();
    private final SqliteKullaniciKayitlari kayitlar;

    SqliteKullaniciKayitlariTest() {
        SqliteVeritabani.semayiKur(ds);
        kayitlar = new SqliteKullaniciKayitlari(ds);
    }

    private static Kullanici kullanici(String ad, Rol rol) {
        return new Kullanici(ad, "Ad " + ad, rol, ParolaOzeti.olustur("parola-" + ad, new SecureRandom()));
    }

    @Test
    void eklenen_bulunur_parolaDogrulanir() {
        kayitlar.ekle(kullanici("Kantar", Rol.KANTAR_GOREVLISI));
        Kullanici k = kayitlar.bul("KANTAR").orElseThrow();
        assertEquals("kantar", k.kullaniciAdi());
        assertEquals(Rol.KANTAR_GOREVLISI, k.rol());
        assertTrue(k.parola().dogrula("parola-Kantar"));
        assertFalse(k.parola().dogrula("yanlis"));
    }

    @Test
    void hepsi_eklenmeSirasiyla() {
        kayitlar.ekle(kullanici("b", Rol.MUHASEBE));
        kayitlar.ekle(kullanici("a", Rol.YONETICI));
        assertEquals(List.of("b", "a"), kayitlar.hepsi().stream().map(Kullanici::kullaniciAdi).toList());
    }

    @Test
    void ayniAd_ikinciKezEklenemez() {
        kayitlar.ekle(kullanici("ayse", Rol.MUHASEBE));
        assertThrows(DataIntegrityViolationException.class, () -> kayitlar.ekle(kullanici("AYSE", Rol.YONETICI)));
    }

    @Test
    void veritabanindaParolaDuzMetinDegil() {
        kayitlar.ekle(kullanici("ali", Rol.DEPO_SORUMLUSU));
        String saklanan = SqliteVeritabani.jdbc(ds).sql("SELECT parola_ozeti FROM kullanici").query(String.class).single();
        assertFalse(saklanan.contains("parola-ali"));
        assertTrue(saklanan.startsWith("pbkdf2$"));
    }
}
