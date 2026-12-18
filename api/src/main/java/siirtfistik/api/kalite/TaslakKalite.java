package siirtfistik.api.kalite;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import siirtfistik.api.ortak.TaslakVeriKarari;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.isakislari.KaliteSiniflandirma;
import siirtfistik.cekirdek.isakislari.YeniKaliteAnalizi;
import siirtfistik.cekirdek.kayitlar.ICalismaBirimi;
import siirtfistik.cekirdek.kayitlar.IDepoGirisiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteAnaliziKayitlari;
import siirtfistik.cekirdek.kayitlar.IKaliteSinifiKayitlari;
import siirtfistik.cekirdek.kayitlar.IKantarFisiKayitlari;
import siirtfistik.cekirdek.model.KaliteSinifi;

/**
 * TASLAK VERİ (Order 3, fişlerden sonra): kalite sınıfı parametreleri ve
 * eski fişlerin üçüne kurgusal analiz.
 *
 * <p>Sınıf adları kullanıcı isteğinden alındı (S6: gerçek liste AÇIK). Kodlar
 * Türkçe karaktersiz sabit metinlerdir; ad değişebilir, kod değişmez.
 * Fiş #1 (Gİ-05 kabul örneği) bilerek BEKLEYEN bırakıldı: kabul testi ekranda
 * elle yapılabilsin.
 */
@Component
class TaslakKalite {

    private final IKaliteSinifiKayitlari siniflar;
    private final IKantarFisiKayitlari fisler;
    private final IKaliteAnaliziKayitlari analizler;
    private final IDepoGirisiKayitlari depoGirisleri;
    private final Clock saat;
    private final ICalismaBirimi birim;
    private final TaslakVeriKarari karar;

    TaslakKalite(TaslakVeriKarari karar, IKaliteSinifiKayitlari siniflar, IKantarFisiKayitlari fisler,
            IKaliteAnaliziKayitlari analizler, IDepoGirisiKayitlari depoGirisleri, Clock saat, ICalismaBirimi birim) {
        this.karar = karar;
        this.siniflar = siniflar;
        this.fisler = fisler;
        this.analizler = analizler;
        this.depoGirisleri = depoGirisleri;
        this.saat = saat;
        this.birim = birim;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(3)
    void yukle() {
        if (!karar.yuklenecek()) {
            return;   // veritabanında kayıt var (K43)
        }
        List.of(
                new KaliteSinifi("ANA_CITLAK_1", "1. Sınıf Ana Çıtlak", true),
                new KaliteSinifi("SINIF_2", "2. Sınıf", true),
                new KaliteSinifi("KAVLAK", "Kavlak", true),
                new KaliteSinifi("IC_FISTIK", "İç Fıstık", true))
                .forEach(siniflar::ekle);

        LocalDate bugun = LocalDate.now(saat);
        analiz(bugun.minusDays(2).atTime(LocalTime.of(14, 0)), 2, "ANA_CITLAK_1", "9.80", "1.50");
        analiz(bugun.minusDays(1).atTime(LocalTime.of(16, 30)), 3, "SINIF_2", "14.20", "3.10");
        analiz(bugun.minusDays(1).atTime(LocalTime.of(18, 0)), 4, "KAVLAK", "11.00", "4.75");
    }

    private void analiz(LocalDateTime an, long fisId, String sinif, String nem, String ym) {
        Clock oAn = Clock.fixed(an.atZone(saat.getZone()).toInstant(), saat.getZone());
        new KaliteSiniflandirma(fisler, siniflar, analizler, depoGirisleri, oAn, birim).kaydet(new YeniKaliteAnalizi(fisId, sinif,
                Oran.yuzde(new BigDecimal(nem)), Oran.yuzde(new BigDecimal(ym))));
    }
}
