package siirtfistik.cekirdek.hesaplayicilar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.KesintiParametresi;
import siirtfistik.cekirdek.model.Odeme.KesintiSatiri;

/** Para kesintileri (Gİ-14; VARSAYIM S8, S9, S14). */
class KesintiHesaplayiciTest {

    private static final LocalDate GUN = LocalDate.of(2026, 9, 20);

    private static Para tl(String s) {
        return Para.tl(new BigDecimal(s));
    }

    private static Oran yuzde(String s) {
        return Oran.yuzde(new BigDecimal(s));
    }

    private static KesintiParametresi p(long id, String tur, String oran, LocalDate bas, LocalDate bit) {
        return new KesintiParametresi(id, tur, yuzde(oran), bas, Optional.ofNullable(bit));
    }

    @Test
    void kabulOrnegi_gi14_brutUzerindenBirKezYuvarlanir() {
        // 10,25 + 10,25 TL'lik iki fiş: fiş başına %2 = 0,205 → 0,21 + 0,21 = 0,42 olurdu.
        KesintiSonucu s = KesintiHesaplayici.hesapla(tl("20.50"), GUN,
                List.of(p(1, "Stopaj", "2", GUN.minusYears(1), null)));

        assertEquals(List.of(new KesintiSatiri("Stopaj", yuzde("2"), tl("0.41"))), s.satirlar());
        assertEquals(tl("0.41"), s.toplam());
        assertEquals(tl("20.09"), s.kalan());
    }

    @Test
    void kabulOrnegi_gi14_odemeGunununOraniUygulanir() {
        LocalDate ocak1 = LocalDate.of(2027, 1, 1);
        List<KesintiParametresi> l = List.of(
                p(1, "Borsa tescil", "0.20", LocalDate.of(2026, 1, 1), ocak1.minusDays(1)),
                p(2, "Borsa tescil", "0.30", ocak1, null));

        assertEquals(tl("300.00"), KesintiHesaplayici.hesapla(tl("100000"), LocalDate.of(2027, 1, 5), l).toplam());
        assertEquals(tl("200.00"), KesintiHesaplayici.hesapla(tl("100000"), LocalDate.of(2026, 12, 28), l).toplam());
    }

    @Test
    void baslangicVeBitisGunleriDahil() {
        KesintiParametresi k = p(1, "A", "1", GUN, GUN.plusDays(10));

        assertEquals(1, KesintiHesaplayici.hesapla(tl("100"), GUN, List.of(k)).satirlar().size());
        assertEquals(1, KesintiHesaplayici.hesapla(tl("100"), GUN.plusDays(10), List.of(k)).satirlar().size());
        assertEquals(0, KesintiHesaplayici.hesapla(tl("100"), GUN.minusDays(1), List.of(k)).satirlar().size());
        assertEquals(0, KesintiHesaplayici.hesapla(tl("100"), GUN.plusDays(11), List.of(k)).satirlar().size());
    }

    @Test
    void herKesintiBruttenHesaplanir_zincirlemeDegil() {
        KesintiSonucu s = KesintiHesaplayici.hesapla(tl("1000"), GUN, List.of(
                p(1, "A", "10", GUN, null), p(2, "B", "10", GUN, null)));

        assertEquals(tl("100.00"), s.satirlar().get(1).tutar()); // zincirleme olsaydı 90,00
        assertEquals(tl("800.00"), s.kalan());
    }

    @Test
    void kesintiYoksaKalanBrutEsit() {
        KesintiSonucu s = KesintiHesaplayici.hesapla(tl("150.75"), GUN, List.of());

        assertEquals(Para.SIFIR, s.toplam());
        assertEquals(tl("150.75"), s.kalan());
    }

    @Test
    void toplamBrutuAsarsa_hesapYapilmaz() {
        IsKuraliIhlali h = assertThrows(IsKuraliIhlali.class, () -> KesintiHesaplayici.hesapla(tl("100"), GUN,
                List.of(p(1, "A", "60", GUN, null), p(2, "B", "50", GUN, null))));
        assertEquals(IsKuraliKodu.KESINTI_TOPLAMI_BRUTU_ASIYOR, h.kod());
    }

    @Test
    void ayniTurIcinIkiGecerliOran_tutarsizVeri() {
        assertThrows(IllegalStateException.class, () -> KesintiHesaplayici.hesapla(tl("100"), GUN,
                List.of(p(1, "A", "1", GUN, null), p(2, "A", "2", GUN, null))));
    }

    @Test
    void eksiBrut_reddedilir() {
        assertThrows(IllegalArgumentException.class, () -> KesintiHesaplayici.hesapla(tl("-0.01"), GUN, List.of()));
    }

    @Test
    void sinir_toplamTamBruteEsitse_hesaplanir_kalanSifir() {
        KesintiSonucu s = KesintiHesaplayici.hesapla(tl("100"), GUN,
                List.of(p(1, "A", "60", GUN, null), p(2, "B", "40", GUN, null)));

        assertEquals(tl("100"), s.toplam());
        assertEquals(Para.SIFIR, s.kalan());
    }
}
