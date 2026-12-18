package siirtfistik.cekirdek.kurallar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.BirimFiyat;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.model.DurumKaydi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.GunlukFiyat;
import siirtfistik.cekirdek.model.KaliteAnalizi;
import siirtfistik.cekirdek.model.KantarFisi;

/** Hangi günün, hangi sınıfın fiyatı uygulanır (Gİ-10; VARSAYIM S6, S7). */
class FiyatBelirlemeKuraliTest {

    private static final LocalDate EYLUL_10 = LocalDate.of(2026, 9, 10);
    private static final LocalDate EYLUL_20 = LocalDate.of(2026, 9, 20);

    private static Agirlik kg(String s) {
        return Agirlik.kg(new BigDecimal(s));
    }

    private static final KantarFisi FIS = new KantarFisi(1, 1, EYLUL_10.atTime(9, 15), Optional.empty(),
            kg("1000.000"), kg("10.000"), kg("990.000"),
            List.of(new DurumKaydi(FisDurumu.TARTILDI, EYLUL_10.atTime(9, 15))));

    private static final KaliteAnalizi ANALIZ = new KaliteAnalizi(1, LocalDateTime.of(2026, 9, 10, 11, 0), "A",
            Oran.yuzde(BigDecimal.ZERO), Oran.yuzde(BigDecimal.ZERO), kg("0"), kg("0"), kg("990.000"));

    private static GunlukFiyat fiyat(LocalDate gun, String sinif, String tl) {
        return new GunlukFiyat(gun, sinif, BirimFiyat.tlKg(new BigDecimal(tl)));
    }

    @Test
    void kabulOrnegi_gi10_teslimGunununFiyatiUygulanir_odemeGunununDegil() {
        List<GunlukFiyat> fiyatlar = List.of(fiyat(EYLUL_20, "A", "300.00"), fiyat(EYLUL_10, "A", "280.00"));

        assertEquals(EYLUL_10, FiyatBelirlemeKurali.fiyatGunu(FIS));
        assertEquals(fiyat(EYLUL_10, "A", "280.00"), FiyatBelirlemeKurali.sec(FIS, ANALIZ, fiyatlar));
    }

    @Test
    void geceTartilipErtesiGunAnalizEdilen_tartimGunununFiyatiniAlir() {
        LocalDateTime gece = EYLUL_10.atTime(23, 50);
        LocalDateTime ertesiGun = EYLUL_10.plusDays(1).atTime(8, 30);
        KantarFisi fis = new KantarFisi(1, 1, gece, Optional.empty(), kg("1000.000"), kg("10.000"), kg("990.000"),
                List.of(new DurumKaydi(FisDurumu.TARTILDI, gece), new DurumKaydi(FisDurumu.KALITE_BEKLIYOR, gece),
                        new DurumKaydi(FisDurumu.KALITE_BELIRLENDI, ertesiGun)));
        List<GunlukFiyat> fiyatlar = List.of(fiyat(EYLUL_10.plusDays(1), "A", "290.00"), fiyat(EYLUL_10, "A", "280.00"));

        assertEquals(EYLUL_10, FiyatBelirlemeKurali.fiyatGunu(fis));
        assertEquals(fiyat(EYLUL_10, "A", "280.00"), FiyatBelirlemeKurali.sec(fis, ANALIZ, fiyatlar));
    }

    @Test
    void fisinSinifininFiyatiSecilir_digerSinifinkiDegil() {
        List<GunlukFiyat> fiyatlar = List.of(fiyat(EYLUL_10, "B", "250.00"), fiyat(EYLUL_10, "A", "280.00"));

        assertEquals("A", FiyatBelirlemeKurali.sec(FIS, ANALIZ, fiyatlar).kaliteSinifiKodu());
    }

    @Test
    void teslimGunuFiyatYoksa_hesapYapilmaz_oncekiGuneBakilmaz() {
        List<GunlukFiyat> fiyatlar = List.of(fiyat(EYLUL_10.minusDays(1), "A", "275.00"),
                fiyat(EYLUL_10, "B", "250.00"));

        IsKuraliIhlali h = assertThrows(IsKuraliIhlali.class, () -> FiyatBelirlemeKurali.sec(FIS, ANALIZ, fiyatlar));
        assertEquals(IsKuraliKodu.FIYAT_BULUNAMADI, h.kod());
    }

    @Test
    void baskaFisinAnalizi_reddedilir() {
        KaliteAnalizi baska = new KaliteAnalizi(2, ANALIZ.zaman(), "A", ANALIZ.nemOrani(),
                ANALIZ.yabanciMaddeOrani(), ANALIZ.nemDusumu(), ANALIZ.yabanciMaddeDusumu(), ANALIZ.net());

        assertThrows(IllegalArgumentException.class, () -> FiyatBelirlemeKurali.sec(FIS, baska, List.of()));
    }
}
