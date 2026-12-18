package siirtfistik.cekirdek.isakislari;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.BirimFiyat;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.GunlukFiyat;

/** "Günlük fiyat gir" (Gİ-09; VARSAYIM S16). Fiyatın biçimi BirimFiyatTest'te. */
class FiyatGirisiTest {

    private static final LocalDate GUN = LocalDate.of(2026, 9, 10);

    private final FiyatTestKayitlari.GunlukFiyatlar fiyatlar = new FiyatTestKayitlari.GunlukFiyatlar();
    private final FiyatGirisi akis = new FiyatGirisi(new FiyatTestKayitlari.Siniflar(), fiyatlar);

    private static YeniGunlukFiyat girdi(LocalDate gun, String sinif, String tl) {
        return new YeniGunlukFiyat(gun, sinif, BirimFiyat.tlKg(new BigDecimal(tl)));
    }

    @Test
    void kabulOrnegi_gi09_fiyatKaydedilir_sinifKoduKirpilir() {
        GunlukFiyat f = akis.gir(girdi(GUN, " ANA_CITLAK_1 ", "285.50"));

        assertEquals(new GunlukFiyat(GUN, "ANA_CITLAK_1", BirimFiyat.tlKg(new BigDecimal("285.50"))), f);
        assertEquals(List.of(f), fiyatlar.liste);
    }

    @Test
    void ayniGunAyniSinifaIkinciFiyat_reddedilir_ilkiKalir() {
        akis.gir(girdi(GUN, "ANA_CITLAK_1", "285.50"));

        IsKuraliIhlali h = assertThrows(IsKuraliIhlali.class, () -> akis.gir(girdi(GUN, "ANA_CITLAK_1", "290.00")));
        assertEquals(IsKuraliKodu.FIYAT_ZATEN_GIRILMIS, h.kod());
        assertEquals(1, fiyatlar.liste.size());
        assertEquals(new BigDecimal("285.50"), fiyatlar.liste.get(0).birimFiyat().tlKgDegeri());
    }

    @Test
    void ertesiGuneAyniSinif_girilebilir() {
        akis.gir(girdi(GUN, "ANA_CITLAK_1", "285.50"));
        akis.gir(girdi(GUN.plusDays(1), "ANA_CITLAK_1", "287.00"));

        assertEquals(2, fiyatlar.liste.size());
    }

    @Test
    void pasifYaDaOlmayanSinifa_fiyatGirilmez() {
        for (String kod : new String[] {"ESKI", "YOK", "", null}) {
            IsKuraliIhlali h = assertThrows(IsKuraliIhlali.class, () -> akis.gir(girdi(GUN, kod, "100")));
            assertEquals(IsKuraliKodu.KALITE_SINIFI_BULUNAMADI, h.kod());
        }
        assertEquals(0, fiyatlar.liste.size());
    }
}
