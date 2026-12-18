package siirtfistik.cekirdek.isakislari;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.kayitlar.IKesintiParametresiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.KesintiParametresi;

/** Kesinti parametresi girişi ve bitirme (Gİ-13; K14, K38). */
class KesintiParametresiGirisiTest {

    private static final LocalDate OCAK_1 = LocalDate.of(2027, 1, 1);
    private static final LocalDate ARALIK_31 = LocalDate.of(2026, 12, 31);

    private static final class Liste implements IKesintiParametresiKayitlari {
        final List<KesintiParametresi> liste = new ArrayList<>();
        @Override public long yeniId() { return liste.size() + 1; }
        @Override public void ekle(KesintiParametresi p) { liste.add(p); }
        @Override public void guncelle(KesintiParametresi p) { liste.replaceAll(e -> e.id() == p.id() ? p : e); }
        @Override public Optional<KesintiParametresi> bul(long id) { return liste.stream().filter(p -> p.id() == id).findFirst(); }
        @Override public List<KesintiParametresi> hepsi() { return List.copyOf(liste); }
    }

    private final Liste kayitlar = new Liste();
    private final IslemSayaci islem = new IslemSayaci();
    private final KesintiParametresiGirisi akis = new KesintiParametresiGirisi(kayitlar, islem);

    private static YeniKesintiParametresi girdi(String tur, String oran, LocalDate bas, LocalDate bit) {
        return new YeniKesintiParametresi(tur, Oran.yuzde(new BigDecimal(oran)), bas, Optional.ofNullable(bit));
    }

    private static IsKuraliKodu hata(Runnable r) {
        return assertThrows(IsKuraliIhlali.class, r::run).kod();
    }

    @Test
    void kabulOrnegi_gi13_oranDegisimi_bitirSonraYeniOran() {
        KesintiParametresi eski = akis.gir(girdi(" Borsa tescil ", "0.20", LocalDate.of(2026, 1, 1), null));
        assertEquals("Borsa tescil", eski.tur());

        // Süresiz eski kayıt açıkken yeni oran çakışır.
        assertEquals(IsKuraliKodu.KESINTI_TARIH_CAKISMASI, hata(() -> akis.gir(girdi("Borsa tescil", "0.30", OCAK_1, null))));

        akis.bitir(eski.id(), ARALIK_31);
        akis.gir(girdi("Borsa tescil", "0.30", OCAK_1, null));

        assertEquals(2, kayitlar.liste.size());
        assertEquals(Optional.of(ARALIK_31), kayitlar.liste.get(0).bitis());
    }

    @Test
    void ucGunlerDahil_ayniGundeBitenVeBaslayanCakisir() {
        akis.gir(girdi("A", "1", LocalDate.of(2026, 1, 1), ARALIK_31));

        assertEquals(IsKuraliKodu.KESINTI_TARIH_CAKISMASI, hata(() -> akis.gir(girdi("A", "2", ARALIK_31, null))));
        akis.gir(girdi("A", "2", OCAK_1, null));
    }

    @Test
    void turKarsilastirmasi_buyukKucukHarfeDuyarsiz() {
        akis.gir(girdi("Stopaj", "2", OCAK_1, null));

        assertEquals(IsKuraliKodu.KESINTI_TARIH_CAKISMASI, hata(() -> akis.gir(girdi("STOPAJ", "1", OCAK_1, null))));
        assertEquals(IsKuraliKodu.KESINTI_TARIH_CAKISMASI, hata(() -> akis.gir(girdi("stopaj ", "1", OCAK_1.plusYears(1), null))));
    }

    @Test
    void farkliTurler_ayniTarihteBirlikteOlabilir() {
        akis.gir(girdi("Stopaj", "2", OCAK_1, null));
        akis.gir(girdi("Bağ-Kur", "1", OCAK_1, null));

        assertEquals(2, kayitlar.liste.size());
    }

    @Test
    void bosTurVeTersTarihler_reddedilir_hicbirSeyYazilmaz() {
        assertEquals(IsKuraliKodu.KESINTI_TURU_BOS, hata(() -> akis.gir(girdi("  ", "1", OCAK_1, null))));
        assertEquals(IsKuraliKodu.KESINTI_TURU_BOS, hata(() -> akis.gir(girdi(null, "1", OCAK_1, null))));
        assertEquals(IsKuraliKodu.KESINTI_TARIHLERI_GECERSIZ, hata(() -> akis.gir(girdi("A", "1", OCAK_1, ARALIK_31))));
        assertEquals(0, kayitlar.liste.size());
    }

    @Test
    void bitir_yalnizcaSuresizKayda_birKez_baslangictanSonra() {
        KesintiParametresi p = akis.gir(girdi("A", "1", OCAK_1, null));

        assertEquals(IsKuraliKodu.KESINTI_TARIHLERI_GECERSIZ, hata(() -> akis.bitir(p.id(), ARALIK_31)));
        akis.bitir(p.id(), OCAK_1); // tek günlük: başlangıç = bitiş
        assertEquals(IsKuraliKodu.KESINTI_ZATEN_BITMIS, hata(() -> akis.bitir(p.id(), OCAK_1.plusDays(5))));
        assertEquals(IsKuraliKodu.KESINTI_PARAMETRESI_BULUNAMADI, hata(() -> akis.bitir(99, OCAK_1)));
        assertEquals(Optional.of(OCAK_1), kayitlar.liste.get(0).bitis());
    }

    @Test
    void girVeBitirTekIslemde() {
        akis.gir(girdi("Stopaj", "2", LocalDate.of(2026, 1, 1), null));
        akis.bitir(1, LocalDate.of(2026, 6, 30));
        assertEquals(2, islem.sayi());   // her çağrı kendi işleminde: oku → denetle → yaz arasına yazma girmez (S32)
    }
}
