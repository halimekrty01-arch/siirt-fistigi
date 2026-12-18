package siirtfistik.veri.sqlite;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.degerler.Iban;
import siirtfistik.cekirdek.degerler.KimlikNo;
import siirtfistik.cekirdek.degerler.Telefon;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.model.KayitTuru;
import siirtfistik.cekirdek.model.Uretici;

/** {@link IUreticiKayitlari}'nın SQLite uygulaması (K43); tablo {@code uretici}. */
public final class SqliteUreticiKayitlari implements IUreticiKayitlari {

    private static final String SEC = "SELECT id, ad_soyad, kimlik_no, kayit_turu, telefon, koy_bolge, iban FROM uretici";

    private final JdbcClient jdbc;

    public SqliteUreticiKayitlari(DataSource ds) {
        this.jdbc = SqliteVeritabani.jdbc(ds);
    }

    @Override
    public long yeniId() {
        return KimlikSayaci.sonraki(jdbc, "uretici");
    }

    @Override
    public void ekle(Uretici u) {
        jdbc.sql("INSERT INTO uretici (id, ad_soyad, kimlik_no, kayit_turu, telefon, koy_bolge, iban) VALUES (?, ?, ?, ?, ?, ?, ?)")
                .params(u.id(), u.adSoyad(), u.kimlikNo().deger(), u.kayitTuru().name(),
                        u.telefon().map(Telefon::deger).orElse(null), u.koyBolge().orElse(null),
                        u.iban().map(Iban::deger).orElse(null))
                .update();
    }

    @Override
    public void guncelle(Uretici u) {
        int sayi = jdbc.sql("UPDATE uretici SET ad_soyad = ?, kimlik_no = ?, kayit_turu = ?, telefon = ?, koy_bolge = ?, iban = ? WHERE id = ?")
                .params(u.adSoyad(), u.kimlikNo().deger(), u.kayitTuru().name(),
                        u.telefon().map(Telefon::deger).orElse(null), u.koyBolge().orElse(null),
                        u.iban().map(Iban::deger).orElse(null), u.id())
                .update();
        if (sayi == 0) {
            throw new IllegalArgumentException("Güncellenecek üretici yok: #" + u.id());
        }
    }

    @Override
    public Optional<Uretici> bul(long id) {
        return jdbc.sql(SEC + " WHERE id = ?").param(id).query(SqliteUreticiKayitlari::satir).optional();
    }

    @Override
    public Optional<Uretici> kimlikNoIleBul(KimlikNo kimlikNo) {
        return jdbc.sql(SEC + " WHERE kimlik_no = ?").param(kimlikNo.deger()).query(SqliteUreticiKayitlari::satir)
                .optional();
    }

    @Override
    public List<Uretici> hepsi() {
        return jdbc.sql(SEC + " ORDER BY id").query(SqliteUreticiKayitlari::satir).list();
    }

    /** Okunan değerler yine değer tiplerinin katı kapılarından geçer. */
    private static Uretici satir(ResultSet rs, int no) throws SQLException {
        return new Uretici(rs.getLong("id"), rs.getString("ad_soyad"), KimlikNo.ayristir(rs.getString("kimlik_no")),
                KayitTuru.valueOf(rs.getString("kayit_turu")),
                Optional.ofNullable(rs.getString("telefon")).map(Telefon::ayristir),
                Optional.ofNullable(rs.getString("koy_bolge")),
                Optional.ofNullable(rs.getString("iban")).map(Iban::ayristir));
    }
}
