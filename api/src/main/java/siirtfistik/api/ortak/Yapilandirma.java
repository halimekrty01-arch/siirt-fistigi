package siirtfistik.api.ortak;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import siirtfistik.cekirdek.isakislari.AvansDurumu;
import siirtfistik.cekirdek.isakislari.AvansKaydi;
import siirtfistik.cekirdek.isakislari.FisFiyatlandirma;
import siirtfistik.cekirdek.isakislari.KesintiParametresiGirisi;
import siirtfistik.cekirdek.isakislari.FiyatGirisi;
import siirtfistik.cekirdek.isakislari.KaliteSiniflandirma;
import siirtfistik.cekirdek.isakislari.KantarTartimi;
import siirtfistik.cekirdek.isakislari.UreticiKaydi;
import siirtfistik.cekirdek.isakislari.OturumAcma;
import siirtfistik.cekirdek.isakislari.KullaniciYonetimi;
import siirtfistik.cekirdek.kayitlar.IIslemKaydiKayitlari;
import siirtfistik.veri.sqlite.SqliteIslemKaydiKayitlari;
import java.security.SecureRandom;
import siirtfistik.cekirdek.kayitlar.IKullaniciKayitlari;
import siirtfistik.veri.sqlite.SqliteKullaniciKayitlari;
import siirtfistik.cekirdek.isakislari.RaporHazirlama;
import siirtfistik.cekirdek.isakislari.UreticiOdemesi;
import siirtfistik.cekirdek.kayitlar.IAvansKayitlari;
import siirtfistik.cekirdek.kayitlar.IDepoGirisiKayitlari;
import siirtfistik.cekirdek.kayitlar.IOdemeKayitlari;
import siirtfistik.cekirdek.kayitlar.IFisFiyatiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKesintiParametresiKayitlari;
import siirtfistik.cekirdek.kayitlar.IGunlukFiyatKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteAnaliziKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteSinifiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.cekirdek.kayitlar.ICalismaBirimi;
import siirtfistik.veri.sqlite.SqliteAvansKayitlari;
import siirtfistik.veri.sqlite.SqliteCalismaBirimi;
import siirtfistik.veri.sqlite.SqliteDepoGirisiKayitlari;
import siirtfistik.veri.sqlite.SqliteFisFiyatiKayitlari;
import siirtfistik.veri.sqlite.SqliteGunlukFiyatKayitlari;
import siirtfistik.veri.sqlite.SqliteKaliteAnaliziKayitlari;
import siirtfistik.veri.sqlite.SqliteKaliteSinifiKayitlari;
import siirtfistik.veri.sqlite.SqliteKantarFisiKayitlari;
import siirtfistik.veri.sqlite.SqliteKesintiParametresiKayitlari;
import siirtfistik.veri.sqlite.SqliteOdemeKayitlari;
import siirtfistik.veri.sqlite.SqliteUreticiKayitlari;
import siirtfistik.veri.sqlite.SqliteVeritabani;
/**
 * Parçaları birbirine bağlar: hangi arayüzün hangi uygulamayla çalışacağı burada
 * seçilir (K12, K33). Kayıtlar SQLite'ta (K43); veritabanının yeri
 * {@code siirtfistik.veritabani} ayarıyla verilir.
 */
@Configuration
class Yapilandirma {

    /**
     * K7: saat tek yerden; testler sabit saat verebilir. Saat dilimi sunucunun
     * ayarından bağımsız olarak Türkiye — VARSAYIM (DOĞRULANMALI), S16.
     */
    /** Ayar ":bellek:" ise bellek içi SQLite (API testleri, K6); değilse dosya yolu. */
    static final String BELLEK = ":bellek:";

    /**
     * Veritabanı ve şeması. Varsayılan: çalışma klasöründe {@code siirtfistik.db};
     * {@code npm run gelistir} proje kökündeki dosyayı verir (araclar/api-baslat.mjs).
     * Tek kullanıcılı yerel dosya — VARSAYIM (DOĞRULANMALI), K43.
     */
    @Bean
    DataSource veritabani(@Value("${siirtfistik.veritabani:siirtfistik.db}") String yer) {
        DataSource ds = BELLEK.equals(yer) ? SqliteVeritabani.bellek() : SqliteVeritabani.dosya(Path.of(yer));
        SqliteVeritabani.semayiKur(ds);
        return ds;
    }

    /** Çok kayda yazan iş akışları bunu kullanır: ya hepsi ya hiçbiri (K43). */
    @Bean
    ICalismaBirimi calismaBirimi(DataSource ds) {
        return new SqliteCalismaBirimi(ds);
    }

    /**
     * Uygulamanın tek saati (K7). {@code siirtfistik.saat-baslangici} verilirse
     * (ör. {@code 2026-12-31T23:59}) saat o andan başlayıp normal akar; verilmezse
     * gerçek saattir (K49). Testleri günün zor saatlerinde (gece yarısı, yıl
     * dönümü) çalıştırmak ve savunmada "sistemi 31 Aralık'a al" provası için.
     */
    @Bean
    Clock saat(@Value("${siirtfistik.saat-baslangici:}") String baslangic) {
        Clock gercek = Clock.system(ZoneId.of("Europe/Istanbul"));
        if (baslangic.isBlank()) {
            return gercek;
        }
        Instant hedef = LocalDateTime.parse(baslangic).atZone(gercek.getZone()).toInstant();
        return Clock.offset(gercek, Duration.between(gercek.instant(), hedef));
    }

    @Bean
    IUreticiKayitlari ureticiKayitlari(DataSource ds) {
        return new SqliteUreticiKayitlari(ds);
    }

