package siirtfistik.cekirdek.isakislari;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.BirimFiyat;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.DurumKaydi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.FisFiyati;
import siirtfistik.cekirdek.model.GunlukFiyat;
import siirtfistik.cekirdek.model.KaliteAnalizi;
import siirtfistik.cekirdek.model.KantarFisi;

/** Fişi fiyatlandırma (Gİ-10, Gİ-11; K37); sabit saat (K7). */
class FisFiyatlandirmaTest {

    private static final ZoneId BOLGE = ZoneOffset.ofHours(3);
    private static final LocalDate TESLIM = LocalDate.of(2026, 9, 10);
    private static final LocalDateTime SIMDI = LocalDateTime.of(2026, 9, 20, 14, 5, 7);

    private final FiyatTestKayitlari.Fisler fisler = new FiyatTestKayitlari.Fisler();
    private final FiyatTestKayitlari.Analizler analizler = new FiyatTestKayitlari.Analizler();
    private final FiyatTestKayitlari.GunlukFiyatlar gunluk = new FiyatTestKayitlari.GunlukFiyatlar();
    private final FiyatTestKayitlari.FisFiyatlari fisFiyatlari = new FiyatTestKayitlari.FisFiyatlari();
    private final IslemSayaci islem = new IslemSayaci();
    private final FisFiyatlandirma akis = new FisFiyatlandirma(fisler, analizler, gunluk, fisFiyatlari,
            Clock.fixed(SIMDI.atZone(BOLGE).toInstant(), BOLGE), islem);

    private static Agirlik kg(String s) {
        return Agirlik.kg(new BigDecimal(s));
    }

    private static BirimFiyat tlKg(String s) {
        return BirimFiyat.tlKg(new BigDecimal(s));
    }

    /** "Kalite Belirlendi" durumunda bir fiş ve analizi; kesin net verilen değer. */
    private KantarFisi kalitesiBelirlenmisFis(long id, String net) {
        LocalDateTime t = TESLIM.atTime(9, 15);
        KantarFisi f = new KantarFisi(id, 1, t, Optional.empty(), kg("2000"), kg("10"), kg("1990"), List.of(
                new DurumKaydi(FisDurumu.TARTILDI, t), new DurumKaydi(FisDurumu.KALITE_BEKLIYOR, t),
                new DurumKaydi(FisDurumu.KALITE_BELIRLENDI, t.plusHours(2))));
        fisler.ekle(f);
        Oran sifir = Oran.yuzde(BigDecimal.ZERO);
        analizler.ekle(new KaliteAnalizi(id, t.plusHours(2), "ANA_CITLAK_1", sifir, sifir, kg("0"), kg("0"), kg(net)));
        return f;
    }

    @Test
    void kabulOrnegi_gi11_tutarKurusaBirKezYuvarlanir_fisFiyatlandiyaGecer() {
        kalitesiBelirlenmisFis(1, "123.456");
        gunluk.ekle(new GunlukFiyat(TESLIM, "ANA_CITLAK_1", tlKg("285.50")));

        FiyatlandirmaSonucu s = akis.fiyatlandir(1);

        FisFiyati beklenen = new FisFiyati(1, SIMDI, TESLIM, "ANA_CITLAK_1", kg("123.456"), tlKg("285.50"),
                Para.tl(new BigDecimal("35246.69")));
        assertEquals(beklenen, s.fiyat());
        assertEquals(List.of(beklenen), fisFiyatlari.liste);
        assertEquals(FisDurumu.FIYATLANDI, s.fis().durum());
        assertEquals(FisDurumu.FIYATLANDI, fisler.bul(1).orElseThrow().durum());
        assertEquals(SIMDI, s.fis().durumGecmisi().get(3).zaman());
        assertEquals(1, islem.sayi());   // fiyat + fiş durumu tek işlemde (K43)
    }

    @Test
    void kabulOrnegi_gi10_teslimGunuFiyati_odemeGunuFiyatiDegil() {
        kalitesiBelirlenmisFis(1, "1000.000");
        gunluk.ekle(new GunlukFiyat(TESLIM, "ANA_CITLAK_1", tlKg("280.00")));
        gunluk.ekle(new GunlukFiyat(SIMDI.toLocalDate(), "ANA_CITLAK_1", tlKg("300.00")));

        FisFiyati f = akis.fiyatlandir(1).fiyat();

        assertEquals(TESLIM, f.fiyatTarihi());
        assertEquals(Para.tl(new BigDecimal("280000.00")), f.tutar());
    }

