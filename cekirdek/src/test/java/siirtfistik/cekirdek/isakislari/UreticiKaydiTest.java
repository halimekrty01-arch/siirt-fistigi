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
}
