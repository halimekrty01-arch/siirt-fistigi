package siirtfistik.cekirdek.isakislari;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import siirtfistik.cekirdek.isakislari.KullaniciYonetimi.YeniKullanici;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.Kullanici;
import siirtfistik.cekirdek.model.Rol;

/** Kullanıcı yönetimi kuralları (K55; VARSAYIM S22). */
class KullaniciYonetimiTest {

    private final BellekKullaniciKayitlari kayitlar = new BellekKullaniciKayitlari();
    private final KullaniciYonetimi yonetim = new KullaniciYonetimi(kayitlar, new SecureRandom());

    KullaniciYonetimiTest() {
        yonetim.ekle(new YeniKullanici("zeynep", "Zeynep Yönetici", Rol.YONETICI, "guclu-parola-1"));
    }

    private static IsKuraliKodu kod(Runnable r) {
        return assertThrows(IsKuraliIhlali.class, r::run).kod();
    }

    @Test
    void ekle_adKucukHarfe_parolaOzetlenir() {
        Kullanici k = yonetim.ekle(new YeniKullanici("  Ali.Veli ", " Ali Veli ", Rol.MUHASEBE, "12345678"));
        assertEquals("ali.veli", k.kullaniciAdi());
        assertEquals("Ali Veli", k.adSoyad());
        assertTrue(k.aktif());
        assertTrue(kayitlar.bul("ali.veli").orElseThrow().parola().dogrula("12345678"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ab", "_ali", "ali veli", "ayşe", "a23456789012345678901234567890123"})
    void gecersizKullaniciAdi(String ad) {
        assertEquals(IsKuraliKodu.KULLANICI_ADI_GECERSIZ,
                kod(() -> yonetim.ekle(new YeniKullanici(ad, "X", Rol.MUHASEBE, "12345678"))));
    }

    @Test
    void ayniAd_buyukHarfleDe_reddedilir() {
        assertEquals(IsKuraliKodu.KULLANICI_ADI_ZATEN_KAYITLI,
                kod(() -> yonetim.ekle(new YeniKullanici("ZEYNEP", "X", Rol.MUHASEBE, "12345678"))));
    }

    @Test
    void bosAdSoyad_veZayifParola() {
        assertEquals(IsKuraliKodu.AD_SOYAD_BOS, kod(() -> yonetim.ekle(new YeniKullanici("ali", " ", Rol.MUHASEBE, "12345678"))));
        assertEquals(IsKuraliKodu.PAROLA_ZAYIF, kod(() -> yonetim.ekle(new YeniKullanici("ali", "Ali", Rol.MUHASEBE, "1234567"))));
        assertEquals(IsKuraliKodu.PAROLA_ZAYIF, kod(() -> yonetim.ekle(new YeniKullanici("alialiali", "Ali", Rol.MUHASEBE, "ALIALIALI"))));
        assertFalse(kayitlar.bul("ali").isPresent(), "kural çiğnenince kayıt yok");
    }

    @Test
    void sonYonetici_rolDegisemez_pasiflesemez() {
        assertEquals(IsKuraliKodu.SON_YONETICI, kod(() -> yonetim.guncelle("zeynep", "Z", Rol.MUHASEBE, true)));
        assertEquals(IsKuraliKodu.SON_YONETICI, kod(() -> yonetim.guncelle("zeynep", "Z", Rol.YONETICI, false)));
        // İkinci yönetici varsa olur.
        yonetim.ekle(new YeniKullanici("ikinci", "İkinci", Rol.YONETICI, "12345678"));
        var d = yonetim.guncelle("zeynep", "Zeynep A.", Rol.MUHASEBE, true);
        assertEquals(Rol.YONETICI, d.eski().rol());
        assertEquals(Rol.MUHASEBE, kayitlar.bul("zeynep").orElseThrow().rol());
    }

    @Test
    void pasifYonetici_sayilmaz() {
        yonetim.ekle(new YeniKullanici("ikinci", "İkinci", Rol.YONETICI, "12345678"));
        yonetim.guncelle("ikinci", "İkinci", Rol.YONETICI, false);
        assertEquals(IsKuraliKodu.SON_YONETICI, kod(() -> yonetim.guncelle("zeynep", "Z", Rol.DEPO_SORUMLUSU, true)));
    }

    @Test
    void guncelle_parolayiDegistirmez_olmayanKullanici() {
        yonetim.guncelle("zeynep", "Zeynep Arslan", Rol.YONETICI, true);
        assertTrue(kayitlar.bul("zeynep").orElseThrow().parola().dogrula("guclu-parola-1"));
        assertEquals(IsKuraliKodu.KULLANICI_BULUNAMADI, kod(() -> yonetim.guncelle("yok", "X", Rol.MUHASEBE, true)));
    }

    @Test
    void parolaDegistir_eskiParolaGerekir() {
        assertEquals(IsKuraliKodu.PAROLA_YANLIS, kod(() -> yonetim.parolaDegistir("zeynep", "yanlis", "yeni-parola-2")));
        yonetim.parolaDegistir("zeynep", "guclu-parola-1", "yeni-parola-2");
        Kullanici k = kayitlar.bul("zeynep").orElseThrow();
        assertTrue(k.parola().dogrula("yeni-parola-2"));
        assertFalse(k.parola().dogrula("guclu-parola-1"));
    }

    @Test
    void parolaBelirle_eskiSorulmaz_kuralGecerli() {
        assertEquals(IsKuraliKodu.PAROLA_ZAYIF, kod(() -> yonetim.parolaBelirle("zeynep", "kisa")));
        yonetim.parolaBelirle("zeynep", "sifirlandi-1");
        assertTrue(kayitlar.bul("zeynep").orElseThrow().parola().dogrula("sifirlandi-1"));
    }
}
