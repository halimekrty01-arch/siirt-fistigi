package siirtfistik.api.ortak;

import java.util.Objects;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

/**
 * Adresteki numarayla kayıt yok (detay uç noktaları, örn.
 * {@code GET /api/ureticiler/999}). {@link HataYakalayici} bunu 404 ve
 * {@code {kod, mesaj, alan: null}} gövdesiyle döner (K46).
 *
 * <p>İş kuralı ihlali değildir: istekteki bir alanın gösterdiği kayıt yoksa
 * (örn. tartımda {@code ureticiId}) cekirdek {@code IsKuraliIhlali} atar ve 422
 * döner. Ayrım: 404 "bu adreste kayıt yok", 422 "gönderdiğin numaranın kaydı
 * yok" — VARSAYIM (DOĞRULANMALI), S31.
 */
public final class KayitBulunamadi extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final IsKuraliKodu kod;

    public KayitBulunamadi(IsKuraliKodu kod, String mesaj) {
        super(mesaj);
        this.kod = Objects.requireNonNull(kod, "kod");
    }

    public IsKuraliKodu kod() {
        return kod;
    }
}
