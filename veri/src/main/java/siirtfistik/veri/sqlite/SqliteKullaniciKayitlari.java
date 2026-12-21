package siirtfistik.veri.sqlite;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import siirtfistik.cekirdek.degerler.ParolaOzeti;
import siirtfistik.cekirdek.kayitlar.IKullaniciKayitlari;
import siirtfistik.cekirdek.model.Kullanici;
import siirtfistik.cekirdek.model.Rol;

/** {@link IKullaniciKayitlari}'nın SQLite uygulaması (K43, K54); eklenme sırası rowid. */
public final class SqliteKullaniciKayitlari implements IKullaniciKayitlari {

    private static final String SEC = "SELECT kullanici_adi, ad_soyad, rol, parola_ozeti, aktif FROM kullanici";

    private final JdbcClient jdbc;

    public SqliteKullaniciKayitlari(DataSource ds) {
        this.jdbc = SqliteVeritabani.jdbc(ds);
    }

    @Override
    public void ekle(Kullanici k) {
        jdbc.sql("INSERT INTO kullanici (kullanici_adi, ad_soyad, rol, parola_ozeti, aktif) VALUES (?, ?, ?, ?, ?)")
                .params(kucuk(k.kullaniciAdi()), k.adSoyad(), k.rol().name(), k.parola().metin(), k.aktif() ? 1 : 0)
                .update();
    }

    @Override
    public void guncelle(Kullanici k) {
        int sayi = jdbc.sql("UPDATE kullanici SET ad_soyad = ?, rol = ?, parola_ozeti = ?, aktif = ? WHERE kullanici_adi = ?")
                .params(k.adSoyad(), k.rol().name(), k.parola().metin(), k.aktif() ? 1 : 0, kucuk(k.kullaniciAdi()))
                .update();
        if (sayi != 1) {
            throw new IllegalStateException("Güncellenecek kullanıcı yok: " + k.kullaniciAdi());
        }
    }

    @Override
    public Optional<Kullanici> bul(String kullaniciAdi) {
        return jdbc.sql(SEC + " WHERE kullanici_adi = ?").param(kucuk(kullaniciAdi))
                .query(SqliteKullaniciKayitlari::satir).optional();
    }

    @Override
    public List<Kullanici> hepsi() {
        return jdbc.sql(SEC + " ORDER BY rowid").query(SqliteKullaniciKayitlari::satir).list();
    }

    private static String kucuk(String ad) {
        return ad.strip().toLowerCase(Locale.ROOT);
    }

    private static Kullanici satir(ResultSet rs, int no) throws SQLException {
        return new Kullanici(rs.getString("kullanici_adi"), rs.getString("ad_soyad"), Rol.valueOf(rs.getString("rol")),
                ParolaOzeti.metindenOku(rs.getString("parola_ozeti")), rs.getInt("aktif") == 1);
    }
}
