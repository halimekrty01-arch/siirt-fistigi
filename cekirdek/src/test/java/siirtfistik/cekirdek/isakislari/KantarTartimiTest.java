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
import siirtfistik.cekirdek.degerler.KimlikNo;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.DurumKaydi;
import siirtfistik.cekirdek.model.FisDurumu;
import siirtfistik.cekirdek.model.KantarFisi;
import siirtfistik.cekirdek.model.KayitTuru;
import siirtfistik.cekirdek.model.Uretici;

/** Kantar tartımı iş akışı; sabit saat (K7) ve testin kendi basit kayıt listeleriyle. */
class KantarTartimiTest {

    private static final ZoneId BOLGE = ZoneOffset.ofHours(3);
    private static final LocalDateTime SIMDI = LocalDateTime.of(2026, 9, 10, 14, 30, 15, 999_000_000);

    private static final class FisListesi implements IKantarFisiKayitlari {
        final List<KantarFisi> liste = new ArrayList<>();
        @Override public long yeniId() { return liste.size() + 1; }
        @Override public void ekle(KantarFisi f) { liste.add(f); }
        @Override public void guncelle(KantarFisi f) { liste.replaceAll(e -> e.id() == f.id() ? f : e); }
        @Override public Optional<KantarFisi> bul(long id) { return liste.stream().filter(f -> f.id() == id).findFirst(); }
        @Override public List<KantarFisi> ureticininFisleri(long u) { return liste.stream().filter(f -> f.ureticiId() == u).toList(); }
        @Override public List<KantarFisi> hepsi() { return List.copyOf(liste); }
    }

    private static final class TekUretici implements IUreticiKayitlari {
        @Override public void guncelle(Uretici x) { throw new UnsupportedOperationException(); }
        final Uretici u = new Uretici(1, "Ahmet Yılmaz", KimlikNo.ayristir("10000000146"), KayitTuru.URETICI,
                Optional.empty(), Optional.empty(), Optional.empty());
        @Override public long yeniId() { return 2; }
        @Override public void ekle(Uretici x) { throw new UnsupportedOperationException(); }
        @Override public Optional<Uretici> bul(long id) { return id == 1 ? Optional.of(u) : Optional.empty(); }
        @Override public Optional<Uretici> kimlikNoIleBul(KimlikNo k) { return Optional.empty(); }
        @Override public List<Uretici> hepsi() { return List.of(u); }
    }

    private final FisListesi fisler = new FisListesi();

    private KantarTartimi akis(LocalDateTime an) {
        Clock saat = Clock.fixed(an.atZone(BOLGE).toInstant(), BOLGE);
        return new KantarTartimi(fisler, new TekUretici(), saat);
    }

    private static Agirlik kg(String s) {
        return Agirlik.kg(new BigDecimal(s));
    }

    @Test
    void kabulOrnegi_tartimNetiHesaplanirKaliteBekliyorOlarakKaydedilir() {
        TartimSonucu sonuc = akis(SIMDI).tart(new YeniTartim(1, kg("1250.500"), kg("15.933"), " 56 ABC 123 "));

        KantarFisi fis = sonuc.fis();
        assertEquals(kg("1234.567"), fis.tartimNeti());
        assertEquals(LocalDateTime.of(2026, 9, 10, 14, 30, 15), fis.tartimZamani());   // saniyeye kırpıldı
        assertEquals(Optional.of("56 ABC 123"), fis.plakaVeyaPartiNo());
        assertEquals(List.of(new DurumKaydi(FisDurumu.TARTILDI, fis.tartimZamani()),
                new DurumKaydi(FisDurumu.KALITE_BEKLIYOR, fis.tartimZamani())), fis.durumGecmisi());
        assertEquals(List.of(fis), fisler.hepsi());
        assertEquals(0, sonuc.ayniGunOncekiTartimSayisi());
    }

    @Test
    void ayniGunIkinciTartimAyriFisOlurVeSayilir() {
        akis(SIMDI.minusDays(1)).tart(new YeniTartim(1, kg("500"), kg("5"), null));   // dün
        akis(SIMDI.withHour(9)).tart(new YeniTartim(1, kg("600"), kg("6"), null));    // bu sabah

        TartimSonucu ikinci = akis(SIMDI).tart(new YeniTartim(1, kg("400"), kg("4"), ""));

        assertEquals(1, ikinci.ayniGunOncekiTartimSayisi());
        assertEquals(3, fisler.hepsi().size());
        assertTrue(ikinci.fis().plakaVeyaPartiNo().isEmpty());
        assertEquals(2, akis(SIMDI).bugunkuTartimSayisi(1));
    }

    @Test
    void kayitsizUreticiyeFisKesilmez() {
        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class,
                () -> akis(SIMDI).tart(new YeniTartim(99, kg("100"), kg("1"), null)));

        assertEquals(IsKuraliKodu.URETICI_BULUNAMADI, ihlal.kod());
        assertTrue(fisler.hepsi().isEmpty());
    }

    @Test
    void gi22_daraBruttenBuyukseFisKaydedilmez() {
        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class,
                () -> akis(SIMDI).tart(new YeniTartim(1, kg("100"), kg("150"), null)));

        assertEquals(IsKuraliKodu.DARA_BRUTTEN_BUYUK_VEYA_ESIT, ihlal.kod());
        assertTrue(fisler.hepsi().isEmpty());
    }
}
