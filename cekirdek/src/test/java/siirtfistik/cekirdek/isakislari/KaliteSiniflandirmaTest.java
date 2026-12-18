package siirtfistik.cekirdek.isakislari;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.hesaplayicilar.NetAgirlikSonucu;
import siirtfistik.cekirdek.kayitlar.IDepoGirisiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteAnaliziKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteSinifiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.DepoGirisi;
import siirtfistik.cekirdek.model.DurumKaydi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.KaliteAnalizi;
import siirtfistik.cekirdek.model.KaliteSinifi;
import siirtfistik.cekirdek.model.KantarFisi;

/** Kalite iş akışı; sabit saat (K7) ve testin kendi basit kayıt listeleriyle. */
class KaliteSiniflandirmaTest {

    private static final ZoneId BOLGE = ZoneOffset.ofHours(3);
    private static final LocalDateTime TARTIM = LocalDateTime.of(2026, 9, 10, 9, 15);
    private static final LocalDateTime SIMDI = LocalDateTime.of(2026, 9, 10, 11, 0, 30);

    private static final class FisListesi implements IKantarFisiKayitlari {
        final List<KantarFisi> liste = new ArrayList<>();
        @Override public long yeniId() { return liste.size() + 1; }
        @Override public void ekle(KantarFisi f) { liste.add(f); }
        @Override public void guncelle(KantarFisi f) { liste.replaceAll(e -> e.id() == f.id() ? f : e); }
        @Override public Optional<KantarFisi> bul(long id) { return liste.stream().filter(f -> f.id() == id).findFirst(); }
        @Override public List<KantarFisi> ureticininFisleri(long u) { return liste.stream().filter(f -> f.ureticiId() == u).toList(); }
        @Override public List<KantarFisi> hepsi() { return List.copyOf(liste); }
    }

    private static final class SinifListesi implements IKaliteSinifiKayitlari {
        final List<KaliteSinifi> liste = new ArrayList<>(List.of(
                new KaliteSinifi("ANA_CITLAK_1", "1. Sınıf Ana Çıtlak", true),
                new KaliteSinifi("ESKI", "Kaldırılmış sınıf", false)));
        @Override public void ekle(KaliteSinifi s) { liste.add(s); }
        @Override public Optional<KaliteSinifi> bul(String k) { return liste.stream().filter(s -> s.kod().equals(k)).findFirst(); }
        @Override public List<KaliteSinifi> hepsi() { return List.copyOf(liste); }
    }

    private static final class AnalizListesi implements IKaliteAnaliziKayitlari {
        final List<KaliteAnalizi> liste = new ArrayList<>();
        @Override public void ekle(KaliteAnalizi a) { liste.add(a); }
        @Override public Optional<KaliteAnalizi> fisinAnalizi(long f) { return liste.stream().filter(a -> a.fisId() == f).findFirst(); }
        @Override public List<KaliteAnalizi> hepsi() { return List.copyOf(liste); }
    }

    /** Bellekteki depo girişleri; diğer iş akışı testleri de kullanır. */
    static final class GirisListesi implements IDepoGirisiKayitlari {
        final List<DepoGirisi> liste = new ArrayList<>();
        @Override public long yeniId() { return liste.size() + 1; }
        @Override public void ekle(DepoGirisi g) { liste.add(g); }
        @Override public Optional<DepoGirisi> fisinGirisi(long fisId) {
            return liste.stream().filter(g -> g.fisId() == fisId).findFirst();
        }
        @Override public List<DepoGirisi> hepsi() { return List.copyOf(liste); }
    }

    private final FisListesi fisler = new FisListesi();
    private final AnalizListesi analizler = new AnalizListesi();
    private final GirisListesi girisler = new GirisListesi();
    private final IslemSayaci islem = new IslemSayaci();
    private final KaliteSiniflandirma akis = new KaliteSiniflandirma(fisler, new SinifListesi(), analizler, girisler,
            Clock.fixed(SIMDI.atZone(BOLGE).toInstant(), BOLGE), islem);

    private static Agirlik kg(String s) {
        return Agirlik.kg(new BigDecimal(s));
    }

