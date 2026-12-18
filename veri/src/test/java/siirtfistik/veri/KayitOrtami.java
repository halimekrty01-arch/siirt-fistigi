package siirtfistik.veri;

import javax.sql.DataSource;
import siirtfistik.cekirdek.kayitlar.IAvansKayitlari;
import siirtfistik.cekirdek.kayitlar.IDepoGirisiKayitlari;
import siirtfistik.cekirdek.kayitlar.IFisFiyatiKayitlari;
import siirtfistik.cekirdek.kayitlar.IGunlukFiyatKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteAnaliziKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteSinifiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKesintiParametresiKayitlari;
import siirtfistik.cekirdek.kayitlar.IOdemeKayitlari;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.veri.bellek.BellekAvansKayitlari;
import siirtfistik.veri.bellek.BellekDepoGirisiKayitlari;
import siirtfistik.veri.bellek.BellekFisFiyatiKayitlari;
import siirtfistik.veri.bellek.BellekGunlukFiyatKayitlari;
import siirtfistik.veri.bellek.BellekKaliteAnaliziKayitlari;
import siirtfistik.veri.bellek.BellekKaliteSinifiKayitlari;
import siirtfistik.veri.bellek.BellekKantarFisiKayitlari;
import siirtfistik.veri.bellek.BellekKesintiParametresiKayitlari;
import siirtfistik.veri.bellek.BellekOdemeKayitlari;
import siirtfistik.veri.bellek.BellekUreticiKayitlari;
import siirtfistik.veri.sqlite.SqliteAvansKayitlari;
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

/** Bir uygulama ailesinin on kayıt sınıfı: ya hepsi bellek ya hepsi SQLite. */
record KayitOrtami(String ad, IUreticiKayitlari ureticiler, IKantarFisiKayitlari fisler,
        IKaliteSinifiKayitlari siniflar, IKaliteAnaliziKayitlari analizler, IGunlukFiyatKayitlari gunlukFiyatlar,
        IFisFiyatiKayitlari fisFiyatlari, IAvansKayitlari avanslar, IKesintiParametresiKayitlari kesintiler,
        IOdemeKayitlari odemeler, IDepoGirisiKayitlari depoGirisleri) {

    @Override
    public String toString() {
        return ad;
    }

    static KayitOrtami bellek() {
        return new KayitOrtami("bellek", new BellekUreticiKayitlari(), new BellekKantarFisiKayitlari(),
                new BellekKaliteSinifiKayitlari(), new BellekKaliteAnaliziKayitlari(), new BellekGunlukFiyatKayitlari(),
                new BellekFisFiyatiKayitlari(), new BellekAvansKayitlari(), new BellekKesintiParametresiKayitlari(),
                new BellekOdemeKayitlari(), new BellekDepoGirisiKayitlari());
    }

    static KayitOrtami sqlite() {
        return sqlite(SqliteVeritabani.bellek());
    }

    static KayitOrtami sqlite(DataSource ds) {
        SqliteVeritabani.semayiKur(ds);
        return new KayitOrtami("sqlite", new SqliteUreticiKayitlari(ds), new SqliteKantarFisiKayitlari(ds),
                new SqliteKaliteSinifiKayitlari(ds), new SqliteKaliteAnaliziKayitlari(ds), new SqliteGunlukFiyatKayitlari(ds),
                new SqliteFisFiyatiKayitlari(ds), new SqliteAvansKayitlari(ds), new SqliteKesintiParametresiKayitlari(ds),
                new SqliteOdemeKayitlari(ds), new SqliteDepoGirisiKayitlari(ds));
    }
}
