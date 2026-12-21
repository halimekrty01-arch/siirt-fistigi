package siirtfistik.cekirdek.kurallar;

/**
 * Kayıt yapan (veriyi değiştiren) işlemler; her biri {@link YetkiKurali}'nda
 * hangi rollerin yapabileceğiyle eşlenir. Okuma (listeler, raporlar) bu
 * listede yoktur: giriş yapmış herkes okuyabilir — VARSAYIM (DOĞRULANMALI), S22.
 */
public enum YetkiliIslem {
    URETICI_KAYDI("Üretici ekleme ve güncelleme"),
    KANTAR_TARTIMI("Kantar tartımı"),
    KALITE_ANALIZI("Kalite analizi"),
    FIYAT_GIRISI("Günlük fiyat girişi"),
    FIS_FIYATLANDIRMA("Fiş fiyatlandırma"),
    AVANS_KAYDI("Avans verme"),
    KESINTI_PARAMETRESI("Kesinti oranları"),
    ODEME_KAYDI("Ödeme kaydı"),
    /** Kullanıcı ekleme, rol değiştirme, pasifleştirme, parola sıfırlama (K55). */
    KULLANICI_YONETIMI("Kullanıcı yönetimi"),
    /** Veritabanı yedeğini görme ve indirme (K56, GİO-05); yedekte kişisel veri var (S21). */
    YEDEKLEME("Veritabanı yedeği");

    private final String ad;

    YetkiliIslem(String ad) {
        this.ad = ad;
    }

    /** Ekranda görünen ad. */
    public String ad() {
        return ad;
    }
}
