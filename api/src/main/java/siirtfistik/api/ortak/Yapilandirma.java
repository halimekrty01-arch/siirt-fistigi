package siirtfistik.api.ortak;

import java.time.Clock;
import java.time.ZoneId;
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
import siirtfistik.veri.bellek.BellekAvansKayitlari;
import siirtfistik.veri.bellek.BellekDepoGirisiKayitlari;
import siirtfistik.veri.bellek.BellekOdemeKayitlari;
import siirtfistik.veri.bellek.BellekFisFiyatiKayitlari;
import siirtfistik.veri.bellek.BellekKesintiParametresiKayitlari;
import siirtfistik.veri.bellek.BellekGunlukFiyatKayitlari;
import siirtfistik.veri.bellek.BellekKaliteAnaliziKayitlari;
import siirtfistik.veri.bellek.BellekKaliteSinifiKayitlari;
import siirtfistik.veri.bellek.BellekKantarFisiKayitlari;
import siirtfistik.veri.bellek.BellekUreticiKayitlari;

/**
 * Parçaları birbirine bağlar: hangi arayüzün hangi uygulamayla çalışacağı burada
 * seçilir (K12, K33). SQLite'a geçişte yalnızca bu dosya değişir.
 */
@Configuration
class Yapilandirma {

    /**
     * K7: saat tek yerden; testler sabit saat verebilir. Saat dilimi sunucunun
     * ayarından bağımsız olarak Türkiye — VARSAYIM (DOĞRULANMALI), S16.
     */
    @Bean
    Clock saat() {
        return Clock.system(ZoneId.of("Europe/Istanbul"));
    }

    @Bean
    IUreticiKayitlari ureticiKayitlari() {
        return new BellekUreticiKayitlari();
    }

    @Bean
    UreticiKaydi ureticiKaydi(IUreticiKayitlari kayitlar) {
        return new UreticiKaydi(kayitlar);
    }

    @Bean
    IKantarFisiKayitlari kantarFisiKayitlari() {
        return new BellekKantarFisiKayitlari();
    }

    @Bean
    KantarTartimi kantarTartimi(IKantarFisiKayitlari fisler, IUreticiKayitlari ureticiler, Clock saat) {
        return new KantarTartimi(fisler, ureticiler, saat);
    }

    @Bean
    IKaliteSinifiKayitlari kaliteSinifiKayitlari() {
        return new BellekKaliteSinifiKayitlari();
    }

    @Bean
    IKaliteAnaliziKayitlari kaliteAnaliziKayitlari() {
        return new BellekKaliteAnaliziKayitlari();
    }

    @Bean
    IDepoGirisiKayitlari depoGirisiKayitlari() {
        return new BellekDepoGirisiKayitlari();
    }

    @Bean
    KaliteSiniflandirma kaliteSiniflandirma(IKantarFisiKayitlari fisler, IKaliteSinifiKayitlari siniflar,
            IKaliteAnaliziKayitlari analizler, IDepoGirisiKayitlari depoGirisleri, Clock saat) {
        return new KaliteSiniflandirma(fisler, siniflar, analizler, depoGirisleri, saat);
    }

    @Bean
    IGunlukFiyatKayitlari gunlukFiyatKayitlari() {
        return new BellekGunlukFiyatKayitlari();
    }

    @Bean
    IFisFiyatiKayitlari fisFiyatiKayitlari() {
        return new BellekFisFiyatiKayitlari();
    }

    @Bean
    FiyatGirisi fiyatGirisi(IKaliteSinifiKayitlari siniflar, IGunlukFiyatKayitlari fiyatlar) {
        return new FiyatGirisi(siniflar, fiyatlar);
    }

    @Bean
    FisFiyatlandirma fisFiyatlandirma(IKantarFisiKayitlari fisler, IKaliteAnaliziKayitlari analizler,
            IGunlukFiyatKayitlari gunlukFiyatlar, IFisFiyatiKayitlari fisFiyatlari, Clock saat) {
        return new FisFiyatlandirma(fisler, analizler, gunlukFiyatlar, fisFiyatlari, saat);
    }

    @Bean
    IAvansKayitlari avansKayitlari() {
        return new BellekAvansKayitlari();
    }

    @Bean
    AvansKaydi avansKaydi(IUreticiKayitlari ureticiler, IAvansKayitlari avanslar, Clock saat) {
        return new AvansKaydi(ureticiler, avanslar, saat);
    }

    @Bean
    AvansDurumu avansDurumu(IAvansKayitlari avanslar, IOdemeKayitlari odemeler) {
        return new AvansDurumu(avanslar, odemeler);
    }

    @Bean
    RaporHazirlama raporHazirlama(IUreticiKayitlari ureticiler, IKantarFisiKayitlari fisler,
            IKaliteAnaliziKayitlari analizler, IFisFiyatiKayitlari fisFiyatlari, IAvansKayitlari avanslar,
            IOdemeKayitlari odemeler) {
        return new RaporHazirlama(ureticiler, fisler, analizler, fisFiyatlari, avanslar, odemeler);
    }

    @Bean
    IOdemeKayitlari odemeKayitlari() {
        return new BellekOdemeKayitlari();
    }

    @Bean
    UreticiOdemesi ureticiOdemesi(IUreticiKayitlari ureticiler, IKantarFisiKayitlari fisler,
            IFisFiyatiKayitlari fisFiyatlari, IKesintiParametresiKayitlari kesintiler, AvansDurumu avansDurumu,
            IOdemeKayitlari odemeler, Clock saat) {
        return new UreticiOdemesi(ureticiler, fisler, fisFiyatlari, kesintiler, avansDurumu, odemeler, saat);
    }

    @Bean
    IKesintiParametresiKayitlari kesintiParametresiKayitlari() {
        return new BellekKesintiParametresiKayitlari();
    }

    @Bean
    KesintiParametresiGirisi kesintiParametresiGirisi(IKesintiParametresiKayitlari kayitlar) {
        return new KesintiParametresiGirisi(kayitlar);
    }
}