    private static Oran yuzde(String s) {
        return Oran.yuzde(new BigDecimal(s));
    }

    /** Gİ-05 kabul örneğinin fişi, "Kalite Bekliyor" durumunda. */
    private KantarFisi bekleyenFis() {
        KantarFisi f = new KantarFisi(1, 1, TARTIM, Optional.empty(), kg("1250.500"), kg("15.933"), kg("1234.567"),
                List.of(new DurumKaydi(FisDurumu.TARTILDI, TARTIM), new DurumKaydi(FisDurumu.KALITE_BEKLIYOR, TARTIM)));
        fisler.ekle(f);
        return f;
    }

    private static YeniKaliteAnalizi girdi(String sinif, String nem, String ym) {
        return new YeniKaliteAnalizi(1, sinif, yuzde(nem), yuzde(ym));
    }

    @Test
    void kabulOrnegi_gi05_kesinNetVeKaliteBelirlendi() {
        bekleyenFis();

        KaliteSonucu sonuc = akis.kaydet(girdi(" ANA_CITLAK_1 ", "12.50", "2"));

        KaliteAnalizi a = sonuc.analiz();
        assertEquals(kg("154.321"), a.nemDusumu());
        assertEquals(kg("24.691"), a.yabanciMaddeDusumu());
        assertEquals(kg("1055.555"), a.net());
        assertEquals("ANA_CITLAK_1", a.kaliteSinifiKodu());
        assertEquals(LocalDateTime.of(2026, 9, 10, 11, 0, 30), a.zaman());
        assertEquals(FisDurumu.KALITE_BELIRLENDI, sonuc.fis().durum());
        assertEquals(FisDurumu.KALITE_BELIRLENDI, fisler.bul(1).orElseThrow().durum());   // kayıtta da ilerledi
        assertEquals(List.of(a), analizler.hepsi());
        assertEquals(1, islem.sayi());   // analiz + fiş + depo girişi tek işlemde (K43)
    }

    @Test
    void kabulOrnegi_gi19_stok0iken1055_555kgFisDepoyaGirer() {
        bekleyenFis();

        KaliteSonucu sonuc = akis.kaydet(girdi("ANA_CITLAK_1", "12.50", "2"));

        DepoGirisi g = sonuc.depoGirisi();
        assertEquals(List.of(g), girisler.hepsi());
        assertEquals(kg("1055.555"), g.miktar());
        assertEquals("ANA_CITLAK_1", g.kaliteSinifiKodu());
        assertEquals(1, g.fisId());
        assertEquals(TARTIM.toLocalDate(), g.tarih());
    }

    @Test
    void depoGirisTarihi_analizGunuDegilTeslimGunu() {
        LocalDateTime gece = LocalDateTime.of(2026, 9, 9, 23, 50);
        fisler.ekle(new KantarFisi(1, 1, gece, Optional.empty(), kg("1250.500"), kg("15.933"), kg("1234.567"),
                List.of(new DurumKaydi(FisDurumu.TARTILDI, gece), new DurumKaydi(FisDurumu.KALITE_BEKLIYOR, gece))));

        akis.kaydet(girdi("ANA_CITLAK_1", "12.50", "2"));

        assertEquals(gece.toLocalDate(), girisler.hepsi().get(0).tarih());
    }

    @Test
    void ayniFisIkinciKezDepoyaGirmez() {
        bekleyenFis();
        akis.kaydet(girdi("ANA_CITLAK_1", "12.50", "2"));

        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class, () -> akis.kaydet(girdi("ANA_CITLAK_1", "12.50", "2")));

