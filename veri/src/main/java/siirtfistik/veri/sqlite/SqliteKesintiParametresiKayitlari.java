package siirtfistik.veri.sqlite;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.kayitlar.IKesintiParametresiKayitlari;
import siirtfistik.cekirdek.model.KesintiParametresi;

/** {@link IKesintiParametresiKayitlari}'nın SQLite uygulaması (K43). */
public final class SqliteKesintiParametresiKayitlari implements IKesintiParametresiKayitlari {

    private static final String SEC = "SELECT id, tur, oran_baz_puan, baslangic, bitis FROM kesinti_parametresi";

    private final JdbcClient jdbc;

    public SqliteKesintiParametresiKayitlari(DataSource ds) {
        this.jdbc = SqliteVeritabani.jdbc(ds);
    }

    @Override
    public long yeniId() {
        return KimlikSayaci.sonraki(jdbc, "kesinti_parametresi");
    }

    @Override
    public void ekle(KesintiParametresi p) {
        jdbc.sql("INSERT INTO kesinti_parametresi (id, tur, oran_baz_puan, baslangic, bitis) VALUES (?, ?, ?, ?, ?)")
                .params(p.id(), p.tur(), p.oran().bazPuan(), SqliteZaman.metin(p.baslangic()),
                        p.bitis().map(SqliteZaman::metin).orElse(null))
                .update();
    }

    @Override
    public void guncelle(KesintiParametresi p) {
        int sayi = jdbc.sql("UPDATE kesinti_parametresi SET tur = ?, oran_baz_puan = ?, baslangic = ?, bitis = ? WHERE id = ?")
                .params(p.tur(), p.oran().bazPuan(), SqliteZaman.metin(p.baslangic()),
                        p.bitis().map(SqliteZaman::metin).orElse(null), p.id())
                .update();
        if (sayi == 0) {
            throw new IllegalArgumentException("Güncellenecek kesinti parametresi yok: #" + p.id());
        }
    }

    @Override
    public Optional<KesintiParametresi> bul(long id) {
        return jdbc.sql(SEC + " WHERE id = ?").param(id).query(SqliteKesintiParametresiKayitlari::satir).optional();
    }

    @Override
    public List<KesintiParametresi> hepsi() {
        return jdbc.sql(SEC + " ORDER BY id").query(SqliteKesintiParametresiKayitlari::satir).list();
    }

    private static KesintiParametresi satir(ResultSet rs, int no) throws SQLException {
        return new KesintiParametresi(rs.getLong("id"), rs.getString("tur"), Oran.bazPuandan(rs.getLong("oran_baz_puan")),
                SqliteZaman.tarih(rs.getString("baslangic")),
                Optional.ofNullable(rs.getString("bitis")).map(SqliteZaman::tarih));
    }
}
