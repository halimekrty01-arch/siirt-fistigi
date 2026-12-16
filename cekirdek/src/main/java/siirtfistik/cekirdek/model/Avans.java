package siirtfistik.cekirdek.model;

import java.time.LocalDate;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Para;

/**
 * Üreticiye teslimattan önce verilen para (Gİ-12). İngilizce: AdvanceDeduction'ın
 * avans yarısı; kesinti ayrı bir kavramdır ({@link KesintiParametresi}, K16, K32).
 *
 * <p>Avansın ne kadarının mahsup edildiği burada saklanmaz; ödemelerin
 * {@link Odeme#avansMahsuplari()} kayıtlarından çıkar.
 *
 * <p>Bilerek eksik — AÇIK (S18): avansın nakit mi ayni mi (gübre, ilaç) olduğu.
 */
public record Avans(long id, long ureticiId, LocalDate verilisTarihi, Para tutar) {

    public Avans {
        Objects.requireNonNull(verilisTarihi, "verilisTarihi");
        Objects.requireNonNull(tutar, "tutar");
    }
}
