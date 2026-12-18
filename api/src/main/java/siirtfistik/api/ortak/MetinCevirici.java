package siirtfistik.api.ortak;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.BirimFiyat;
import siirtfistik.cekirdek.degerler.Para;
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

    /** TL/kg metni ("285,50"); sıfırdan büyük, en fazla 2 ondalık (K21, Gİ-09). */
    public static BirimFiyat birimFiyat(String metin, String alan, String ad) {
        if (metin == null || metin.isBlank()) {
            throw new GecersizIstek(alan, ad + " girilmelidir.");
        }
        String s = metin.strip().replace(',', '.');
        if (!s.matches("-?\\d+(\\.\\d+)?")) {
            throw new GecersizIstek(alan, ad + " bir sayı olmalıdır (ör. 285,50); binlik ayırıcı kullanmayın.");
        }
        try {
            return BirimFiyat.tlKg(new BigDecimal(s));
        } catch (IllegalArgumentException e) {
            throw new GecersizIstek(alan, ad + " sıfırdan büyük, en fazla 2 ondalık (kuruş) olmalıdır.");
        }
    }

    /** TL metni ("4000,50"); en fazla 2 ondalık (K20). İşaret kuralı iş akışındadır. */
    public static Para para(String metin, String alan, String ad) {
        if (metin == null || metin.isBlank()) {
            throw new GecersizIstek(alan, ad + " girilmelidir.");
        }
        String s = metin.strip().replace(',', '.');
        if (!s.matches("-?\\d+(\\.\\d+)?")) {
            throw new GecersizIstek(alan, ad + " bir sayı olmalıdır (ör. 4000,50); binlik ayırıcı kullanmayın.");
        }
        try {
            return Para.tl(new BigDecimal(s));
        } catch (IllegalArgumentException e) {
            throw new GecersizIstek(alan, ad + " en fazla 2 ondalık (kuruş) olabilir.");
        }
    }

    /** ISO tarih ("2026-12-18"), tarayıcının tarih alanının gönderdiği biçim. */
    public static LocalDate tarih(String metin, String alan, String ad) {
        if (metin == null || metin.isBlank()) {
            throw new GecersizIstek(alan, ad + " girilmelidir.");
        }
        try {
            return LocalDate.parse(metin.strip());
        } catch (DateTimeParseException e) {
            throw new GecersizIstek(alan, ad + " YYYY-AA-GG biçiminde olmalıdır.");
        }
    }
}
