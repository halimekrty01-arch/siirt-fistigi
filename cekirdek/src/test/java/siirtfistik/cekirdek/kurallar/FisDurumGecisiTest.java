package siirtfistik.cekirdek.kurallar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.model.DurumKaydi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.KantarFisi;

/** Fiş yalnızca geçiş tablosundaki durumlara ilerler (VARSAYIM S24, K35, K44). */
class FisDurumGecisiTest {

    private static final LocalDateTime T0 = LocalDateTime.of(2026, 9, 10, 9, 0);
    private static final Agirlik KG = Agirlik.kg(new BigDecimal("100"));

    private static KantarFisi fis(FisDurumu durum) {
        return new KantarFisi(7, 1, T0, Optional.empty(), KG, Agirlik.SIFIR, KG,
                List.of(new DurumKaydi(durum, T0)));
    }

    @Test
    void sonrakiDurumaGecer_gecmisKorunur() {
        LocalDateTime t1 = T0.plusHours(2);
        KantarFisi once = fis(FisDurumu.TARTILDI);

        KantarFisi sonra = FisDurumGecisi.gecir(once, FisDurumu.KALITE_BEKLIYOR, t1);

        assertEquals(FisDurumu.KALITE_BEKLIYOR, sonra.durum());
        assertEquals(List.of(new DurumKaydi(FisDurumu.TARTILDI, T0), new DurumKaydi(FisDurumu.KALITE_BEKLIYOR, t1)),
                sonra.durumGecmisi());
        assertEquals(FisDurumu.TARTILDI, once.durum());   // eski kayıt değişmedi
    }

    @ParameterizedTest
    @CsvSource({
        "TARTILDI,        FIYATLANDI",      // adım atlama
        "KALITE_BEKLIYOR, FIYATLANDI",      // "Kalite Belirlendi" atlanamaz (K36)
        "KALITE_BEKLIYOR, TARTILDI",        // geri dönüş
        "KALITE_BEKLIYOR, KALITE_BEKLIYOR", // aynı durum
        "ODEMEYE_HAZIR,   TARTILDI",
        // Geçiş tablosu A sütunu ("kaliteye geçiş"): yalnız TARTILDI'dan olur
        "KALITE_BELIRLENDI, KALITE_BEKLIYOR",
        "FIYATLANDI,        KALITE_BEKLIYOR",
        "ODEMEYE_HAZIR,     KALITE_BEKLIYOR",
    })
    void gecersizGecisReddedilir(FisDurumu simdiki, FisDurumu hedef) {
        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class,
                () -> FisDurumGecisi.gecir(fis(simdiki), hedef, T0));
        assertEquals(IsKuraliKodu.DURUM_GECISI_GECERSIZ, ihlal.kod());
    }

    /**
     * Bekçi (K44): {@link FisDurumu}'ndaki her durumun geçiş tablosunda bir
     * satırı olmalı. Yeni bir durum eklenip geçişleri yazılmazsa bu test kırılır;
     * durum sessizce "en ileri durum" sayılmaz.
     */
    @Test
    void herDurumunGecisSatiriVar() {
        assertEquals(EnumSet.allOf(FisDurumu.class), FisDurumGecisi.tanimliDurumlar(),
                "Geçiş tablosunda satırı olmayan durum var: FisDurumGecisi.GECISLER'e ekleyin.");
    }

    /** Bugünkü akışın tamamı (S24): her durumdan tam olarak gidilebilecekler. */
    @ParameterizedTest
    @CsvSource({
        "TARTILDI,          KALITE_BEKLIYOR",
        "KALITE_BEKLIYOR,   KALITE_BELIRLENDI",
        "KALITE_BELIRLENDI, FIYATLANDI",
        "FIYATLANDI,        ODEMEYE_HAZIR",
        "ODEMEYE_HAZIR,     ",
    })
    void gecisTablosu(FisDurumu simdiki, FisDurumu hedef) {
        Set<FisDurumu> beklenen = hedef == null ? Set.of() : Set.of(hedef);
        assertEquals(beklenen, FisDurumGecisi.gecilebilecekler(simdiki));
    }
}
