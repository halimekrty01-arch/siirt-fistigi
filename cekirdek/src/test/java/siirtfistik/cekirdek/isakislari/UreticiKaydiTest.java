package siirtfistik.cekirdek.isakislari;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.KimlikNo;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.KayitTuru;
import siirtfistik.cekirdek.model.Uretici;

/** Üretici kaydı iş akışı; veritabanı yerine testin kendi basit kayıt listesiyle (K9). */
class UreticiKaydiTest {

    /** Testlik kayıt deposu: yalnızca bir liste. */
    private static final class ListeKayitlari implements IUreticiKayitlari {
        final List<Uretici> liste = new ArrayList<>();

        @Override public long yeniId() { return liste.size() + 1; }
        @Override public void ekle(Uretici u) { liste.add(u); }
        @Override public void guncelle(Uretici u) {
            if (liste.stream().noneMatch(e -> e.id() == u.id())) { throw new IllegalArgumentException(); }
            liste.replaceAll(e -> e.id() == u.id() ? u : e);
        }
        @Override public Optional<Uretici> bul(long id) { return liste.stream().filter(u -> u.id() == id).findFirst(); }
        @Override public Optional<Uretici> kimlikNoIleBul(KimlikNo k) { return liste.stream().filter(u -> u.kimlikNo().equals(k)).findFirst(); }
        @Override public List<Uretici> hepsi() { return List.copyOf(liste); }
    }

    private final ListeKayitlari kayitlar = new ListeKayitlari();
    private final UreticiKaydi akis = new UreticiKaydi(kayitlar);

    private static YeniUretici yeni(String ad, String kimlik, String telefon, String iban) {
        return new YeniUretici(ad, kimlik, KayitTuru.URETICI, telefon, " Kurtalan ", iban);
    }

    @Test
    void gecerliKayitEklenir() {
        Uretici u = akis.kaydet(yeni("  Ahmet Yılmaz ", "10000000146", "0532 123 45 67", "TR469999900000000000001001"));

        assertEquals(1, u.id());
        assertEquals("Ahmet Yılmaz", u.adSoyad());
        assertEquals(Optional.of("Kurtalan"), u.koyBolge());
        assertEquals("5321234567", u.telefon().orElseThrow().deger());
        assertEquals(List.of(u), kayitlar.hepsi());
    }

    @Test
    void isteğeBagliAlanlarBosBirakilabilir() {
        Uretici u = akis.kaydet(yeni("Ayşe Demir", "10000000214", "  ", null));

        assertTrue(u.telefon().isEmpty());
        assertTrue(u.iban().isEmpty());
    }

    @Test
    void ayniKimlikIkinciKezKaydedilemez() {
        akis.kaydet(yeni("Ahmet Yılmaz", "10000000146", null, null));

        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class,
                () -> akis.kaydet(yeni("Başka Biri", "100 0000 0146", null, null)));

        assertEquals(IsKuraliKodu.KIMLIK_NO_ZATEN_KAYITLI, ihlal.kod());
        assertEquals(1, kayitlar.hepsi().size());   // ikinci kayıt eklenmedi
    }

    @Test
    void hataliAlandaHicbirSeyEklenmez() {
        assertThrows(IsKuraliIhlali.class,
                () -> akis.kaydet(yeni("Ahmet Yılmaz", "10000000146", null, "TR479999900000000000001001")));
        assertTrue(kayitlar.hepsi().isEmpty());
    }

    @Test
    void adSoyadBosOlamaz() {
        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class,
                () -> akis.kaydet(yeni("   ", "10000000146", null, null)));
        assertEquals(IsKuraliKodu.AD_SOYAD_BOS, ihlal.kod());
    }

    // --- Gİ-02: güncelleme (K47) ---

    private Uretici kayitli() {
        return akis.kaydet(yeni("Ahmet Yılmaz", "10000000146", "0532 123 45 67", "TR469999900000000000001001"));
    }

    private static UreticiDegisikligi degisiklik(String ad, String telefon, boolean ibanDegisir, String iban) {
        return new UreticiDegisikligi(ad, KayitTuru.ORTAK, telefon, "Baykan", ibanDegisir, iban);
    }

    @Test
    void gi02_guncellenenBilgiKaydedilir_kimlikVeNumaraDegismez() {
        Uretici eski = kayitli();

        UreticiGuncellemesi sonuc = akis.guncelle(eski.id(),
                degisiklik(" Ahmet Yılmaz Kaya ", "0533 000 00 02", true, "TR199999900000000000001002"));

        assertEquals(eski, sonuc.eski());
        Uretici yeni = sonuc.yeni();
        assertEquals(eski.id(), yeni.id());
        assertEquals(eski.kimlikNo(), yeni.kimlikNo());
        assertEquals("Ahmet Yılmaz Kaya", yeni.adSoyad());
        assertEquals(KayitTuru.ORTAK, yeni.kayitTuru());
        assertEquals("5330000002", yeni.telefon().orElseThrow().deger());
        assertEquals(Optional.of("Baykan"), yeni.koyBolge());
        assertEquals("TR199999900000000000001002", yeni.iban().orElseThrow().deger());
        assertEquals(List.of(yeni), kayitlar.hepsi());
    }

    @Test
    void gi02_ibanDegismezIseAynenKalir() {
        Uretici eski = kayitli();
        Uretici yeni = akis.guncelle(eski.id(), degisiklik("Ahmet Yılmaz", null, false, null)).yeni();
        assertEquals(eski.iban(), yeni.iban());
        assertTrue(yeni.telefon().isEmpty());   // telefon formda boş → silindi
    }

    @Test
    void gi02_ibanDegisirVeBosIseSilinir() {
        Uretici eski = kayitli();
        assertTrue(akis.guncelle(eski.id(), degisiklik("Ahmet Yılmaz", null, true, "  ")).yeni().iban().isEmpty());
    }

    @Test
    void gi02_olmayanUreticiGuncellenemez() {
        IsKuraliIhlali ihlal = assertThrows(IsKuraliIhlali.class,
                () -> akis.guncelle(9, degisiklik("Biri", null, false, null)));
        assertEquals(IsKuraliKodu.URETICI_BULUNAMADI, ihlal.kod());
    }

    @Test
    void gi02_kuralCignenirseHicbirSeyDegismez() {
        Uretici eski = kayitli();

        assertEquals(IsKuraliKodu.AD_SOYAD_BOS, assertThrows(IsKuraliIhlali.class,
                () -> akis.guncelle(eski.id(), degisiklik(" ", null, false, null))).kod());
        assertThrows(IsKuraliIhlali.class,
                () -> akis.guncelle(eski.id(), degisiklik("Ahmet", null, true, "TR479999900000000000001001")));
        assertThrows(IsKuraliIhlali.class,
                () -> akis.guncelle(eski.id(), degisiklik("Ahmet", "0212 000 00 00", false, null)));

        assertEquals(List.of(eski), kayitlar.hepsi());
    }
}
