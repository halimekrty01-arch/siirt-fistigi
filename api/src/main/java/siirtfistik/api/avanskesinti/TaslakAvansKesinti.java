package siirtfistik.api.avanskesinti;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import siirtfistik.api.ortak.TaslakVeriKarari;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.isakislari.AvansKaydi;
import siirtfistik.cekirdek.isakislari.KesintiParametresiGirisi;
import siirtfistik.cekirdek.isakislari.YeniAvans;
import siirtfistik.cekirdek.isakislari.YeniKesintiParametresi;
import siirtfistik.cekirdek.model.KesintiParametresi;

/**
 * TASLAK VERİ (Order 5): kurgusal kesinti parametreleri ve avanslar.
 *
 * <p>Kesinti adları ve oranları <b>gerçek mevzuat değeri DEĞİL</b>; gerçek
 * türler, oranlar ve hangi üreticiye uygulanacakları AÇIK (S8). Borsa tescilde
 * 30 gün önce bir oran değişikliği var: eski kayıt "Bitir" ile kapatılıp yenisi
 * girildi — ödeme günü oranının (S14) ekranda denenebilmesi için.
 */
@Component
class TaslakAvansKesinti {

    private final KesintiParametresiGirisi kesintiler;
    private final AvansKaydi avanslar;
    private final Clock saat;
    private final TaslakVeriKarari karar;

    TaslakAvansKesinti(TaslakVeriKarari karar, KesintiParametresiGirisi kesintiler, AvansKaydi avanslar, Clock saat) {
        this.karar = karar;
        this.kesintiler = kesintiler;
        this.avanslar = avanslar;
        this.saat = saat;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(5)
    void yukle() {
        if (!karar.yuklenecek()) {
            return;   // veritabanında kayıt var (K43)
        }
        LocalDate bugun = LocalDate.now(saat);
        LocalDate yilBasi = bugun.withDayOfYear(1).minusYears(1);
        LocalDate degisim = bugun.minusDays(30);

        kesinti("Gelir vergisi stopajı", "2", yilBasi);
        KesintiParametresi eskiBorsa = kesinti("Borsa tescil ücreti", "0.20", yilBasi);
        kesintiler.bitir(eskiBorsa.id(), degisim.minusDays(1));
        kesinti("Borsa tescil ücreti", "0.30", degisim);
        kesinti("Bağ-Kur", "1", yilBasi);

        avans(1, bugun.minusDays(60), "6000");
        avans(1, bugun.minusDays(20), "4000");
        avans(3, bugun.minusDays(10), "2500.50");
    }

    private KesintiParametresi kesinti(String tur, String oran, LocalDate baslangic) {
        return kesintiler.gir(new YeniKesintiParametresi(tur, Oran.yuzde(new BigDecimal(oran)), baslangic, Optional.empty()));
    }

    private void avans(long ureticiId, LocalDate tarih, String tutar) {
        avanslar.kaydet(new YeniAvans(ureticiId, tarih, Para.tl(new BigDecimal(tutar))));
    }
}
