package siirtfistik.api.ortak;

import java.math.BigDecimal;
import siirtfistik.cekirdek.degerler.Agirlik;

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
}
