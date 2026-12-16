package siirtfistik.cekirdek.kurallar;

/**
 * Çiğnenebilecek iş kurallarının kodları (K22). Kod sabittir ve makine içindir
 * (API yanıtı, test); mesaj insan içindir ve değişebilir.
 *
 * <p>Yeni bir kural eklendiğinde buraya bir kod eklenir; mevcut kodun adı
 * değiştirilmez, çünkü dışarıdaki biri (arayüz, gizli testler) ona bağlı olabilir.
 */
public enum IsKuraliKodu {

    // --- Net ağırlık (NetAgirlikHesaplayici, Gİ-04, Gİ-05) ---

    /** Brüt ağırlık sıfır ya da eksi. */
    BRUT_SIFIR_VEYA_EKSI,

    /** Dara eksi. */
    DARA_EKSI,

    /** Dara brüte eşit ya da brütten büyük: tartılacak fıstık kalmıyor. */
    DARA_BRUTTEN_BUYUK_VEYA_ESIT,

    /**
     * Düşümlerden sonra net ağırlık sıfır ya da eksi.
     * VARSAYIM (DOĞRULANMALI) — S4: net tam 0 kg da kabul edilmez.
     */
    NET_AGIRLIK_SIFIR_VEYA_EKSI,
}
