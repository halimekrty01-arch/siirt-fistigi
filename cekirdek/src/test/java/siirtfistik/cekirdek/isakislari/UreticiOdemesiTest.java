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
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.BirimFiyat;
import siirtfistik.cekirdek.degerler.KimlikNo;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.hesaplayicilar.AcikAvans;
import siirtfistik.cekirdek.kayitlar.IAvansKayitlari;
import siirtfistik.cekirdek.kayitlar.IKesintiParametresiKayitlari;
import siirtfistik.cekirdek.kayitlar.IOdemeKayitlari;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.Avans;
import siirtfistik.cekirdek.model.DurumKaydi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.FisFiyati;
import siirtfistik.cekirdek.model.KantarFisi;
import siirtfistik.cekirdek.model.KayitTuru;
import siirtfistik.cekirdek.model.KesintiParametresi;
import siirtfistik.cekirdek.model.Odeme;
import siirtfistik.cekirdek.model.Odeme.AvansMahsubu;
import siirtfistik.cekirdek.model.Uretici;

/** Ödeme iş akışı (Gİ-15, Gİ-16, Gİ-17; K39); sabit saat (K7). */
class UreticiOdemesiTest {

    private static final ZoneId BOLGE = ZoneOffset.ofHours(3);
    private static final LocalDate BUGUN = LocalDate.of(2026, 9, 20);
    private static final LocalDateTime SIMDI = BUGUN.atTime(15, 30, 5);

    static final class TekUretici implements IUreticiKayitlari {
        @Override public void guncelle(Uretici x) { throw new UnsupportedOperationException(); }
        final Uretici u = new Uretici(1, "Mehmet Demir", KimlikNo.ayristir("10000000382"), KayitTuru.URETICI,
                Optional.empty(), Optional.empty(), Optional.empty());
        @Override public long yeniId() { return 2; }
        @Override public void ekle(Uretici x) { throw new UnsupportedOperationException(); }
        @Override public Optional<Uretici> bul(long id) { return id == 1 ? Optional.of(u) : Optional.empty(); }
        @Override public Optional<Uretici> kimlikNoIleBul(KimlikNo k) { return Optional.empty(); }
        @Override public List<Uretici> hepsi() { return List.of(u); }
    }

    static final class Avanslar implements IAvansKayitlari {
        final List<Avans> liste = new ArrayList<>();
        @Override public long yeniId() { return liste.size() + 1; }
        @Override public void ekle(Avans a) { liste.add(a); }
        @Override public List<Avans> ureticininAvanslari(long u) {
            return liste.stream().filter(a -> a.ureticiId() == u).sorted(Comparator.comparing(Avans::verilisTarihi)).toList();
        }
        @Override public List<Avans> hepsi() { return List.copyOf(liste); }
    }

    static final class Odemeler implements IOdemeKayitlari {
        final List<Odeme> liste = new ArrayList<>();
        @Override public long yeniId() { return liste.size() + 1; }
        @Override public void ekle(Odeme o) { liste.add(o); }
        @Override public List<Odeme> ureticininOdemeleri(long u) { return liste.stream().filter(o -> o.ureticiId() == u).toList(); }
        @Override public List<Odeme> hepsi() { return List.copyOf(liste); }
    }

    static final class Kesintiler implements IKesintiParametresiKayitlari {
        final List<KesintiParametresi> liste = new ArrayList<>();
        @Override public long yeniId() { return liste.size() + 1; }
        @Override public void ekle(KesintiParametresi p) { liste.add(p); }
        @Override public void guncelle(KesintiParametresi p) { throw new UnsupportedOperationException(); }
        @Override public Optional<KesintiParametresi> bul(long id) { return Optional.empty(); }
        @Override public List<KesintiParametresi> hepsi() { return List.copyOf(liste); }
    }

    private final FiyatTestKayitlari.Fisler fisler = new FiyatTestKayitlari.Fisler();
    private final FiyatTestKayitlari.FisFiyatlari fisFiyatlari = new FiyatTestKayitlari.FisFiyatlari();
    private final Avanslar avanslar = new Avanslar();
    private final Odemeler odemeler = new Odemeler();
    private final Kesintiler kesintiler = new Kesintiler();
    private final IslemSayaci islem = new IslemSayaci();
    private final UreticiOdemesi akis = new UreticiOdemesi(new TekUretici(), fisler, fisFiyatlari, kesintiler,
            new AvansDurumu(new TekUretici(), avanslar, odemeler), odemeler, Clock.fixed(SIMDI.atZone(BOLGE).toInstant(), BOLGE), islem);

