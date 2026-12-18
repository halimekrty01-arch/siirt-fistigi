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
    /** Nem, yabancı madde ve sınıf girilmesini bekliyor. */
    KALITE_BEKLIYOR,
    /**
     * Kalite analizi girildi, kesin net hesaplandı (K36). Kullanıcı isteğindeki
     * akışta yoktu: fiyat kuralı AÇIK iken fişi "Fiyatlandı" göstermemek için
     * eklendi — VARSAYIM (DOĞRULANMALI), S24.
     */
    KALITE_BELIRLENDI,
    /** Birim fiyat uygulandı — Fiyat modülü yazılınca; şimdilik AÇIK. */
    FIYATLANDI,
    /** Ödeme listesine girebilir — Ödeme modülü yazılınca; şimdilik AÇIK. */
    ODEMEYE_HAZIR,
}
