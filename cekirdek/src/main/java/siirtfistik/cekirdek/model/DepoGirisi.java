package siirtfistik.cekirdek.model;

import java.time.LocalDate;
import java.util.Objects;
import siirtfistik.cekirdek.degerler.Agirlik;

/**
 * Bir fişten depo stokuna giren fıstık (Gİ-19). İngilizce: WarehouseStock'un
 * giriş hareketi. Stok miktarı girişlerin toplamıdır.
 *
 * <p>Adı bilerek "DepoHareketi" değil: çıkışlar (satış, depo firesi) ve stokun
 * depo/sınıf ayrımı AÇIK (S12, S17). VARSAYIM (DOĞRULANMALI) — S4: giriş net
 * ağırlıkla ve teslim anında yapılır.
 */
public record DepoGirisi(long id, LocalDate tarih, long fisId, String kaliteSinifiKodu, Agirlik miktar) {

    public DepoGirisi {
        Objects.requireNonNull(tarih, "tarih");
        Objects.requireNonNull(kaliteSinifiKodu, "kaliteSinifiKodu");
        Objects.requireNonNull(miktar, "miktar");
    }
}
