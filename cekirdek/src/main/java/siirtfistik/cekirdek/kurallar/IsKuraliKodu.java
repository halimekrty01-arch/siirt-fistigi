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

    // --- Üretici kaydı (Gİ-01; VARSAYIM S3, S21) ---

    /** Ad-soyad / ünvan boş. */
    AD_SOYAD_BOS,

    /** Kimlik numarası ne 11 haneli TC ne 10 haneli vergi numarası. */
    KIMLIK_NO_GECERSIZ,

    /** 11 hane ama TC kimlik numarası kontrol haneleri tutmuyor. */
    TC_KIMLIK_NO_GECERSIZ,

    /** Bu kimlik numarasıyla kayıtlı bir üretici zaten var. */
    KIMLIK_NO_ZATEN_KAYITLI,

    /** IBAN biçimi ya da kontrol hanesi hatalı. */
    IBAN_GECERSIZ,

    /** Telefon numarası 10 haneli bir cep telefonu değil. */
    TELEFON_GECERSIZ,

    // --- Kantar fişi (Gİ-04; K35) ---

    /** Tartım için seçilen üretici kayıtlı değil. */
    URETICI_BULUNAMADI,

    /** Fiş bu duruma geçemez: yalnızca bir sonraki duruma ilerlenir (VARSAYIM S24). */
    DURUM_GECISI_GECERSIZ,

    // --- Kalite sınıflandırması (Gİ-05, Gİ-07; K36) ---

    /** Analiz girilmek istenen kantar fişi yok. */
    FIS_BULUNAMADI,

    /** Fiş "Kalite Bekliyor" durumunda değil (ör. analizi zaten girilmiş). */
    FIS_KALITE_BEKLEMIYOR,

    /** Seçilen kalite sınıfı parametrelerde yok ya da kullanımdan kaldırılmış. */
    KALITE_SINIFI_BULUNAMADI,

    // --- Günlük fiyat ve fiyatlandırma (Gİ-09, Gİ-10; K37) ---

    /** Bu gün ve sınıf için fiyat zaten girilmiş: günde tek fiyat (VARSAYIM S16). */
    FIYAT_ZATEN_GIRILMIS,

    /** Fiş "Kalite Belirlendi" durumunda değil (ör. zaten fiyatlandırılmış). */
    FIS_FIYAT_BEKLEMIYOR,

    /** Fişin teslim günü için sınıfının fiyatı girilmemiş (Gİ-10, VARSAYIM S7). */
    FIYAT_BULUNAMADI,
}
