package siirtfistik.cekirdek.kurallar;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import siirtfistik.cekirdek.model.Rol;

/**
 * Hangi rol hangi kayıt işlemini yapabilir? (GİO-09, S22) Saf kural: G/Ç yok.
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S22: aşağıdaki tablo PAYDASLAR.md'deki iş
 * tanımlarından çıkarıldı; müşteriye sorulacak ("Bugünün fiyatını kim girer;
 * aynı kişi avans da verebilir mi?"). Cevap gelince yalnızca bu tablo değişir.
 *
 * <ul>
 *   <li>Kantar görevlisi: tartım; kantarda yeni gelen üreticiyi de kaydeder.</li>
 *   <li>Kalite kontrolcü: kalite analizi.</li>
 *   <li>Muhasebe: üretici (IBAN) bilgisi, günlük fiyat, fiş fiyatlandırma,
 *       avans, kesinti oranları, ödeme.</li>
 *   <li>Depo sorumlusu: yalnızca okur (depoda kayıt işlemi yok; çıkış AÇIK, S12).</li>
 *   <li>Yönetici: hepsi.</li>
 * </ul>
 * Okuma işlemleri tabloda değildir: giriş yapmış her rol okur. Kim neyi
 * görür sorusu (ör. kantar görevlisi IBAN'ı görür mü) AÇIK, S21; kişisel
 * veri herkese maskeli gider (K34).
 *
 * <p>Tablo açıktır (K44 gibi): enum sırasına dayanan karar yoktur.
 * {@code YetkiKuraliTest} her rolün tabloda satırı olduğunu denetler.
 */
public final class YetkiKurali {

    private static final Map<Rol, Set<YetkiliIslem>> TABLO;

    static {
        Map<Rol, Set<YetkiliIslem>> t = new EnumMap<>(Rol.class);
        t.put(Rol.KANTAR_GOREVLISI, EnumSet.of(YetkiliIslem.KANTAR_TARTIMI, YetkiliIslem.URETICI_KAYDI));
        t.put(Rol.KALITE_KONTROLCU, EnumSet.of(YetkiliIslem.KALITE_ANALIZI));
        t.put(Rol.MUHASEBE, EnumSet.of(YetkiliIslem.URETICI_KAYDI, YetkiliIslem.FIYAT_GIRISI,
                YetkiliIslem.FIS_FIYATLANDIRMA, YetkiliIslem.AVANS_KAYDI, YetkiliIslem.KESINTI_PARAMETRESI,
                YetkiliIslem.ODEME_KAYDI));
        t.put(Rol.DEPO_SORUMLUSU, EnumSet.noneOf(YetkiliIslem.class));
        t.put(Rol.YONETICI, EnumSet.allOf(YetkiliIslem.class));
        t.replaceAll((rol, islemler) -> Collections.unmodifiableSet(islemler));
        TABLO = Collections.unmodifiableMap(t);
    }

    private YetkiKurali() {
    }

    /** Tabloda satırı olan roller (bekçi test {@link Rol#values()} ile karşılaştırır). */
    static Set<Rol> tanimliRoller() {
        return TABLO.keySet();
    }

    public static boolean izinliMi(Rol rol, YetkiliIslem islem) {
        Objects.requireNonNull(islem, "islem");
        return TABLO.getOrDefault(Objects.requireNonNull(rol, "rol"), Set.of()).contains(islem);
    }

    /** Rolün yapabileceği kayıt işlemleri (tanım sırasıyla). */
    public static List<YetkiliIslem> izinliIslemler(Rol rol) {
        return List.copyOf(TABLO.getOrDefault(Objects.requireNonNull(rol, "rol"), Set.of()));
    }

    /** İşlemi yapabilen roller (tanım sırasıyla); ekrandaki "kimler yapabilir" notu için. */
    public static List<Rol> yapabilenRoller(YetkiliIslem islem) {
        Objects.requireNonNull(islem, "islem");
        return TABLO.entrySet().stream().filter(e -> e.getValue().contains(islem)).map(Map.Entry::getKey).toList();
    }
}
