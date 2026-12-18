package siirtfistik.api.uretici;

import java.util.List;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import siirtfistik.api.ortak.TaslakVeriKarari;
import siirtfistik.cekirdek.isakislari.UreticiKaydi;
import siirtfistik.cekirdek.isakislari.YeniUretici;
import siirtfistik.cekirdek.model.KayitTuru;

/**
 * Uygulama açılırken yüklenen TASLAK VERİ: kurgusal üreticiler. Kişi adları
 * uydurmadır. Kimlik numaraları "1000000…" ile başlayan, kontrol haneleri
 * tutan örnek numaralardır; IBAN'lar var olmayan "99999" banka koduyla
 * üretilmiştir — gerçek kişi ya da hesaba ait değildir. Köy/bölge olarak
 * Siirt'in gerçek ilçe adları kullanıldı.
 *
 * <p>Kayıtlar normal iş akışından ({@link UreticiKaydi}) geçer; böylece örnek
 * veri de kurallara uymak zorundadır.
 */
@Component
class TaslakUreticiler {

    private final UreticiKaydi ureticiKaydi;
    private final TaslakVeriKarari karar;

    TaslakUreticiler(TaslakVeriKarari karar, UreticiKaydi ureticiKaydi) {
        this.karar = karar;
        this.ureticiKaydi = ureticiKaydi;
    }

    /** Order(1): fişler (TaslakFisler, Order 2) bu üreticilere bağlanır. */
    @EventListener(ApplicationReadyEvent.class)
    @Order(1)
    void yukle() {
        if (!karar.yuklenecek()) {
            return;   // veritabanında kayıt var (K43)
        }
        List.of(
                new YeniUretici("Ahmet Yılmaz", "10000000146", KayitTuru.URETICI,
                        "0532 000 00 01", "Kurtalan", "TR469999900000000000001001"),
                new YeniUretici("Fatma Kaya", "10000000214", KayitTuru.URETICI,
                        "0533 000 00 02", "Pervari", "TR199999900000000000001002"),
                new YeniUretici("Mehmet Demir", "10000000382", KayitTuru.URETICI,
                        "0542 000 00 03", "Eruh", null),
                new YeniUretici("Çelik Kardeşler (Hasan ve Ali Çelik)", "10000000450", KayitTuru.ORTAK,
                        "0505 000 00 04", "Baykan", "TR629999900000000000001004"),
                new YeniUretici("Botan Fıstık Ticaret", "1234567890", KayitTuru.TUCCAR,
                        null, "Merkez", "TR359999900000000000001005"))
                .forEach(ureticiKaydi::kaydet);
    }
}