    @Test
    void onizleme_kaydetmez_durumDegismez() {
        kalitesiBelirlenmisFis(1, "1055.555");
        gunluk.ekle(new GunlukFiyat(TESLIM, "ANA_CITLAK_1", tlKg("285.50")));

        assertEquals(Para.tl(new BigDecimal("301360.95")), akis.onizle(1).tutar());
        assertEquals(0, islem.sayi());
        assertTrue(fisFiyatlari.liste.isEmpty());
        assertEquals(FisDurumu.KALITE_BELIRLENDI, fisler.bul(1).orElseThrow().durum());
    }

    @Test
    void fiyatYoksa_hicbirSeyYazilmaz() {
        kalitesiBelirlenmisFis(1, "1000.000");
        gunluk.ekle(new GunlukFiyat(TESLIM.minusDays(1), "ANA_CITLAK_1", tlKg("280.00")));

        IsKuraliIhlali h = assertThrows(IsKuraliIhlali.class, () -> akis.fiyatlandir(1));
        assertEquals(IsKuraliKodu.FIYAT_BULUNAMADI, h.kod());
        assertTrue(fisFiyatlari.liste.isEmpty());
        assertEquals(FisDurumu.KALITE_BELIRLENDI, fisler.bul(1).orElseThrow().durum());
    }

    @Test
    void ikinciKezFiyatlandirilamaz() {
        kalitesiBelirlenmisFis(1, "1000.000");
        gunluk.ekle(new GunlukFiyat(TESLIM, "ANA_CITLAK_1", tlKg("280.00")));
        akis.fiyatlandir(1);

        IsKuraliIhlali h = assertThrows(IsKuraliIhlali.class, () -> akis.fiyatlandir(1));
        assertEquals(IsKuraliKodu.FIS_FIYAT_BEKLEMIYOR, h.kod());
        assertEquals(1, fisFiyatlari.liste.size());
    }

    @Test
    void kalitesiBelirlenmemisFis_fiyatlandirilamaz() {
        LocalDateTime t = TESLIM.atTime(9, 15);
        fisler.ekle(new KantarFisi(1, 1, t, Optional.empty(), kg("2000"), kg("10"), kg("1990"), List.of(
                new DurumKaydi(FisDurumu.TARTILDI, t), new DurumKaydi(FisDurumu.KALITE_BEKLIYOR, t))));
        gunluk.ekle(new GunlukFiyat(TESLIM, "ANA_CITLAK_1", tlKg("280.00")));

        IsKuraliIhlali h = assertThrows(IsKuraliIhlali.class, () -> akis.onizle(1));
        assertEquals(IsKuraliKodu.FIS_FIYAT_BEKLEMIYOR, h.kod());
    }

    @Test
    void olmayanFis() {
        IsKuraliIhlali h = assertThrows(IsKuraliIhlali.class, () -> akis.fiyatlandir(99));
        assertEquals(IsKuraliKodu.FIS_BULUNAMADI, h.kod());
    }

    // --- Durum makinesinin "—" hücreleri: fiyatlandırma yalnızca "Kalite Belirlendi"deki fişe ---

    @Test
    void tartildiKaliteBekliyorVeOdemeyeHazirFisFiyatlandirilamaz_hicbirSeyYazilmaz() {
        LocalDateTime t = TESLIM.atTime(9, 15);
        FisDurumu[][] durumlar = {
            {FisDurumu.TARTILDI},
            {FisDurumu.TARTILDI, FisDurumu.KALITE_BEKLIYOR},
            {FisDurumu.TARTILDI, FisDurumu.KALITE_BEKLIYOR, FisDurumu.KALITE_BELIRLENDI, FisDurumu.FIYATLANDI,
                FisDurumu.ODEMEYE_HAZIR},
        };
        gunluk.ekle(new GunlukFiyat(TESLIM, "ANA_CITLAK_1", tlKg("280.00")));
        long id = 0;
        for (FisDurumu[] gecmis : durumlar) {
            id++;
            List<DurumKaydi> kayitlar = new ArrayList<>();
            for (FisDurumu d : gecmis) {
                kayitlar.add(new DurumKaydi(d, t));
            }
            fisler.ekle(new KantarFisi(id, 1, t, Optional.empty(), kg("2000"), kg("10"), kg("1990"), kayitlar));
            long fisId = id;

            IsKuraliIhlali h = assertThrows(IsKuraliIhlali.class, () -> akis.fiyatlandir(fisId));

            assertEquals(IsKuraliKodu.FIS_FIYAT_BEKLEMIYOR, h.kod(), gecmis[gecmis.length - 1].name());
            assertTrue(fisFiyatlari.liste.isEmpty());
            assertEquals(gecmis[gecmis.length - 1], fisler.bul(fisId).orElseThrow().durum());
        }
    }
}
