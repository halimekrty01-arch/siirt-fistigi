package siirtfistik.cekirdek.isakislari;

import java.util.function.Supplier;
import siirtfistik.cekirdek.kayitlar.ICalismaBirimi;

/**
 * Testler için çalışma birimi: işi doğrudan çalıştırır, kaç kez tek işlem
 * istendiğini sayar. Geri almanın kendisi veri modülünde (SQLite) test edilir;
 * burada iş akışının yazmalarını tek işleme verdiği denetlenir.
 */
final class IslemSayaci implements ICalismaBirimi {

    private int sayi;

    @Override
    public <T> T tekIslemde(Supplier<T> is) {
        sayi++;
        return is.get();
    }

    int sayi() {
        return sayi;
    }
}
