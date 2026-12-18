package siirtfistik.api.ortak;

import java.math.BigDecimal;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.Oran;

/**
 * Formdan gelen metni değer tipine çevirir. Bu bir iş kuralı değil, okuma
 * işidir (K9): sayı değilse ya da 3'ten fazla ondalık varsa 400 döner.
 * Ondalık ayırıcı olarak hem "," hem "." kabul edilir; binlik ayırıcı kabul
 * edilmez ("1.250,5" reddedilir) — VARSAYIM (DOĞRULANMALI), S1.
 */
public final class MetinCevirici {

    private MetinCevirici() {
    }

    public static Agirlik agirlik(String metin, String alan, String ad) {
        if (metin == null || metin.isBlank()) {
            throw new GecersizIstek(alan, ad + " girilmelidir.");
        }
        String s = metin.strip().replace(',', '.');
        if (!s.matches("-?\\d+(\\.\\d+)?")) {
            throw new GecersizIstek(alan, ad + " bir sayı olmalıdır (ör. 1250,500); binlik ayırıcı kullanmayın.");
        }
        try {
            return Agirlik.kg(new BigDecimal(s));
        } catch (IllegalArgumentException e) {
            throw new GecersizIstek(alan, ad + " en fazla 3 ondalık (gram) olabilir.");
        }
    }

    /** Yüzde metni ("12,50" ya da "12.5"); 0–100 arası, en fazla 2 ondalık (K21). */
    public static Oran oran(String metin, String alan, String ad) {
        if (metin == null || metin.isBlank()) {
            throw new GecersizIstek(alan, ad + " girilmelidir (yoksa 0).");
        }
        String s = metin.strip().replace(',', '.');
        if (!s.matches("-?\\d+(\\.\\d+)?")) {
            throw new GecersizIstek(alan, ad + " bir sayı olmalıdır (ör. 12,50).");
        }
        try {
            return Oran.yuzde(new BigDecimal(s));
        } catch (IllegalArgumentException e) {
            throw new GecersizIstek(alan, ad + " 0 ile 100 arasında, en fazla 2 ondalık olmalıdır.");
        }
    }
}
