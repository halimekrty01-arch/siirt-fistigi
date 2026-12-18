package siirtfistik.cekirdek.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Agirlik;
import siirtfistik.cekirdek.degerler.BirimFiyat;
import siirtfistik.cekirdek.degerler.Para;

/**
 * Bir kantar fişine uygulanan fiyat ve fiş tutarı (Gİ-10, Gİ-11; K37).
 *
 * <p>Fişe ve analize gömülmez, ayrı kayıttır (kalite analizinde olduğu gibi).
 * Fiyatlandırma anındaki değerler saklanır; günün fiyatı sonradan değişse bile
 * fiş tutarı değişmez — fiyat düzeltmesi AÇIK (S26).
 *
 * @param fiyatTarihi uygulanan günlük fiyatın tarihi (teslim günü — VARSAYIM S7)
 * @param net         kalite analizindeki kesin net
 * @param tutar       net × birim fiyat, kuruşa bir kez yuvarlanmış (Gİ-11)
 */
public record FisFiyati(
        long fisId,
        LocalDateTime zaman,
        LocalDate fiyatTarihi,
        String kaliteSinifiKodu,
        Agirlik net,
        BirimFiyat birimFiyat,
        Para tutar) {

    public FisFiyati {
        Objects.requireNonNull(zaman, "zaman");
        Objects.requireNonNull(fiyatTarihi, "fiyatTarihi");
        Objects.requireNonNull(kaliteSinifiKodu, "kaliteSinifiKodu");
        Objects.requireNonNull(net, "net");
        Objects.requireNonNull(birimFiyat, "birimFiyat");
        Objects.requireNonNull(tutar, "tutar");
    }
}
