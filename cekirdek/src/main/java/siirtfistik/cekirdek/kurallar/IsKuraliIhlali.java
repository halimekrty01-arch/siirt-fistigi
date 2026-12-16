package siirtfistik.cekirdek.kurallar;

import java.util.Objects;

/**
 * Bir iş kuralı çiğnendiğinde fırlatılan hata (K22, Gİ-22). Hesap o noktada
 * durur, sonuç üretilmez; böylece yarım ya da yanlış bir kayıt oluşamaz.
 *
 * <p>Neden {@link IllegalArgumentException} değil? O, programlama hatası
 * anlamına gelir (ör. 3 ondalıklı Para). Bu ise kullanıcının düzeltebileceği bir
 * veri sorunudur; ayrı tip olması API'nin ikisini ayrı yanıtlamasını sağlar.
 */
public final class IsKuraliIhlali extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final IsKuraliKodu kod;

    public IsKuraliIhlali(IsKuraliKodu kod, String mesaj) {
        super(Objects.requireNonNull(mesaj, "mesaj"));
        this.kod = Objects.requireNonNull(kod, "kod");
    }

    /** Hangi kuralın çiğnendiği. */
    public IsKuraliKodu kod() {
        return kod;
    }
}
