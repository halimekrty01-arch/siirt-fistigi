package siirtfistik.api.ortak;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import siirtfistik.cekirdek.isakislari.UreticiKaydi;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;
import siirtfistik.veri.bellek.BellekUreticiKayitlari;

/**
 * Parçaları birbirine bağlar: hangi arayüzün hangi uygulamayla çalışacağı burada
 * seçilir (K12, K33). SQLite'a geçişte yalnızca bu dosya değişir.
 */
@Configuration
class Yapilandirma {

    /** K7: saat tek yerden; testler sabit saat verebilir. */
    @Bean
    Clock saat() {
        return Clock.systemDefaultZone();
    }

    @Bean
    IUreticiKayitlari ureticiKayitlari() {
        return new BellekUreticiKayitlari();
    }

    @Bean
    UreticiKaydi ureticiKaydi(IUreticiKayitlari kayitlar) {
        return new UreticiKaydi(kayitlar);
    }
}
