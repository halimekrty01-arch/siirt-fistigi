package siirtfistik.cekirdek.model;

/**
 * Kantar fişinin iş akışındaki yeri (K35). Sıra önemlidir: fiş yalnızca bir
 * sonraki duruma geçer ({@code kurallar.FisDurumGecisi}).
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S24: durumlar kullanıcı isteğinden alındı; iptal,
 * düzeltme ya da "ödendi" durumu yok.
 */
public enum FisDurumu {
    /** Kantarda brüt ve dara alındı. */
    TARTILDI,
    /** Nem, yabancı madde ve sınıf girilmesini bekliyor (M3). */
    KALITE_BEKLIYOR,
    /** Birim fiyat uygulandı — Fiyat modülü yazılınca; şimdilik AÇIK. */
    FIYATLANDI,
    /** Ödeme listesine girebilir — Ödeme modülü yazılınca; şimdilik AÇIK. */
    ODEMEYE_HAZIR,
}
