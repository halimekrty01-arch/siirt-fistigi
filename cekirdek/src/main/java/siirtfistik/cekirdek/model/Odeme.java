package siirtfistik.cekirdek.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Oran;
import siirtfistik.cekirdek.degerler.Para;

/**
 * Bir üreticiye yapılan ödemenin dökümü (Gİ-15, Gİ-16). İngilizce: Payment.
 *
 * <p>Zincir (K16): fiş tutarları → {@code odemeBrutu} → {@code kesintiler} →
 * {@code avansMahsuplari} → {@code netOdeme}. Bu kayıt hesabı YAPMAZ;
 * OdemeHesaplayici'nin sonucunu taşır.
 *
 * <p>Bir fiş, bir ödemenin {@code fisIdleri} listesindeyse ödenmiştir (Gİ-17).
 *
 * <p>Bilerek eksik — AÇIK (S20): ödeme durumu (hesaplandı, onaylandı, ödendi,
 * iptal) ve onayı kimin verdiği.
 */
public record Odeme(
        long id,
        long ureticiId,
        LocalDate odemeTarihi,
        List<Long> fisIdleri,
        Para odemeBrutu,
        List<KesintiSatiri> kesintiler,
        List<AvansMahsubu> avansMahsuplari,
        Para netOdeme) {

    /** Dökümde bir kesinti türünün satırı: hangi oranla ne kadar kesildi. */
    public record KesintiSatiri(String tur, Oran oran, Para tutar) {

        public KesintiSatiri {
            Objects.requireNonNull(tur, "tur");
            Objects.requireNonNull(oran, "oran");
            Objects.requireNonNull(tutar, "tutar");
        }
    }

    /** Dökümde bir avansın bu ödemeden mahsup edilen kısmı. */
    public record AvansMahsubu(long avansId, Para tutar) {

        public AvansMahsubu {
            Objects.requireNonNull(tutar, "tutar");
        }
    }

    public Odeme {
        Objects.requireNonNull(odemeTarihi, "odemeTarihi");
        Objects.requireNonNull(odemeBrutu, "odemeBrutu");
        Objects.requireNonNull(netOdeme, "netOdeme");
        // List.copyOf: değiştirilemez kopya alır ve null eleman içeren listeyi reddeder.
        // Dışarıdaki liste sonradan değişse bile ödeme dökümü değişmez.
        fisIdleri = List.copyOf(Objects.requireNonNull(fisIdleri, "fisIdleri"));
        kesintiler = List.copyOf(Objects.requireNonNull(kesintiler, "kesintiler"));
        avansMahsuplari = List.copyOf(Objects.requireNonNull(avansMahsuplari, "avansMahsuplari"));
    }
}
