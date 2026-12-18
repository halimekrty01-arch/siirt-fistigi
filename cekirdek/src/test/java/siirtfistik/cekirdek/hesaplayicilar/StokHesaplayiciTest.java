package siirtfistik.cekirdek.hesaplayicilar;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.model.DepoGirisi;
import siirtfistik.cekirdek.model.DurumKaydi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.KantarFisi;

/** Depo stoku = girişlerin toplamı (Gİ-19; K40). */
class StokHesaplayiciTest {

    private static final LocalDate G1 = LocalDate.of(2026, 9, 10);
    private static final LocalDate G2 = LocalDate.of(2026, 9, 11);

    private static Agirlik kg(String s) {
        return Agirlik.kg(new BigDecimal(s));
    }

    private static DepoGirisi giris(long id, LocalDate tarih, String sinif, String kg) {
        return new DepoGirisi(id, tarih, id, sinif, kg(kg));
    }

    private static KantarFisi fis(long id, LocalDate gun, FisDurumu durum, String tartimNeti) {
        LocalDateTime t = gun.atTime(10, 0);
        List<DurumKaydi> g = new ArrayList<>();
        for (FisDurumu d : FisDurumu.values()) {
            g.add(new DurumKaydi(d, t));
            if (d == durum) {
                break;
            }
        }
        return new KantarFisi(id, 1, t, Optional.empty(), kg(tartimNeti), Agirlik.SIFIR, kg(tartimNeti), g);
    }

    @Test
    void kabulOrnegi_gi19_bosStoga1055_555kgGirince() {
        assertEquals(Agirlik.SIFIR, StokHesaplayici.hesapla(List.of(), List.of(), G1).toplam());

        StokDurumu s = StokHesaplayici.hesapla(List.of(giris(1, G1, "ANA_CITLAK_1", "1055.555")), List.of(), G1);

        assertEquals(kg("1055.555"), s.toplam());
        assertEquals(List.of(new SinifStoku("ANA_CITLAK_1", kg("1055.555"), 1)), s.siniflar());
    }

    @Test
    void sinifaGoreAyrilir_kodSirasiyla_gramKaybolmaz() {
        StokDurumu s = StokHesaplayici.hesapla(List.of(
                giris(1, G1, "SINIF_2", "0.001"),
                giris(2, G1, "ANA_CITLAK_1", "100.250"),
                giris(3, G1, "SINIF_2", "200.002")), List.of(), G1);

        assertEquals(List.of(new SinifStoku("ANA_CITLAK_1", kg("100.250"), 1), new SinifStoku("SINIF_2", kg("200.003"), 2)),
                s.siniflar());
        assertEquals(kg("300.253"), s.toplam());
        assertEquals(3, s.girisSayisi());
    }

    @Test
    void tarihtekiStok_oGunDahil_sonrakilerYok() {
        List<DepoGirisi> g = List.of(giris(1, G1, "A", "10"), giris(2, G2, "A", "5"));

        assertEquals(kg("10"), StokHesaplayici.hesapla(g, List.of(), G1).toplam());
        assertEquals(kg("15"), StokHesaplayici.hesapla(g, List.of(), G2).toplam());
        assertEquals(Agirlik.SIFIR, StokHesaplayici.hesapla(g, List.of(), G1.minusDays(1)).toplam());
    }

    @Test
    void kalitesiBelirlenmemisFisler_kantardaBekleyen_stokaGirmez() {
        List<KantarFisi> fisler = List.of(
                fis(1, G1, FisDurumu.KALITE_BEKLIYOR, "500.500"),
                fis(2, G1, FisDurumu.TARTILDI, "100"),
                fis(3, G1, FisDurumu.KALITE_BELIRLENDI, "999"),
                fis(4, G2, FisDurumu.KALITE_BEKLIYOR, "50"));

        StokDurumu s = StokHesaplayici.hesapla(List.of(giris(1, G1, "A", "900")), fisler, G1);

        assertEquals(kg("900"), s.toplam());
        assertEquals(kg("600.500"), s.kantardaBekleyen());
        assertEquals(2, s.bekleyenFisSayisi());
    }
}
