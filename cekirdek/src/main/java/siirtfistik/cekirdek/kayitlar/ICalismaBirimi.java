package siirtfistik.cekirdek.kayitlar;

import java.util.function.Supplier;

/**
 * Çalışma birimi (sözlük; K43): bir iş akışının birden çok kayda yaptığı
 * yazmaları tek işlemde toplar — ya hepsi kaydedilir ya hiçbiri. Örnek: ödeme
 * kaydı ödemeyi yazar VE fişleri "Ödemeye Hazır"a geçirir; arada hata olursa
 * yarım ödeme kalmamalı.
 *
 * <p>cekirdek hangi veritabanının kullanıldığını bilmez; uygulaması veri
 * modülündedir. İç içe çağrı dıştaki işleme katılır.
 */
public interface ICalismaBirimi {

    /**
     * {@code is}'i tek işlemde çalıştırır. {@code is} bir istisna fırlatırsa
     * içindeki bütün yazmalar geri alınır ve istisna aynen yeniden fırlatılır.
     */
    <T> T tekIslemde(Supplier<T> is);

    /**
     * İşlemsiz, doğrudan çalıştırır: geri alma YOK. Yalnızca tek yazma yapan
     * ya da veritabanı olmayan durumlar (cekirdek testleri) için.
     */
    static ICalismaBirimi dogrudan() {
        return new ICalismaBirimi() {
            @Override
            public <T> T tekIslemde(Supplier<T> is) {
                return is.get();
            }
        };
    }
}
