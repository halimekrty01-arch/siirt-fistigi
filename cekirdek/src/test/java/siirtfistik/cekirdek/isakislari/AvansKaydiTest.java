package siirtfistik.cekirdek.isakislari;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.KimlikNo;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.kayitlar.IAvansKayitlari;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.Avans;
import siirtfistik.cekirdek.model.KayitTuru;
import siirtfistik.cekirdek.model.Uretici;

/** "Avans ver" ve açık avans toplamı (Gİ-12; VARSAYIM S18); sabit saat (K7). */
class AvansKaydiTest {

    private static final ZoneId BOLGE = ZoneOffset.ofHours(3);
    private static final LocalDate BUGUN = LocalDate.of(2026, 9, 20);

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

    private static final class AvansListesi implements IAvansKayitlari {
        final List<Avans> liste = new ArrayList<>();
        @Override public long yeniId() { return liste.size() + 1; }
        @Override public void ekle(Avans a) { liste.add(a); }
        @Override public List<Avans> ureticininAvanslari(long u) {
            return liste.stream().filter(a -> a.ureticiId() == u).sorted(Comparator.comparing(Avans::verilisTarihi)).toList();
        }
        @Override public List<Avans> hepsi() { return List.copyOf(liste); }
    }

    private static final UreticiOdemesiTest.Odemeler BOS_ODEMELER = new UreticiOdemesiTest.Odemeler();

    private final AvansListesi avanslar = new AvansListesi();
    private final AvansKaydi akis = new AvansKaydi(new TekUretici(), avanslar,
            Clock.fixed(BUGUN.atTime(23, 59).atZone(BOLGE).toInstant(), BOLGE));

    private static Para tl(String s) {
        return Para.tl(new BigDecimal(s));
    }

    private static IsKuraliKodu hata(Runnable r) {
        return assertThrows(IsKuraliIhlali.class, r::run).kod();
    }

    @Test
    void kabulOrnegi_gi12_avansKaydedilir_acikToplamGorunur() {
        Avans mart = akis.kaydet(new YeniAvans(1, LocalDate.of(2026, 3, 10), tl("6000")));
        akis.kaydet(new YeniAvans(1, BUGUN, tl("4000.50")));

        assertEquals(new Avans(1, 1, LocalDate.of(2026, 3, 10), tl("6000")), mart);
        assertEquals(tl("10000.50"), new AvansDurumu(new TekUretici(), avanslar, BOS_ODEMELER).acikAvansToplami(1));
    }

    /** Olmayan üretici için "0 TL" değil, hata: "yok" ≠ 0 (K46; eskiden 0 dönüyordu). */
    @Test
    void olmayanUreticininAvansDurumuSorulamaz() {
        AvansDurumu durum = new AvansDurumu(new TekUretici(), avanslar, BOS_ODEMELER);
        assertEquals(IsKuraliKodu.URETICI_BULUNAMADI,
                assertThrows(IsKuraliIhlali.class, () -> durum.acikAvansToplami(2)).kod());
        assertEquals(IsKuraliKodu.URETICI_BULUNAMADI,
                assertThrows(IsKuraliIhlali.class, () -> durum.mahsupEdilenToplam(2)).kod());
    }

    @Test
    void kurallar_hicbirSeyYazilmaz() {
        assertEquals(IsKuraliKodu.URETICI_BULUNAMADI, hata(() -> akis.kaydet(new YeniAvans(9, BUGUN, tl("100")))));
        assertEquals(IsKuraliKodu.AVANS_TUTARI_GECERSIZ, hata(() -> akis.kaydet(new YeniAvans(1, BUGUN, tl("0")))));
        assertEquals(IsKuraliKodu.AVANS_TUTARI_GECERSIZ, hata(() -> akis.kaydet(new YeniAvans(1, BUGUN, tl("-5")))));
        assertEquals(IsKuraliKodu.AVANS_TARIHI_GELECEKTE,
                hata(() -> akis.kaydet(new YeniAvans(1, BUGUN.plusDays(1), tl("100")))));
        assertEquals(0, avanslar.liste.size());
    }
}
