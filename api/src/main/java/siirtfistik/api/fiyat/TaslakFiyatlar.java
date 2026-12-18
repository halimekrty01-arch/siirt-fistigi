package siirtfistik.api.fiyat;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import siirtfistik.api.ortak.TaslakVeriKarari;
import siirtfistik.cekirdek.degerler.BirimFiyat;
import siirtfistik.cekirdek.isakislari.FisFiyatlandirma;
import siirtfistik.cekirdek.isakislari.FiyatGirisi;
import siirtfistik.cekirdek.isakislari.YeniGunlukFiyat;

/**
 * TASLAK VERİ (Order 4, kaliteden sonra): son üç gün için kurgusal günlük
 * fiyatlar — gerçek piyasa fiyatı DEĞİL.
 *
 * <p>Ekranda her durum görünsün diye bilerek:
 * <ul>
 *   <li>bugünün fiyatı girilmedi (kullanıcı ekranda girer);</li>
 *   <li>dünün "Kavlak" fiyatı yok → fiş #4 "fiyat yok" görünür (Gİ-10);</li>
 *   <li>fiş #2 fiyatlandırıldı, fiş #3 fiyatlandırılmayı bekliyor.</li>
 * </ul>
 */
@Component
class TaslakFiyatlar {

    private static final Map<String, String> TABAN = Map.of(
            "ANA_CITLAK_1", "285.50", "SINIF_2", "250.00", "KAVLAK", "210.00", "IC_FISTIK", "520.00");

    private final FiyatGirisi fiyatGirisi;
    private final FisFiyatlandirma fiyatlandirma;
    private final Clock saat;
    private final TaslakVeriKarari karar;

    TaslakFiyatlar(TaslakVeriKarari karar, FiyatGirisi fiyatGirisi, FisFiyatlandirma fiyatlandirma, Clock saat) {
        this.karar = karar;
        this.fiyatGirisi = fiyatGirisi;
        this.fiyatlandirma = fiyatlandirma;
        this.saat = saat;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(4)
    void yukle() {
        if (!karar.yuklenecek()) {
            return;   // veritabanında kayıt var (K43)
        }
        LocalDate bugun = LocalDate.now(saat);
        for (int gunOnce = 3; gunOnce >= 1; gunOnce--) {
            LocalDate gun = bugun.minusDays(gunOnce);
            BigDecimal artis = new BigDecimal("0.50").multiply(BigDecimal.valueOf(3 - gunOnce));
            for (String sinif : new String[] {"ANA_CITLAK_1", "SINIF_2", "KAVLAK", "IC_FISTIK"}) {
                if (gunOnce == 1 && sinif.equals("KAVLAK")) {
                    continue;
                }
                fiyatGirisi.gir(new YeniGunlukFiyat(gun, sinif,
                        BirimFiyat.tlKg(new BigDecimal(TABAN.get(sinif)).add(artis))));
            }
        }
        fiyatlandirma.fiyatlandir(2);
    }
}
