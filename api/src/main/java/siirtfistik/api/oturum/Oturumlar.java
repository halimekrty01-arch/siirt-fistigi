package siirtfistik.api.oturum;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Açık oturumlar (K54): rastgele anahtar → kullanıcı adı ve bitiş anı.
 * Bellektedir: uygulama yeniden açılınca herkes yeniden giriş yapar.
 * Süre {@link #OMUR} (bir iş günü) — VARSAYIM (DOĞRULANMALI), S22.
 * Saat enjekte edilir (K7).
 */
@Component
public class Oturumlar {

    /** Oturum süresi: girişten itibaren 12 saat. */
    public static final Duration OMUR = Duration.ofHours(12);

    private record Kayit(String kullaniciAdi, Instant bitis) {
    }

    private final Map<String, Kayit> acik = new ConcurrentHashMap<>();
    private final SecureRandom rastgele = new SecureRandom();
    private final Clock saat;

    public Oturumlar(Clock saat) {
        this.saat = saat;
    }

    /** Yeni oturum açar, anahtarını döner (çereze yazılır). */
    public String ac(String kullaniciAdi) {
        byte[] bayt = new byte[32];
        rastgele.nextBytes(bayt);
        String anahtar = Base64.getUrlEncoder().withoutPadding().encodeToString(bayt);
        acik.put(anahtar, new Kayit(kullaniciAdi, saat.instant().plus(OMUR)));
        return anahtar;
    }

    /** Anahtarın kullanıcı adı; anahtar yok ya da süresi dolmuşsa boş. */
    public Optional<String> kim(String anahtar) {
        if (anahtar == null) {
            return Optional.empty();
        }
        Kayit k = acik.get(anahtar);
        if (k == null) {
            return Optional.empty();
        }
        if (!saat.instant().isBefore(k.bitis())) {
            acik.remove(anahtar);
            return Optional.empty();
        }
        return Optional.of(k.kullaniciAdi());
    }

    /** Kullanıcının bütün oturumlarını kapatır; {@code haric} (varsa) açık kalır. Parola değişince (K55). */
    public void kapatHepsi(String kullaniciAdi, String haric) {
        acik.entrySet().removeIf(e -> e.getValue().kullaniciAdi().equals(kullaniciAdi) && !e.getKey().equals(haric));
    }

    public void kapat(String anahtar) {
        if (anahtar != null) {
            acik.remove(anahtar);
        }
    }
}
