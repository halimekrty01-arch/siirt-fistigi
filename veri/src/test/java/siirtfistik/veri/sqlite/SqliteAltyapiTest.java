package siirtfistik.veri.sqlite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.kayitlar.ICalismaBirimi;

/** V1 altyapısı (K43): şema, sayaç, veritabanı güvenceleri, tek işlem, zaman metni. */
class SqliteAltyapiTest {

    private DataSource ds;
    private JdbcClient jdbc;

    @BeforeEach
    void kur() {
        ds = SqliteVeritabani.bellek();
        SqliteVeritabani.semayiKur(ds);
        jdbc = SqliteVeritabani.jdbc(ds);
    }

    private long satir(String tablo) {
        return jdbc.sql("SELECT COUNT(*) FROM " + tablo).query(Long.class).single();
    }

    private void uretici(long id) {
        jdbc.sql("INSERT INTO uretici (id, ad_soyad, kimlik_no, kayit_turu) VALUES (?, 'A', ?, 'GERCEK_KISI')")
                .params(id, "kimlik-" + id).update();
    }

    private void fis(long id) {
        jdbc.sql("""
                INSERT INTO kantar_fisi (id, uretici_id, tartim_zamani, brut_gram, dara_gram, tartim_neti_gram)
                VALUES (?, 1, '2026-12-18T10:00:00.000000000', 1000, 10, 990)""").param(id).update();
    }

    @Test
    void sema_ikinciKezKurulunca_veriyeDokunmaz() {
        uretici(1);
        KimlikSayaci.sonraki(jdbc, "uretici");
        SqliteVeritabani.semayiKur(ds);

        assertEquals(1, satir("uretici"));
        assertEquals(2, KimlikSayaci.sonraki(jdbc, "uretici"));
    }

    @Test
    void sayac_tabloBasinaAyri_tanimsizTabloHata() {
        assertEquals(1, KimlikSayaci.sonraki(jdbc, "uretici"));
        assertEquals(2, KimlikSayaci.sonraki(jdbc, "uretici"));
        assertEquals(1, KimlikSayaci.sonraki(jdbc, "kantar_fisi"));
        assertThrows(IllegalStateException.class, () -> KimlikSayaci.sonraki(jdbc, "yok"));
    }

    @Test
    void veritabani_olmayanUreticiyeFis_ayniFiseIkinciAnaliz_ayniKimlikNo_reddedilir() {
        assertThrows(DataIntegrityViolationException.class, () -> fis(1));

        uretici(1);
        fis(1);
        jdbc.sql("INSERT INTO kalite_sinifi (kod, ad, aktif) VALUES ('A', 'A', 1)").update();
        String analiz = """
                INSERT INTO kalite_analizi VALUES
                (1, '2026-12-18T10:00:00.000000000', 'A', 1250, 200, 1, 1, 988)""";
        jdbc.sql(analiz).update();
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.sql(analiz).update());

        assertThrows(DataIntegrityViolationException.class,
                () -> jdbc.sql("INSERT INTO uretici (id, ad_soyad, kimlik_no, kayit_turu) VALUES (2, 'B', 'kimlik-1', 'X')")
                        .update());
    }

    @Test
    void tekIslem_hatadaHepsiGeriAlinir_basariliysaKalir_icIceKatilir() {
        ICalismaBirimi birim = new SqliteCalismaBirimi(ds);

        assertThrows(IllegalStateException.class, () -> birim.tekIslemde(() -> {
            uretici(1);
            KimlikSayaci.sonraki(jdbc, "uretici");
            throw new IllegalStateException("yarıda kesildi");
        }));
        assertEquals(0, satir("uretici"));
        assertEquals(1, KimlikSayaci.sonraki(jdbc, "uretici"));

        assertThrows(IllegalStateException.class, () -> birim.tekIslemde(() -> {
            uretici(2);
            return birim.tekIslemde(() -> {
                uretici(3);
                throw new IllegalStateException("içte hata");
            });
        }));
        assertEquals(0, satir("uretici"));

        assertEquals(Long.valueOf(4), birim.tekIslemde(() -> {
            uretici(4);
            return 4L;
        }));
        assertEquals(1, satir("uretici"));
    }

    @Test
    void dosyadakiVeritabani_kapanipAcilincaVeriDurur(@TempDir Path klasor) {
        Path dosya = klasor.resolve("deneme.db");
        DataSource ilk = SqliteVeritabani.dosya(dosya);
        SqliteVeritabani.semayiKur(ilk);
        JdbcClient.create(ilk).sql("INSERT INTO uretici (id, ad_soyad, kimlik_no, kayit_turu) VALUES (1, 'A', 'k', 'X')")
                .update();

        DataSource ikinci = SqliteVeritabani.dosya(dosya);
        SqliteVeritabani.semayiKur(ikinci);
        assertEquals("A", JdbcClient.create(ikinci).sql("SELECT ad_soyad FROM uretici WHERE id = 1").query(String.class)
                .single());
    }

    @Test
    void zamanMetni_kayipsiz_veMetinSirasiZamanSirasi() {
        LocalDateTime tam = LocalDateTime.of(2026, 12, 18, 10, 15);
        LocalDateTime saniyeli = LocalDateTime.of(2026, 12, 18, 10, 15, 30);
        LocalDateTime nanolu = LocalDateTime.of(2026, 12, 18, 10, 15, 0, 123_456_789);

        assertEquals("2026-12-18T10:15:00.000000000", SqliteZaman.metin(tam));
        for (LocalDateTime z : new LocalDateTime[] {tam, saniyeli, nanolu}) {
            assertEquals(z, SqliteZaman.zaman(SqliteZaman.metin(z)));
        }
        assertTrue(SqliteZaman.metin(tam).compareTo(SqliteZaman.metin(nanolu)) < 0);
        assertTrue(SqliteZaman.metin(nanolu).compareTo(SqliteZaman.metin(saniyeli)) < 0);
        assertEquals(LocalDate.of(2026, 1, 5), SqliteZaman.tarih(SqliteZaman.metin(LocalDate.of(2026, 1, 5))));
    }
}
