package siirtfistik.cekirdek.isakislari;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import siirtfistik.cekirdek.kayitlar.ICalismaBirimi;
import siirtfistik.cekirdek.kayitlar.IKesintiParametresiKayitlari;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;
import siirtfistik.cekirdek.model.KesintiParametresi;

/**
 * Kesinti oranlarının girişi ve bitirilmesi (Gİ-13; K14, K38).
 *
 * <p>Kurallar: tür boş olamaz; bitiş başlangıçtan önce olamaz; <b>aynı tür için
 * tarih aralıkları çakışamaz</b> (uç günler dahil, bitiş boşsa süresiz). Tür
 * karşılaştırması büyük/küçük harf ve baştaki/sondaki boşluk farkını yok sayar
 * ("Stopaj" = " stopaj").
 *
 * <p>Oran değişince kullanıcı eski kaydı önce {@link #bitir} ile kapatır, sonra
 * yenisini girer; hiçbir kayıt kendiliğinden değişmez (K38). Bitir yalnızca
 * süresiz kayda bir kez uygulanır; girilen oranın düzeltilmesi AÇIK (S27).
 *
 * <p>Çakışma denetimi ve yazma tek işlemdedir ({@link ICalismaBirimi}): "oku →
 * denetle → yaz" arasına başka bir yazma giremez; diğer çok adımlı akışlarla
 * aynı (K43, S32).
 */
public final class KesintiParametresiGirisi {

    private static final Locale TURKCE = Locale.forLanguageTag("tr");

    private final IKesintiParametresiKayitlari kayitlar;
    private final ICalismaBirimi birim;

    public KesintiParametresiGirisi(IKesintiParametresiKayitlari kayitlar, ICalismaBirimi birim) {
        this.kayitlar = Objects.requireNonNull(kayitlar, "kayitlar");
        this.birim = Objects.requireNonNull(birim, "birim");
    }

    /** @throws IsKuraliIhlali bir kural çiğnenirse; bu durumda hiçbir şey kaydedilmez */
    public KesintiParametresi gir(YeniKesintiParametresi girdi) {
        Objects.requireNonNull(girdi, "girdi");
        return birim.tekIslemde(() -> girIslemde(girdi));
    }

    private KesintiParametresi girIslemde(YeniKesintiParametresi girdi) {
        String tur = girdi.tur() == null ? "" : girdi.tur().strip();
        if (tur.isEmpty()) {
            throw new IsKuraliIhlali(IsKuraliKodu.KESINTI_TURU_BOS, "Kesinti türü girilmelidir.");
        }
        tarihleriDenetle(girdi.baslangic(), girdi.bitis());
        for (KesintiParametresi p : kayitlar.hepsi()) {
            if (ayniTur(p.tur(), tur) && cakisir(p.baslangic(), p.bitis(), girdi.baslangic(), girdi.bitis())) {
                throw new IsKuraliIhlali(IsKuraliKodu.KESINTI_TARIH_CAKISMASI,
                        "'" + p.tur() + "' için " + aralik(p.baslangic(), p.bitis())
                                + " aralığında oran zaten var (#" + p.id() + "); önce o kaydı bitirin.");
            }
        }
        KesintiParametresi yeni = new KesintiParametresi(kayitlar.yeniId(), tur, girdi.oran(),
                girdi.baslangic(), girdi.bitis());
        kayitlar.ekle(yeni);
        return yeni;
    }

    /**
     * Süresiz bir kayda bitiş tarihi verir (dahil). Kısaltmak çakışma yaratamaz.
     *
     * @throws IsKuraliIhlali kayıt yoksa, zaten bitişi varsa ya da bitiş başlangıçtan önceyse
     */
    public KesintiParametresi bitir(long id, LocalDate bitis) {
        Objects.requireNonNull(bitis, "bitis");
        return birim.tekIslemde(() -> bitirIslemde(id, bitis));
    }

    private KesintiParametresi bitirIslemde(long id, LocalDate bitis) {
        KesintiParametresi p = kayitlar.bul(id).orElseThrow(() -> new IsKuraliIhlali(
                IsKuraliKodu.KESINTI_PARAMETRESI_BULUNAMADI, "Kesinti parametresi #" + id + " yok."));
        if (p.bitis().isPresent()) {
            throw new IsKuraliIhlali(IsKuraliKodu.KESINTI_ZATEN_BITMIS,
                    "Kesinti parametresi #" + id + " zaten " + p.bitis().get() + " tarihinde bitiyor.");
        }
        tarihleriDenetle(p.baslangic(), Optional.of(bitis));
        KesintiParametresi bitmis = new KesintiParametresi(p.id(), p.tur(), p.oran(), p.baslangic(), Optional.of(bitis));
        kayitlar.guncelle(bitmis);
        return bitmis;
    }

    private static void tarihleriDenetle(LocalDate baslangic, Optional<LocalDate> bitis) {
        if (bitis.isPresent() && bitis.get().isBefore(baslangic)) {
            throw new IsKuraliIhlali(IsKuraliKodu.KESINTI_TARIHLERI_GECERSIZ,
                    "Bitiş (" + bitis.get() + ") başlangıçtan (" + baslangic + ") önce olamaz.");
        }
    }

    private static boolean ayniTur(String a, String b) {
        return a.strip().toLowerCase(TURKCE).equals(b.strip().toLowerCase(TURKCE));
    }

    /** İki kapalı aralık kesişiyor mu; boş bitiş = sonsuz. */
    static boolean cakisir(LocalDate b1, Optional<LocalDate> s1, LocalDate b2, Optional<LocalDate> s2) {
        LocalDate son1 = s1.orElse(LocalDate.MAX);
        LocalDate son2 = s2.orElse(LocalDate.MAX);
        return !b1.isAfter(son2) && !b2.isAfter(son1);
    }

    private static String aralik(LocalDate b, Optional<LocalDate> s) {
        return b + " – " + s.map(LocalDate::toString).orElse("süresiz");
    }
}
