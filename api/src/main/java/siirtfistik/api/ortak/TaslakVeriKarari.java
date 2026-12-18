package siirtfistik.api.ortak;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;

/**
 * TASLAK VERİ yüklenecek mi? (K43) Kayıtlar artık kalıcı olduğu için örnekler
 * yalnızca veritabanı boşken (hiç üretici yokken) bir kez yüklenir; yoksa her
 * açılışta tekrar eklenirdi. Karar uygulama açılırken bir kez verilir, beş
 * yükleyici ({@code Taslak...}) aynı kararı okur. Örnekleri baştan istemek
 * için veritabanı dosyası silinir.
 */
@Component
public class TaslakVeriKarari {

    private static final Logger GUNLUK = LoggerFactory.getLogger(TaslakVeriKarari.class);

    private final boolean yuklenecek;

    TaslakVeriKarari(IUreticiKayitlari ureticiler) {
        this.yuklenecek = ureticiler.hepsi().isEmpty();
        GUNLUK.info(yuklenecek ? "Veritabani bos: TASLAK VERI yuklenecek."
                : "Veritabaninda kayit var: TASLAK VERI yuklenmeyecek.");
    }

    public boolean yuklenecek() {
        return yuklenecek;
    }
}
