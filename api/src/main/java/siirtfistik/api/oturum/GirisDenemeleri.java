package siirtfistik.api.oturum;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Parola tahminine karşı sınır (K55): aynı kullanıcı adına üst üste
 * {@value #EN_COK_HATA} yanlış parola girilirse o ad {@link #BEKLEME} boyunca
 * giriş yapamaz (429 {@code COK_FAZLA_DENEME}). Doğru giriş sayacı sıfırlar.
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S22: sayılar tahmindir. Bellekte tutulur
 * (uygulama yeniden başlayınca sıfırlanır). Bilinen ödünleşim: adı bilen biri
 * yanlış parola deneyerek o kişiyi 5 dakika dışarıda bırakabilir.
 */
@Component
public class GirisDenemeleri {

    public static final int EN_COK_HATA = 5;
    public static final Duration BEKLEME = Duration.ofMinutes(5);

    private record Durum(int hata, Instant kilitBitisi) {
    }

    private final Map<String, Durum> durumlar = new ConcurrentHashMap<>();
    private final Clock saat;

    public GirisDenemeleri(Clock saat) {
        this.saat = saat;
    }

    private static String anahtar(String ad) {
        return ad == null ? "" : ad.strip().toLowerCase(Locale.ROOT);
    }

    /** Kilitliyse 429 atar. */
    public void denetle(String kullaniciAdi) {
        Durum d = durumlar.get(anahtar(kullaniciAdi));
        if (d != null && d.kilitBitisi() != null) {
            Instant simdi = saat.instant();
            if (simdi.isBefore(d.kilitBitisi())) {
                throw OturumHatasi.cokFazlaDeneme(Duration.between(simdi, d.kilitBitisi()).toSeconds());
            }
            durumlar.remove(anahtar(kullaniciAdi));
        }
    }

    public void basarisiz(String kullaniciAdi) {
        durumlar.compute(anahtar(kullaniciAdi), (k, d) -> {
            int hata = (d == null ? 0 : d.hata()) + 1;
            return new Durum(hata, hata >= EN_COK_HATA ? saat.instant().plus(BEKLEME) : null);
        });
    }

    public void basarili(String kullaniciAdi) {
        durumlar.remove(anahtar(kullaniciAdi));
    }
}
