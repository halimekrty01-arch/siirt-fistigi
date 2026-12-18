package siirtfistik.cekirdek.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.degerler.Agirlik;

/**
 * Bir teslimatın kantar fişi (Gİ-04). İngilizce: WeighingTicket.
 *
 * <p>K35 — iki aşama: bu kayıt yalnızca kantarda bilinenleri tutar (brüt, dara,
 * tartım neti). Nem, yabancı madde, kalite sınıfı ve kesin net, kalite adımında
 * ayrı bir kayıtta tutulur (M3). Böylece hiçbir alan "henüz boş" kalmaz.
 *
 * <p>{@code durumGecmisi} boş olamaz; fişin şu anki durumu son kayıttır.
 * Durumu ayrı bir alanda tutmadık: iki alan birbiriyle çelişebilirdi.
 *
 * <p>VARSAYIM (DOĞRULANMALI): her tartım ayrı fiştir (S15); tartım zamanı sunucu
 * saatinden alınır (S16); plaka/parti no serbest metindir ve isteğe bağlıdır
 * (S25). "Ödendi mi?" bilgisi {@link Odeme#fisIdleri()} içindedir.
 */
public record KantarFisi(
        long id,
        long ureticiId,
        LocalDateTime tartimZamani,
        Optional<String> plakaVeyaPartiNo,
        Agirlik brut,
        Agirlik dara,
        Agirlik tartimNeti,
        List<DurumKaydi> durumGecmisi) {

    public KantarFisi {
        Objects.requireNonNull(tartimZamani, "tartimZamani");
        Objects.requireNonNull(plakaVeyaPartiNo, "plakaVeyaPartiNo (yoksa Optional.empty())");
        Objects.requireNonNull(brut, "brut");
        Objects.requireNonNull(dara, "dara");
        Objects.requireNonNull(tartimNeti, "tartimNeti");
        durumGecmisi = List.copyOf(durumGecmisi);
        if (durumGecmisi.isEmpty()) {
            throw new IllegalArgumentException("Fişin en az bir durum kaydı olmalıdır.");
        }
    }

    /** Şu anki durum: geçmişin son kaydı. */
    public FisDurumu durum() {
        return durumGecmisi.getLast().durum();
    }
}