        assertEquals(IsKuraliKodu.FIS_KALITE_BEKLEMIYOR, ihlal.kod());
        assertEquals(1, girisler.hepsi().size());
    }

    @Test
    void onizlemeHesaplarAmaKaydetmez() {
        bekleyenFis();

        NetAgirlikSonucu s = akis.onizle(1, yuzde("12.50"), yuzde("2"));

        assertEquals(0, islem.sayi());
        assertEquals(kg("1055.555"), s.net());
        assertTrue(analizler.hepsi().isEmpty());
        assertTrue(girisler.hepsi().isEmpty());
        assertEquals(FisDurumu.KALITE_BEKLIYOR, fisler.bul(1).orElseThrow().durum());
    }

    @Test
    void ikinciAnalizGirilemez() {
        bekleyenFis();
        akis.kaydet(girdi("ANA_CITLAK_1", "12.50", "2"));

        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class,
                () -> akis.kaydet(girdi("ANA_CITLAK_1", "5", "1")));

        assertEquals(IsKuraliKodu.FIS_KALITE_BEKLEMIYOR, ihlal.kod());
        assertEquals(1, analizler.hepsi().size());
    }

    @Test
    void pasifYaDaOlmayanSinifSecilemez_hicbirSeyYazilmaz() {
        bekleyenFis();

        for (String kod : new String[] {"ESKI", "YOK", ""}) {
            IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class, () -> akis.kaydet(girdi(kod, "12.50", "2")));
            assertEquals(IsKuraliKodu.KALITE_SINIFI_BULUNAMADI, ihlal.kod());
        }
        assertTrue(analizler.hepsi().isEmpty());
        assertTrue(girisler.hepsi().isEmpty());
        assertEquals(FisDurumu.KALITE_BEKLIYOR, fisler.bul(1).orElseThrow().durum());
    }

    @Test
    void netSifirsaHicbirSeyYazilmaz() {
        bekleyenFis();

        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class,
                () -> akis.kaydet(girdi("ANA_CITLAK_1", "60", "40")));

        assertEquals(IsKuraliKodu.NET_AGIRLIK_SIFIR_VEYA_EKSI, ihlal.kod());
        assertTrue(analizler.hepsi().isEmpty());
        assertTrue(girisler.hepsi().isEmpty());
        assertEquals(FisDurumu.KALITE_BEKLIYOR, fisler.bul(1).orElseThrow().durum());
    }

    @Test
    void olmayanFis() {
        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class,
                () -> akis.kaydet(girdi("ANA_CITLAK_1", "1", "1")));
        assertEquals(IsKuraliKodu.FIS_BULUNAMADI, ihlal.kod());
    }

    // --- Durum makinesinin "—" hücreleri: analiz yalnızca "Kalite Bekliyor"daki fişe (DURUM_VE_SOZLESMELER) ---

    private void durumdakiFis(FisDurumu... gecmis) {
        List<DurumKaydi> kayitlar = new ArrayList<>();
        for (FisDurumu d : gecmis) {
            kayitlar.add(new DurumKaydi(d, TARTIM));
        }
        fisler.ekle(new KantarFisi(1, 1, TARTIM, Optional.empty(), kg("1250.500"), kg("15.933"), kg("1234.567"), kayitlar));
    }

    @Test
    void tartildiFiyatlandiVeOdemeyeHazirFiseAnalizGirilemez_hicbirSeyYazilmaz() {
        FisDurumu[][] durumlar = {
            {FisDurumu.TARTILDI},
            {FisDurumu.TARTILDI, FisDurumu.KALITE_BEKLIYOR, FisDurumu.KALITE_BELIRLENDI, FisDurumu.FIYATLANDI},
            {FisDurumu.TARTILDI, FisDurumu.KALITE_BEKLIYOR, FisDurumu.KALITE_BELIRLENDI, FisDurumu.FIYATLANDI,
                FisDurumu.ODEMEYE_HAZIR},
        };
        for (FisDurumu[] gecmis : durumlar) {
            fisler.liste.clear();
            durumdakiFis(gecmis);

            IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class, () -> akis.kaydet(girdi("ANA_CITLAK_1", "12.50", "2")));

            assertEquals(IsKuraliKodu.FIS_KALITE_BEKLEMIYOR, ihlal.kod(), gecmis[gecmis.length - 1].name());
            assertTrue(analizler.hepsi().isEmpty());
            assertTrue(girisler.hepsi().isEmpty());
            assertEquals(gecmis[gecmis.length - 1], fisler.bul(1).orElseThrow().durum());
        }
    }
}
