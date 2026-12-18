package siirtfistik.cekirdek.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.BirimFiyat;
import siirtfistik.cekirdek.degerler.KimlikNo;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.degerler.Para;

/**
 * Modellerin tek kuralı: zorunlu alan boş (null) olamaz; ödeme dökümü sonradan
 * değişemez. İş kuralları (dara &lt; brüt vb.) burada değil, hesaplayıcılarda
 * test edilir (Adım 7).
 */
class ModelTest {

    private static final LocalDate GUN = LocalDate.of(2026, 9, 10);
    private static final Agirlik KG = Agirlik.kg(new BigDecimal("1"));
    private static final Oran YUZDE = Oran.yuzde(new BigDecimal("2"));
    private static final Para TL = Para.tl(new BigDecimal("10"));

    @Test
    void uretici_zorunluAlanlarBosOlamaz() {
        KimlikNo tc = KimlikNo.ayristir("10000000146");
        assertThrows(NullPointerException.class, () -> new Uretici(1, null, tc, KayitTuru.URETICI,
                Optional.empty(), Optional.empty(), Optional.empty()));
        assertThrows(NullPointerException.class, () -> new Uretici(1, "Ahmet", tc, KayitTuru.URETICI,
                null, Optional.empty(), Optional.empty()));
    }

    @Test
    void kaliteSinifi_kodVeAdBosOlamaz() {
        assertThrows(NullPointerException.class, () -> new KaliteSinifi(null, "A sınıfı", true));
        assertThrows(NullPointerException.class, () -> new KaliteSinifi("A", null, true));
    }

    @Test
    void kantarFisi_tartimNetiBosOlamaz_durumGecmisiBosOlamaz() {
        LocalDateTime an = GUN.atTime(9, 0);
        List<DurumKaydi> gecmis = List.of(new DurumKaydi(FisDurumu.TARTILDI, an));
        assertThrows(NullPointerException.class,
                () -> new KantarFisi(1, 1, an, Optional.empty(), KG, KG, null, gecmis));
        assertThrows(IllegalArgumentException.class,
                () -> new KantarFisi(1, 1, an, Optional.empty(), KG, KG, KG, List.of()));
    }

    @Test
    void kantarFisi_durumGecmisinSonKaydidir() {
        LocalDateTime an = GUN.atTime(9, 0);
        KantarFisi fis = new KantarFisi(1, 1, an, Optional.empty(), KG, KG, KG, List.of(
                new DurumKaydi(FisDurumu.TARTILDI, an), new DurumKaydi(FisDurumu.KALITE_BEKLIYOR, an)));
        assertEquals(FisDurumu.KALITE_BEKLIYOR, fis.durum());
    }

    @Test
    void kaliteAnalizi_netBosOlamaz() {
        assertThrows(NullPointerException.class, () -> new KaliteAnalizi(1, GUN.atTime(10, 0), "A",
                YUZDE, YUZDE, KG, KG, null));
    }

    @Test
    void gunlukFiyat_birimFiyatBosOlamaz() {
        assertThrows(NullPointerException.class, () -> new GunlukFiyat(GUN, "A", null));
        new GunlukFiyat(GUN, "A", BirimFiyat.tlKg(new BigDecimal("285.50")));
    }

    @Test
    void avans_tutarBosOlamaz() {
        assertThrows(NullPointerException.class, () -> new Avans(1, 1, GUN, null));
    }

    @Test
    void kesintiParametresi_suresizBitisOptionalEmptyIleBelirtilir() {
        new KesintiParametresi(1, "STOPAJ", YUZDE, GUN, Optional.empty());
        assertThrows(NullPointerException.class,
                () -> new KesintiParametresi(1, "STOPAJ", YUZDE, GUN, null));
    }

    @Test
    void depoGirisi_miktarBosOlamaz() {
        assertThrows(NullPointerException.class, () -> new DepoGirisi(1, GUN, 1, "A", null));
    }

    @Test
    void odeme_listedeBosElemanOlamaz() {
        List<Long> bosElemanli = Arrays.asList(1L, null);
        assertThrows(NullPointerException.class,
                () -> new Odeme(1, 1, GUN, bosElemanli, TL, List.of(), List.of(), TL));
    }

    @Test
    void odeme_dokumuSonradanDegismez() {
        List<Long> fisler = new ArrayList<>(List.of(1L, 2L));
        Odeme odeme = new Odeme(1, 1, GUN, fisler, TL, List.of(), List.of(), TL);

        fisler.add(3L);  // dışarıdaki liste değişti

        assertEquals(List.of(1L, 2L), odeme.fisIdleri());
        assertThrows(UnsupportedOperationException.class, () -> odeme.fisIdleri().add(4L));
    }

    @Test
    void fisFiyati_tutarBosOlamaz() {
        assertThrows(NullPointerException.class, () -> new FisFiyati(1, LocalDateTime.of(2026, 9, 10, 12, 0), GUN, "A",
                Agirlik.kg(new BigDecimal("100")), BirimFiyat.tlKg(new BigDecimal("285.50")), null));
    }
}
