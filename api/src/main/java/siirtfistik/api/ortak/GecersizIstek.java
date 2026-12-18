package siirtfistik.api.ortak;

/**
 * İstek iş kuralına gelmeden geçersiz: zorunlu alan yok ya da bilinmeyen seçenek.
 * 400 olarak yanıtlanır; iş kuralı ihlali ({@code IsKuraliIhlali}) ise 422.
 */
public final class GecersizIstek extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String alan;

    public GecersizIstek(String alan, String mesaj) {
        super(mesaj);
        this.alan = alan;
    }

    public String alan() {
        return alan;
    }
}
