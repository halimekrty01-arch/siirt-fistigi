package siirtfistik.api.ortak;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import siirtfistik.veri.sqlite.SqliteVeritabani;

/** Günlük yedek, saklama sınırı ve ad denetimi (K56, GİO-05). */
class YedeklemeTest {

    private static final ZoneId BOLGE = ZoneId.of("Europe/Istanbul");

    @TempDir
    Path klasor;

    private Yedekleme yedekleme(DataSource ds, String gun, int saklanan) {
        Clock saat = Clock.fixed(LocalDate.parse(gun).atTime(10, 0).atZone(BOLGE).toInstant(), BOLGE);
        return new Yedekleme(ds, saat, klasor.resolve("siirtfistik.db").toString(), "", true, saklanan);
    }

    @Test
    void gundeBirYedek_ikinciCagrideYenisiAlinmaz_enYeniNTaneSaklanir() {
        DataSource ds = SqliteVeritabani.dosya(klasor.resolve("siirtfistik.db"));
        SqliteVeritabani.semayiKur(ds);

        assertTrue(yedekleme(ds, "2026-12-01", 2).gunlukYedekAl().isPresent());
        assertTrue(yedekleme(ds, "2026-12-01", 2).gunlukYedekAl().isEmpty(), "aynı gün ikinci yedek yok");
        yedekleme(ds, "2026-12-02", 2).gunlukYedekAl();
        yedekleme(ds, "2026-12-03", 2).gunlukYedekAl();

        List<String> adlar = yedekleme(ds, "2026-12-03", 2).liste().stream().map(Yedekleme.YedekDosyasi::ad).toList();
        assertEquals(List.of("siirtfistik-2026-12-03.db", "siirtfistik-2026-12-02.db"), adlar);
        assertTrue(Files.exists(klasor.resolve("yedekler/siirtfistik-2026-12-03.db")));
    }

    @Test
    void indirmeAdiBicimeUymazsaBulunmaz_klasorDisinaCikilamaz() {
        DataSource ds = SqliteVeritabani.dosya(klasor.resolve("siirtfistik.db"));
        SqliteVeritabani.semayiKur(ds);
        Yedekleme y = yedekleme(ds, "2026-12-01", 7);
        y.gunlukYedekAl();
        assertTrue(y.bul("siirtfistik-2026-12-01.db").isPresent());
        assertTrue(y.bul("../siirtfistik.db").isEmpty());
        assertTrue(y.bul("siirtfistik.db").isEmpty());
        assertTrue(y.bul("siirtfistik-2026-12-09.db").isEmpty());
    }

    @Test
    void bellekVeritabanindaOtomatikYedekYok() {
        Yedekleme y = new Yedekleme(SqliteVeritabani.bellek(), Clock.system(BOLGE), Yapilandirma.BELLEK, "", true, 7);
        assertTrue(y.klasor().isEmpty());
        assertTrue(y.gunlukYedekAl().isEmpty());
        assertTrue(y.liste().isEmpty());
    }
}
