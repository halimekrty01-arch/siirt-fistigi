package siirtfistik.cekirdek.hesaplayicilar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

/** {@link NetAgirlikHesaplayici}: Gİ-04, Gİ-05 kabul ölçütleri ve K22 kuralları. */
class NetAgirlikHesaplayiciTest {

    private static Agirlik kg(String deger) {
        return Agirlik.kg(new BigDecimal(deger));
    }

    private static TartimOlcumu olcum(String brut, String dara, String nem, String yabanciMadde) {
        return new TartimOlcumu(kg(brut), kg(dara),
                Oran.yuzde(new BigDecimal(nem)), Oran.yuzde(new BigDecimal(yabanciMadde)));
    }

    @Test
    void kabulOrnegi_gi05() {
        // Gİ-05 / S4 senaryosu: 1.250,500 − 15,933 = 1.234,567
        // nem  %12,50 → 154,320875 → 154,321
        // y.m. %2     →  24,69134  →  24,691
        NetAgirlikSonucu sonuc = NetAgirlikHesaplayici.hesapla(olcum("1250.500", "15.933", "12.50", "2"));

        assertEquals(kg("1234.567"), sonuc.tartimNeti());
        assertEquals(kg("154.321"), sonuc.nemDusumu());
        assertEquals(kg("24.691"), sonuc.yabanciMaddeDusumu());
        assertEquals(kg("1055.555"), sonuc.net());
    }

    @Test
    void dusumlerAyniTabandan_zincirlemeDegil() {
        // S4'teki diğer yorum (önce nem, kalan üzerinden yabancı madde) 1.058,641 kg verirdi.
        NetAgirlikSonucu sonuc = NetAgirlikHesaplayici.hesapla(olcum("1250.500", "15.933", "12.50", "2"));

        assertNotEquals(kg("1058.641"), sonuc.net());
    }

    @ParameterizedTest
    @CsvSource({
        // brüt,  dara,  nem,  y.m., net
        "1000,    0,     0,    0,    1000",      // dara ve oranlar sıfır olabilir
        "100,     99.999, 0,   0,    0.001",     // dara brütten 1 gram az: geçerli
        "1000,    20,    10,   5,    833",       // 980 − 98 − 49
        "0.003,   0,     50,   0,    0.001",     // 0,0015 → 0,002 düşüm (yarım gram yukarı)
    })
    void gecerliOlcumler(String brut, String dara, String nem, String ym, String net) {
        assertEquals(kg(net), NetAgirlikHesaplayici.hesapla(olcum(brut, dara, nem, ym)).net());
    }

    @ParameterizedTest
    @CsvSource({
        "0,      0,      0,  0,  BRUT_SIFIR_VEYA_EKSI",
        "-5,     0,      0,  0,  BRUT_SIFIR_VEYA_EKSI",
        "100,    -1,     0,  0,  DARA_EKSI",
        "100,    100,    0,  0,  DARA_BRUTTEN_BUYUK_VEYA_ESIT",
        "100,    150,    0,  0,  DARA_BRUTTEN_BUYUK_VEYA_ESIT",
        "100,    0,      60, 50, NET_AGIRLIK_SIFIR_VEYA_EKSI",
        "100,    0,      100, 0, NET_AGIRLIK_SIFIR_VEYA_EKSI",   // net tam 0: VARSAYIM, S4
    })
    void kuralIhlalleri(String brut, String dara, String nem, String ym, IsKuraliKodu beklenen) {
        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class,
                () -> NetAgirlikHesaplayici.hesapla(olcum(brut, dara, nem, ym)));

        assertEquals(beklenen, ihlal.kod());
    }

    @Test
    void ilkCignenenKuralBildirilir() {
        // Brüt de, dara da hatalı: sıradaki ilk kural (brüt) bildirilir.
        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class,
                () -> NetAgirlikHesaplayici.hesapla(olcum("0", "-1", "0", "0")));

        assertEquals(IsKuraliKodu.BRUT_SIFIR_VEYA_EKSI, ihlal.kod());
    }

    @Test
    void bosGirdiReddedilir() {
        assertThrows(NullPointerException.class, () -> NetAgirlikHesaplayici.hesapla(null));
        assertThrows(NullPointerException.class,
                () -> new TartimOlcumu(kg("1"), null, Oran.yuzde(BigDecimal.ZERO), Oran.yuzde(BigDecimal.ZERO)));
    }

    // --- tartimNeti: kantardaki ilk aşama (K35) ---

    @Test
    void tartimNeti_kabulOrnegi() {
        assertEquals(kg("1234.567"), NetAgirlikHesaplayici.tartimNeti(kg("1250.500"), kg("15.933")));
    }

    @ParameterizedTest
    @CsvSource({
        "0,    0,     BRUT_SIFIR_VEYA_EKSI",
        "100,  -1,    DARA_EKSI",
        "100,  100,   DARA_BRUTTEN_BUYUK_VEYA_ESIT",
    })
    void tartimNeti_ayniKurallar(String brut, String dara, IsKuraliKodu beklenen) {
        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class,
                () -> NetAgirlikHesaplayici.tartimNeti(kg(brut), kg(dara)));
        assertEquals(beklenen, ihlal.kod());
    }
}
