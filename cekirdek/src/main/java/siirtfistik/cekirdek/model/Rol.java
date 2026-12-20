package siirtfistik.cekirdek.model;

/**
 * Sistemi kullanan kişinin rolü (PAYDASLAR.md, 1. katman). İngilizce: Role.
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S22: beş ayrı rol; küçük bir kooperatifte bir
 * kişi birden çok rolü üstlenebilir, bu durumda ona {@link #YONETICI} ya da
 * ileride çoklu rol verilir (AÇIK). Hangi rolün neyi yapabileceği
 * {@code YetkiKurali}'ndaki tek tablodadır.
 */
public enum Rol {
    KANTAR_GOREVLISI("Kantar görevlisi"),
    KALITE_KONTROLCU("Kalite kontrolcü"),
    MUHASEBE("Muhasebe"),
    DEPO_SORUMLUSU("Depo sorumlusu"),
    YONETICI("Yönetici");

    private final String ad;

    Rol(String ad) {
        this.ad = ad;
    }

    /** Ekranda görünen ad. */
    public String ad() {
        return ad;
    }
}
