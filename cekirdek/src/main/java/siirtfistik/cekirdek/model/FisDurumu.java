package siirtfistik.cekirdek.model;

/**
 * Kantar fişinin iş akışındaki yeri (K35). Hangi durumdan hangisine
 * geçilebileceği {@code kurallar.FisDurumGecisi}'ndeki açık tablodadır; buradaki
 * yazılış sırasının anlamı yoktur (K44). Her durum, iki iş sorusunun cevabını
 * yapıcısında açıkça verir; yeni bir durum eklenirse derleyici bu cevapları ister.
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S24: durumlar kullanıcı isteğinden alındı; iptal,
 * düzeltme ya da "ödendi" durumu yok.
 */
public enum FisDurumu {
    /** Kantarda brüt ve dara alındı. */
    TARTILDI(true, true),
    /** Nem, yabancı madde ve sınıf girilmesini bekliyor. */
    KALITE_BEKLIYOR(true, true),
    /**
     * Kalite analizi girildi, kesin net hesaplandı (K36). Kullanıcı isteğindeki
     * akışta yoktu: fiyat kuralı AÇIK iken fişi "Fiyatlandı" göstermemek için
     * eklendi — VARSAYIM (DOĞRULANMALI), S24.
     */
    KALITE_BELIRLENDI(false, true),
    /** Birim fiyat uygulandı, fiş tutarı sabitlendi (K37); ödemeye girebilir. */
    FIYATLANDI(false, false),
    /** Bir ödemeye girdi (K39); onay/iptal AÇIK (S20, S28). */
    ODEMEYE_HAZIR(false, false);

    private final boolean kantardaBekliyor;
    private final boolean fiyatBekliyor;

    FisDurumu(boolean kantardaBekliyor, boolean fiyatBekliyor) {
        this.kantardaBekliyor = kantardaBekliyor;
        this.fiyatBekliyor = fiyatBekliyor;
    }

    /**
     * Kalitesi henüz belirlenmedi: fıstık depoya girmedi, stok ekranında
     * "kantarda bekleyen" sayılır (K40, {@code StokHesaplayici}).
     */
    public boolean kantardaBekliyor() {
        return kantardaBekliyor;
    }

    /**
     * Henüz fiyatlanmadı: ödemeye giremez, bekler (K39,
     * {@code UreticiOdemesi.odemeyeGirmeyenFisler}).
     */
    public boolean fiyatBekliyor() {
        return fiyatBekliyor;
    }
}