    /** Giriş yapan kişiler (K54, S22). */
    @Bean
    IKullaniciKayitlari kullaniciKayitlari(DataSource ds) {
        return new SqliteKullaniciKayitlari(ds);
    }

    @Bean
    OturumAcma oturumAcma(IKullaniciKayitlari kayitlar) {
        return new OturumAcma(kayitlar);
    }

    @Bean
    KullaniciYonetimi kullaniciYonetimi(IKullaniciKayitlari kayitlar) {
        return new KullaniciYonetimi(kayitlar, new SecureRandom());
    }

    /** Kalıcı İşlem Günlüğü (K55). */
    @Bean
    IIslemKaydiKayitlari islemKaydiKayitlari(DataSource ds) {
        return new SqliteIslemKaydiKayitlari(ds);
    }

    @Bean
    UreticiKaydi ureticiKaydi(IUreticiKayitlari kayitlar) {
        return new UreticiKaydi(kayitlar);
    }

    @Bean
    IKantarFisiKayitlari kantarFisiKayitlari(DataSource ds) {
        return new SqliteKantarFisiKayitlari(ds);
    }

    @Bean
    KantarTartimi kantarTartimi(IKantarFisiKayitlari fisler, IUreticiKayitlari ureticiler, Clock saat) {
        return new KantarTartimi(fisler, ureticiler, saat);
    }

    @Bean
    IKaliteSinifiKayitlari kaliteSinifiKayitlari(DataSource ds) {
        return new SqliteKaliteSinifiKayitlari(ds);
    }

    @Bean
    IKaliteAnaliziKayitlari kaliteAnaliziKayitlari(DataSource ds) {
        return new SqliteKaliteAnaliziKayitlari(ds);
    }

    @Bean
    IDepoGirisiKayitlari depoGirisiKayitlari(DataSource ds) {
        return new SqliteDepoGirisiKayitlari(ds);
    }

    @Bean
    KaliteSiniflandirma kaliteSiniflandirma(IKantarFisiKayitlari fisler, IKaliteSinifiKayitlari siniflar,
            IKaliteAnaliziKayitlari analizler, IDepoGirisiKayitlari depoGirisleri, Clock saat, ICalismaBirimi birim) {
        return new KaliteSiniflandirma(fisler, siniflar, analizler, depoGirisleri, saat, birim);
    }

    @Bean
    IGunlukFiyatKayitlari gunlukFiyatKayitlari(DataSource ds) {
        return new SqliteGunlukFiyatKayitlari(ds);
    }

    @Bean
    IFisFiyatiKayitlari fisFiyatiKayitlari(DataSource ds) {
        return new SqliteFisFiyatiKayitlari(ds);
    }

    @Bean
    FiyatGirisi fiyatGirisi(IKaliteSinifiKayitlari siniflar, IGunlukFiyatKayitlari fiyatlar) {
        return new FiyatGirisi(siniflar, fiyatlar);
    }

    @Bean
    FisFiyatlandirma fisFiyatlandirma(IKantarFisiKayitlari fisler, IKaliteAnaliziKayitlari analizler,
            IGunlukFiyatKayitlari gunlukFiyatlar, IFisFiyatiKayitlari fisFiyatlari, Clock saat, ICalismaBirimi birim) {
        return new FisFiyatlandirma(fisler, analizler, gunlukFiyatlar, fisFiyatlari, saat, birim);
    }

    @Bean
    IAvansKayitlari avansKayitlari(DataSource ds) {
        return new SqliteAvansKayitlari(ds);
    }

    @Bean
    AvansKaydi avansKaydi(IUreticiKayitlari ureticiler, IAvansKayitlari avanslar, Clock saat) {
        return new AvansKaydi(ureticiler, avanslar, saat);
    }

    @Bean
    AvansDurumu avansDurumu(IUreticiKayitlari ureticiler, IAvansKayitlari avanslar, IOdemeKayitlari odemeler) {
        return new AvansDurumu(ureticiler, avanslar, odemeler);
    }

    @Bean
    RaporHazirlama raporHazirlama(IUreticiKayitlari ureticiler, IKantarFisiKayitlari fisler,
            IKaliteAnaliziKayitlari analizler, IFisFiyatiKayitlari fisFiyatlari, IAvansKayitlari avanslar,
            IOdemeKayitlari odemeler) {
        return new RaporHazirlama(ureticiler, fisler, analizler, fisFiyatlari, avanslar, odemeler);
    }

    @Bean
    IOdemeKayitlari odemeKayitlari(DataSource ds) {
        return new SqliteOdemeKayitlari(ds);
    }

    @Bean
    UreticiOdemesi ureticiOdemesi(IUreticiKayitlari ureticiler, IKantarFisiKayitlari fisler,
            IFisFiyatiKayitlari fisFiyatlari, IKesintiParametresiKayitlari kesintiler, AvansDurumu avansDurumu,
            IOdemeKayitlari odemeler, Clock saat, ICalismaBirimi birim) {
        return new UreticiOdemesi(ureticiler, fisler, fisFiyatlari, kesintiler, avansDurumu, odemeler, saat, birim);
    }

    @Bean
    IKesintiParametresiKayitlari kesintiParametresiKayitlari(DataSource ds) {
        return new SqliteKesintiParametresiKayitlari(ds);
    }

    @Bean
    KesintiParametresiGirisi kesintiParametresiGirisi(IKesintiParametresiKayitlari kayitlar, ICalismaBirimi birim) {
        return new KesintiParametresiGirisi(kayitlar, birim);
    }
}
