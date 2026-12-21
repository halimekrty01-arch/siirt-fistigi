package siirtfistik.cekirdek.isakislari;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.kayitlar.IKullaniciKayitlari;
import siirtfistik.cekirdek.model.Kullanici;

/**
 * Kullanıcı adı ve parolayı denetler (GİO-09). Oturumun kendisi (çerez,
 * süre) api'nin işidir; burada yalnızca "bu kişi kim?" sorusu cevaplanır.
 *
 * <p>Kullanıcı yoksa, pasifse ya da parola yanlışsa aynı cevap ({@code empty}) döner:
 * dışarıdan hangi kullanıcı adlarının var olduğu anlaşılmasın.
 */
public final class OturumAcma {

    private final IKullaniciKayitlari kullanicilar;

    public OturumAcma(IKullaniciKayitlari kullanicilar) {
        this.kullanicilar = Objects.requireNonNull(kullanicilar, "kullanicilar");
    }

    public Optional<Kullanici> dogrula(String kullaniciAdi, String parola) {
        if (kullaniciAdi == null || kullaniciAdi.isBlank() || parola == null) {
            return Optional.empty();
        }
        return kullanicilar.bul(kullaniciAdi.strip().toLowerCase(Locale.ROOT))
                .filter(Kullanici::aktif)
                .filter(k -> k.parola().dogrula(parola));
    }
}
