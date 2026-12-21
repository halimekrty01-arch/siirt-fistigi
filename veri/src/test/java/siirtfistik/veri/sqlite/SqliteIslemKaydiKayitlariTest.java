package siirtfistik.veri.sqlite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import siirtfistik.cekirdek.model.IslemKaydi;

/** Kalıcı İşlem Günlüğü (K55): sıra, alt tablolar, süzgeç, sınır. */
class SqliteIslemKaydiKayitlariTest {

    private final DataSource ds = SqliteVeritabani.bellek();
    private final SqliteIslemKaydiKayitlari kayitlar;

    SqliteIslemKaydiKayitlariTest() {
        SqliteVeritabani.semayiKur(ds);
        kayitlar = new SqliteIslemKaydiKayitlari(ds);
    }

    private static IslemKaydi kayit(String model, String yapan, int alanSayisi) {
        List<IslemKaydi.Alan> alanlar = IntStream.range(0, alanSayisi)
                .mapToObj(i -> new IslemKaydi.Alan("alan" + i, "değer " + i)).toList();
        return new IslemKaydi(0, LocalDateTime.of(2026, 9, 10, 8, 30, 15), model, "EKLENDI", 7, alanlar,
                List.of("kural A", "kural B"), yapan);
    }

    @Test
    void eklenen_sirasiylaVeAyrintisiylaOkunur_enYeniBasta() {
        assertEquals(1, kayitlar.ekle(kayit("Uretici", "kantar", 3)));
        assertEquals(2, kayitlar.ekle(kayit("KantarFisi", null, 0)));
        List<IslemKaydi> liste = kayitlar.enYeniler(null, null, 100);
        assertEquals(List.of(2L, 1L), liste.stream().map(IslemKaydi::sira).toList());
        IslemKaydi u = liste.get(1);
        assertEquals("kantar", u.yapan());
        assertEquals(List.of("alan0", "alan1", "alan2"), u.alanlar().stream().map(IslemKaydi.Alan::alan).toList());
        assertEquals(List.of("kural A", "kural B"), u.kurallar());
        assertEquals(LocalDateTime.of(2026, 9, 10, 8, 30, 15), u.zaman());
        assertNull(liste.get(0).yapan());
        assertEquals(List.of(), liste.get(0).alanlar());
    }

    @Test
    void suzgecVeSinir() {
        kayitlar.ekle(kayit("Uretici", "kantar", 1));
        kayitlar.ekle(kayit("Avans", "muhasebe", 1));
        kayitlar.ekle(kayit("Uretici", "muhasebe", 1));
        assertEquals(2, kayitlar.enYeniler("muhasebe", null, 100).size());
        assertEquals(1, kayitlar.enYeniler("muhasebe", "Uretici", 100).size());
        assertEquals(List.of(3L, 2L), kayitlar.enYeniler(null, null, 2).stream().map(IslemKaydi::sira).toList());
        assertEquals(List.of(), kayitlar.enYeniler("yok", null, 100));
    }
}
