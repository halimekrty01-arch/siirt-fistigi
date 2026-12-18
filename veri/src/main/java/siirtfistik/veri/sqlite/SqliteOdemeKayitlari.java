package siirtfistik.veri.sqlite;

import java.util.List;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.kayitlar.IOdemeKayitlari;
import siirtfistik.cekirdek.model.Odeme;

/**
 * {@link IOdemeKayitlari}'nın SQLite uygulaması (K43). Ödeme {@code odeme}'de;
 * fişleri, kesintileri ve avans mahsupları alt tablolarda, {@code sira}
 * sırasıyla. Ekleme kendi içinde tek işlemdir.
 */
public final class SqliteOdemeKayitlari implements IOdemeKayitlari {

    private final JdbcClient jdbc;
    private final SqliteCalismaBirimi birim;

    public SqliteOdemeKayitlari(DataSource ds) {
        this.jdbc = SqliteVeritabani.jdbc(ds);
        this.birim = new SqliteCalismaBirimi(ds);
    }

    @Override
    public long yeniId() {
        return KimlikSayaci.sonraki(jdbc, "odeme");
    }

    @Override
    public void ekle(Odeme o) {
        birim.tekIslemde(() -> {
            jdbc.sql("INSERT INTO odeme (id, uretici_id, odeme_tarihi, odeme_brutu_kurus, net_odeme_kurus) VALUES (?, ?, ?, ?, ?)")
                    .params(o.id(), o.ureticiId(), SqliteZaman.metin(o.odemeTarihi()), o.odemeBrutu().kurus(),
                            o.netOdeme().kurus())
                    .update();
            for (int i = 0; i < o.fisIdleri().size(); i++) {
                jdbc.sql("INSERT INTO odeme_fisi (odeme_id, sira, fis_id) VALUES (?, ?, ?)")
                        .params(o.id(), i, o.fisIdleri().get(i)).update();
            }
            for (int i = 0; i < o.kesintiler().size(); i++) {
                Odeme.KesintiSatiri k = o.kesintiler().get(i);
                jdbc.sql("INSERT INTO odeme_kesintisi (odeme_id, sira, tur, oran_baz_puan, tutar_kurus) VALUES (?, ?, ?, ?, ?)")
                        .params(o.id(), i, k.tur(), k.oran().bazPuan(), k.tutar().kurus()).update();
            }
            for (int i = 0; i < o.avansMahsuplari().size(); i++) {
                Odeme.AvansMahsubu m = o.avansMahsuplari().get(i);
                jdbc.sql("INSERT INTO odeme_avans_mahsubu (odeme_id, sira, avans_id, tutar_kurus) VALUES (?, ?, ?, ?)")
                        .params(o.id(), i, m.avansId(), m.tutar().kurus()).update();
            }
            return null;
        });
    }

    @Override
    public List<Odeme> ureticininOdemeleri(long ureticiId) {
        return oku(" WHERE uretici_id = ? ORDER BY id", ureticiId);
    }

    @Override
    public List<Odeme> hepsi() {
        return oku(" ORDER BY id");
    }

    private List<Odeme> oku(String kosul, Object... degerler) {
        return birim.tekIslemde(() -> jdbc
                .sql("SELECT id, uretici_id, odeme_tarihi, odeme_brutu_kurus, net_odeme_kurus FROM odeme" + kosul)
                .params(degerler)
                .query((rs, no) -> new Satir(rs.getLong("id"), rs.getLong("uretici_id"), rs.getString("odeme_tarihi"),
                        rs.getLong("odeme_brutu_kurus"), rs.getLong("net_odeme_kurus")))
                .list().stream()
                .map(s -> new Odeme(s.id, s.ureticiId, SqliteZaman.tarih(s.tarih), fisleri(s.id), Para.kurustan(s.brut),
                        kesintileri(s.id), mahsuplari(s.id), Para.kurustan(s.net)))
                .toList());
    }

    private record Satir(long id, long ureticiId, String tarih, long brut, long net) {
    }

    private List<Long> fisleri(long odemeId) {
        return jdbc.sql("SELECT fis_id FROM odeme_fisi WHERE odeme_id = ? ORDER BY sira").param(odemeId)
                .query(Long.class).list();
    }

    private List<Odeme.KesintiSatiri> kesintileri(long odemeId) {
        return jdbc.sql("SELECT tur, oran_baz_puan, tutar_kurus FROM odeme_kesintisi WHERE odeme_id = ? ORDER BY sira")
                .param(odemeId)
                .query((rs, no) -> new Odeme.KesintiSatiri(rs.getString("tur"), Oran.bazPuandan(rs.getLong("oran_baz_puan")),
                        Para.kurustan(rs.getLong("tutar_kurus"))))
                .list();
    }

    private List<Odeme.AvansMahsubu> mahsuplari(long odemeId) {
        return jdbc.sql("SELECT avans_id, tutar_kurus FROM odeme_avans_mahsubu WHERE odeme_id = ? ORDER BY sira")
                .param(odemeId)
                .query((rs, no) -> new Odeme.AvansMahsubu(rs.getLong("avans_id"), Para.kurustan(rs.getLong("tutar_kurus"))))
                .list();
    }
}
