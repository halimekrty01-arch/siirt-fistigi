package siirtfistik.api;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Yalnızca testlerde: elle ileri alınabilen saat. Uygulama zamanı her yerde
 * enjekte edilen {@link Clock}'tan okuduğu için (K7), "tartım 10 Eylül'de,
 * analiz 11 Eylül'de" gibi tarihe bağlı kurallar HTTP üzerinden sınanabilir.
 */
final class AyarlanabilirSaat extends Clock {

    static final ZoneId BOLGE = ZoneId.of("Europe/Istanbul");

    private volatile Instant an;

    AyarlanabilirSaat(LocalDateTime baslangic) {
        ayarla(baslangic);
    }

    void ayarla(LocalDateTime yerelZaman) {
        an = yerelZaman.atZone(BOLGE).toInstant();
    }

    @Override
    public ZoneId getZone() {
        return BOLGE;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return Clock.fixed(an, zone);
    }

    @Override
    public Instant instant() {
        return an;
    }
}
