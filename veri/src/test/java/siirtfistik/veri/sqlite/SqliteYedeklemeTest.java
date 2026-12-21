package siirtfistik.veri.sqlite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.jdbc.core.simple.JdbcClient;

class SqliteYedeklemeTest {

    @TempDir
    Path klasor;

    @Test
    void yedek_ayriBirVeritabanidir_ayniVeriyiTasir_sonrakiYazmalarYedegeGirmez() {
        DataSource asil = SqliteVeritabani.dosya(klasor.resolve("asil.db"));
        SqliteVeritabani.semayiKur(asil);
        JdbcClient jdbc = JdbcClient.create(asil);
        jdbc.sql("UPDATE kimlik_sayaci SET son = 41 WHERE tablo = 'uretici'").update();

        Path yedek = klasor.resolve("yedekler/y.db");
        SqliteYedekleme.yedekAl(asil, yedek);
        jdbc.sql("UPDATE kimlik_sayaci SET son = 99 WHERE tablo = 'uretici'").update();

        assertTrue(Files.exists(yedek));
        DataSource kopya = SqliteVeritabani.dosya(yedek);
        int deger = JdbcClient.create(kopya).sql("SELECT son FROM kimlik_sayaci WHERE tablo = 'uretici'")
                .query(Integer.class).single();
        assertEquals(41, deger);
    }

    @Test
    void bellekVeritabanininDaYedegiAlinir() {
        DataSource bellek = SqliteVeritabani.bellek();
        SqliteVeritabani.semayiKur(bellek);
        Path yedek = klasor.resolve("b.db");
        SqliteYedekleme.yedekAl(bellek, yedek);
        assertTrue(Files.exists(yedek));
    }
}
