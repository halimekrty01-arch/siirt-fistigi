package siirtfistik.api.kantar;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.math.BigDecimal;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import siirtfistik.api.ortak.TaslakVeriKarari;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.isakislari.KantarTartimi;
import siirtfistik.cekirdek.isakislari.YeniTartim;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;

/**
 * TASLAK VERİ: TASLAK üreticilere (TaslakUreticiler, Order 1) kurgusal fişler.
 * Ağırlıklar ve plakalar uydurmadır. İlk fiş Gİ-05 kabul örneğidir
 * (1.250,500 − 15,933 = 1.234,567 kg).
 *
 * <p>Tarihler açılış gününe göredir (3, 2, 1 gün önce ve bugün), böylece
 * "aynı gün ikinci tartım" notu her açılışta görülebilir: Fatma Kaya'nın bugün
 * iki fişi var. Her fiş, o anın sabit saatiyle normal iş akışından geçer.
 *
 * <p>Bugünün iki fişi açılıştan 2 ve 1 saat öncedir; açılış gece 02:00'den
 * önceyse bu saatler dünün tarihine düşerdi. O durumda iki fiş gün başı ile
 * açılış arasına (üçte bir, üçte iki) konur: "bugün" her saatte bugündür
 * ({@code GeceYarisiTaslakTest}).
 */
@Component
class TaslakFisler {

    private final IKantarFisiKayitlari fisler;
    private final IUreticiKayitlari ureticiler;
    private final Clock saat;
    private final TaslakVeriKarari karar;

    TaslakFisler(TaslakVeriKarari karar, IKantarFisiKayitlari fisler, IUreticiKayitlari ureticiler, Clock saat) {
        this.karar = karar;
        this.fisler = fisler;
        this.ureticiler = ureticiler;
        this.saat = saat;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(2)
    void yukle() {
        if (!karar.yuklenecek()) {
            return;   // veritabanında kayıt var (K43)
        }
        LocalDate bugun = LocalDate.now(saat);
        LocalDateTime simdi = LocalDateTime.now(saat);
        tart(bugun.minusDays(3).atTime(LocalTime.of(9, 15)), 1, "1250.500", "15.933", "56 AB 101");
        tart(bugun.minusDays(3).atTime(LocalTime.of(10, 40)), 2, "842.250", "12.400", "56 FK 202");
        tart(bugun.minusDays(2).atTime(LocalTime.of(8, 55)), 3, "615.800", "9.300", "Parti 2026-031");
        tart(bugun.minusDays(1).atTime(LocalTime.of(11, 20)), 4, "2140.000", "31.500", "56 CK 404");
        tart(bugun.minusDays(1).atTime(LocalTime.of(15, 5)), 5, "3580.400", "48.750", "21 BT 505");
        LocalDateTime[] bugunku = bugunkuIkiAn(bugun, simdi);
        tart(bugunku[0], 2, "520.300", "8.100", "56 FK 202");
        tart(bugunku[1], 2, "310.750", "5.200", "56 FK 202");
    }

    /** Açılıştan 2 ve 1 saat önce; ama ikisi de bugünün içinde ve açılıştan sonra değil. */
    static LocalDateTime[] bugunkuIkiAn(LocalDate bugun, LocalDateTime simdi) {
        LocalDateTime gunBasi = bugun.atStartOfDay();
        if (!simdi.minusHours(2).isBefore(gunBasi)) {
            return new LocalDateTime[] {simdi.minusHours(2), simdi.minusHours(1)};
        }
        Duration gecen = Duration.between(gunBasi, simdi);
        return new LocalDateTime[] {gunBasi.plus(gecen.dividedBy(3)), gunBasi.plus(gecen.multipliedBy(2).dividedBy(3))};
    }

    private void tart(LocalDateTime an, long ureticiId, String brut, String dara, String plaka) {
        Clock oAn = Clock.fixed(an.atZone(saat.getZone()).toInstant(), saat.getZone());
        new KantarTartimi(fisler, ureticiler, oAn).tart(new YeniTartim(ureticiId,
                Agirlik.kg(new BigDecimal(brut)), Agirlik.kg(new BigDecimal(dara)), plaka));
    }
}
