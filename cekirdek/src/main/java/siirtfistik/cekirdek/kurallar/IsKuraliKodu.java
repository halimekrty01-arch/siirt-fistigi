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

    // --- Avans ve kesintiler (Gİ-12, Gİ-13, Gİ-14; K38) ---

    /** Kesinti türü boş. */
    KESINTI_TURU_BOS,

    /** Kesinti parametresinin bitişi başlangıcından önce. */
    KESINTI_TARIHLERI_GECERSIZ,

    /** Aynı tür için tarih aralıkları çakışıyor (uç günler dahil, Gİ-13). */
    KESINTI_TARIH_CAKISMASI,

    /** Bitirilmek istenen kesinti parametresi yok. */
    KESINTI_PARAMETRESI_BULUNAMADI,

    /** Kesinti parametresinin zaten bir bitiş tarihi var. */
    KESINTI_ZATEN_BITMIS,

    /** Kesintiler toplamı ödeme brütünü aşıyor. */
    KESINTI_TOPLAMI_BRUTU_ASIYOR,

    /** Avans tutarı sıfır ya da eksi. */
    AVANS_TUTARI_GECERSIZ,

    /** Avans veriliş tarihi bugünden sonra (VARSAYIM). */
    AVANS_TARIHI_GELECEKTE,

    // --- Ödeme (Gİ-15, Gİ-16, Gİ-17; K39) ---

    /** Üreticinin ödenecek ("Fiyatlandı" durumunda) fişi yok. */
    ODENECEK_FIS_YOK,

    // --- Raporlama (Gİ-21; K41) ---

    /** Rapor döneminin başlangıcı bitişinden sonra. */
    RAPOR_TARIHLERI_GECERSIZ,

    // --- Kullanıcı yönetimi (GİO-09; K55; VARSAYIM S22) ---

    /** Kullanıcı adı 3–32 karakter değil ya da harf/rakam/. _ - dışında karakter içeriyor. */
    KULLANICI_ADI_GECERSIZ,

    /** Bu kullanıcı adıyla kayıtlı biri zaten var (pasif olsa da). */
    KULLANICI_ADI_ZATEN_KAYITLI,

    /** Adı verilen kullanıcı yok. */
    KULLANICI_BULUNAMADI,

    /** Yeni parola en az 8 karakter değil ya da kullanıcı adıyla aynı (VARSAYIM S22). */
    PAROLA_ZAYIF,

    /** Parola değiştirirken girilen mevcut parola yanlış. */
    PAROLA_YANLIS,

    /** Son aktif yöneticinin rolü değiştirilemez, pasifleştirilemez: sisteme kimse yönetemez hâle gelirdi. */
    SON_YONETICI,

    /** Adı verilen yedek dosyası yok (K56); yalnızca adreste, 404. */
    YEDEK_BULUNAMADI,
}