    private static Para tl(String s) {
        return Para.tl(new BigDecimal(s));
    }

    private static Agirlik kg(String s) {
        return Agirlik.kg(new BigDecimal(s));
    }

    /** Verilen duruma kadar ilerlemiş fiş; FIYATLANDI ise tutarıyla fiyat kaydı da. */
    private void fis(long id, FisDurumu durum, String tutar) {
        LocalDateTime t = BUGUN.minusDays(5).atTime(9, 0);
        List<DurumKaydi> gecmis = new ArrayList<>();
        for (FisDurumu d : FisDurumu.values()) {
            gecmis.add(new DurumKaydi(d, t));
            if (d == durum) {
                break;
            }
        }
        fisler.ekle(new KantarFisi(id, 1, t, Optional.empty(), kg("1000"), kg("10"), kg("990"), gecmis));
        if (tutar != null) {
            fisFiyatlari.ekle(new FisFiyati(id, t, t.toLocalDate(), "A", kg("990"), BirimFiyat.tlKg(new BigDecimal("1")), tl(tutar)));
        }
    }

    private void avans(String tutar, LocalDate tarih) {
        avanslar.ekle(new Avans(avanslar.yeniId(), 1, tarih, tl(tutar)));
    }

    private static IsKuraliKodu hata(Runnable r) {
        return assertThrows(IsKuraliIhlali.class, r::run).kod();
    }

    @Test
    void kabulOrnegi_gi16_ucundanUca_ikinciOdemedeKalanAvansDusulur() {
        fis(1, FisDurumu.FIYATLANDI, "5000");
        fis(2, FisDurumu.FIYATLANDI, "3000");
        fis(3, FisDurumu.KALITE_BEKLIYOR, null);
        avans("6000", LocalDate.of(2026, 3, 10));
        avans("4000", LocalDate.of(2026, 5, 15));

        OdemeSonucu ilk = akis.kaydet(1);

        Odeme o = ilk.odeme();
        assertEquals(List.of(1L, 2L), o.fisIdleri());
        assertEquals(tl("8000"), o.odemeBrutu());
        assertEquals(List.of(new AvansMahsubu(1, tl("6000")), new AvansMahsubu(2, tl("2000"))), o.avansMahsuplari());
        assertEquals(Para.SIFIR, o.netOdeme());
        assertEquals(BUGUN, o.odemeTarihi());
        assertEquals(FisDurumu.ODEMEYE_HAZIR, fisler.bul(1).orElseThrow().durum());
        assertEquals(FisDurumu.ODEMEYE_HAZIR, fisler.bul(2).orElseThrow().durum());
        assertEquals(FisDurumu.KALITE_BEKLIYOR, fisler.bul(3).orElseThrow().durum());
        assertEquals(tl("2000"), new AvansDurumu(new TekUretici(), avanslar, odemeler).acikAvansToplami(1));
        // Kapanan Mart avansı listeden çıkar (0 TL ile kalmaz); yalnız Mayıs'ın 2000'i açık.
        assertEquals(List.of(new AcikAvans(2, LocalDate.of(2026, 5, 15), tl("2000"))),
                new AvansDurumu(new TekUretici(), avanslar, odemeler).acikAvanslar(1));

        // Fiş #3 sonradan fiyatlanır; ikinci ödemede Mayıs avansının kalanı (2000) düşülür.
        fisler.guncelle(ilerlet(3));
        fisFiyatlari.ekle(new FisFiyati(3, SIMDI, BUGUN, "A", kg("990"), BirimFiyat.tlKg(new BigDecimal("1")), tl("2500")));

        Odeme ikinci = akis.kaydet(1).odeme();
        assertEquals(List.of(3L), ikinci.fisIdleri());
        assertEquals(List.of(new AvansMahsubu(2, tl("2000"))), ikinci.avansMahsuplari());
        assertEquals(tl("500"), ikinci.netOdeme());
        assertEquals(Para.SIFIR, new AvansDurumu(new TekUretici(), avanslar, odemeler).acikAvansToplami(1));
        assertEquals(List.of(), new AvansDurumu(new TekUretici(), avanslar, odemeler).acikAvanslar(1));
    }

