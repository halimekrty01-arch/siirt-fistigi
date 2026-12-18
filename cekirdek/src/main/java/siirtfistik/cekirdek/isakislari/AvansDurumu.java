package siirtfistik.cekirdek.isakislari;

import java.util.Objects;
import siirtfistik.cekirdek.degerler.Para;
import siirtfistik.cekirdek.kayitlar.IAvansKayitlari;
import siirtfistik.cekirdek.model.Avans;

/**
 * Üreticinin açık (henüz mahsup edilmemiş) avans toplamı (Gİ-12; K38).
 *
 * <p>Ödeme modülü (M6) henüz yok, hiçbir avans mahsup edilmedi: açık avans =
 * verilen avansların toplamı. Mahsup gelince yalnızca bu sınıf değişir
 * (ödemelerin {@code avansMahsuplari} toplamı düşülür).
 */
public final class AvansDurumu {

    private final IAvansKayitlari avanslar;

    public AvansDurumu(IAvansKayitlari avanslar) {
        this.avanslar = Objects.requireNonNull(avanslar, "avanslar");
    }

    public Para acikAvansToplami(long ureticiId) {
        return Para.hepsiniTopla(avanslar.ureticininAvanslari(ureticiId).stream().map(Avans::tutar).toList());
    }
}