    private KantarFisi ilerlet(long id) {
        KantarFisi f = fisler.bul(id).orElseThrow();
        List<DurumKaydi> g = new ArrayList<>(f.durumGecmisi());
        g.add(new DurumKaydi(FisDurumu.KALITE_BELIRLENDI, SIMDI));
        g.add(new DurumKaydi(FisDurumu.FIYATLANDI, SIMDI));
        return new KantarFisi(f.id(), f.ureticiId(), f.tartimZamani(), f.plakaVeyaPartiNo(), f.brut(), f.dara(),
                f.tartimNeti(), g);
    }

    @Test
    void kabulOrnegi_gi17_odenenFisIkinciKezOdenmez_netSifirdaDaKayitOlusur() {
        fis(1, FisDurumu.FIYATLANDI, "100");
        avans("500", BUGUN.minusDays(30));

        Odeme o = akis.kaydet(1).odeme();
        assertEquals(Para.SIFIR, o.netOdeme());
        assertEquals(1, odemeler.liste.size());
        assertEquals(1, islem.sayi());   // ödeme + fişler tek işlemde (K43)

        assertEquals(IsKuraliKodu.ODENECEK_FIS_YOK, hata(() -> akis.kaydet(1)));
        assertEquals(IsKuraliKodu.ODENECEK_FIS_YOK, hata(() -> akis.onizle(1)));
        assertEquals(1, odemeler.liste.size());
    }

    @Test
    void onizleme_kaydetmez_durumDegismez() {
        fis(1, FisDurumu.FIYATLANDI, "1000");
        kesintiler.ekle(new KesintiParametresi(1, "Stopaj", Oran.yuzde(new BigDecimal("2")), BUGUN, Optional.empty()));

        assertEquals(tl("980.00"), akis.onizle(1).netOdeme());
        assertEquals(0, islem.sayi());
        assertTrue(odemeler.liste.isEmpty());
        assertEquals(FisDurumu.FIYATLANDI, fisler.bul(1).orElseThrow().durum());
    }

    @Test
    void kesintilerBrutuAsarsa_hicbirSeyYazilmaz() {
        fis(1, FisDurumu.FIYATLANDI, "1000");
        kesintiler.ekle(new KesintiParametresi(1, "A", Oran.yuzde(new BigDecimal("60")), BUGUN, Optional.empty()));
        kesintiler.ekle(new KesintiParametresi(2, "B", Oran.yuzde(new BigDecimal("50")), BUGUN, Optional.empty()));

        assertEquals(IsKuraliKodu.KESINTI_TOPLAMI_BRUTU_ASIYOR, hata(() -> akis.kaydet(1)));
        assertTrue(odemeler.liste.isEmpty());
        assertEquals(FisDurumu.FIYATLANDI, fisler.bul(1).orElseThrow().durum());
    }

    @Test
    void fiyatlanmamisFisler_odemeyeGirmez() {
        fis(1, FisDurumu.KALITE_BELIRLENDI, null);
        fis(2, FisDurumu.TARTILDI, null);

        assertEquals(IsKuraliKodu.ODENECEK_FIS_YOK, hata(() -> akis.kaydet(1)));
    }

    /** Ekrandaki "bu ödemeye girmeyen fişler" listesi: yalnızca fiyatını bekleyenler (K44). */
    @Test
    void odemeyeGirmeyenFisler_yalnizcaFiyatBekleyenler() {
        fis(1, FisDurumu.FIYATLANDI, "100.00");
        fis(2, FisDurumu.KALITE_BELIRLENDI, null);
        fis(3, FisDurumu.TARTILDI, null);
        fis(4, FisDurumu.ODEMEYE_HAZIR, "50.00");

        assertEquals(List.of(2L, 3L), akis.odemeyeGirmeyenFisler(1).stream().map(KantarFisi::id).toList());
    }

    @Test
    void olmayanUretici() {
        assertEquals(IsKuraliKodu.URETICI_BULUNAMADI, hata(() -> akis.onizle(9)));
        assertEquals(IsKuraliKodu.URETICI_BULUNAMADI, hata(() -> akis.odemeyeGirmeyenFisler(9)));
    }
}
