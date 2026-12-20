package siirtfistik.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import siirtfistik.api.ortak.TarayiciAcici;

/**
 * API'nin giriş noktası. K9 gereği burada hesap veya iş kararı bulunmaz:
 * yalnızca uygulamayı başlatır. Uç noktalar ayrı, ince controller
 * sınıflarında duracak (K29).
 *
 * <p>Not: Spring Boot, ASP.NET şablonundaki gibi HTTP→HTTPS yönlendirmesi
 * yapmaz; API düz HTTP ile çağrılabilir (VARSAYIM (DOĞRULANMALI) — S2).
 */
@SpringBootApplication
public class ApiUygulamasi {

    public static void main(String[] args) {
        // Paketlenmiş uygulama (K53): ikinci çift tıklama açık olanı gösterir;
        // açılmazsa pencere hata mesajı okunabilsin diye bekler.
        boolean paket = TarayiciAcici.paketKipi(args);
        if (paket && TarayiciAcici.zatenAciksaGoster(args)) {
            return;
        }
        try {
            SpringApplication.run(ApiUygulamasi.class, args);
        } catch (RuntimeException hata) {
            if (paket) {
                TarayiciAcici.hatayiGosterVeBekle(hata);
            }
            throw hata;
        }
    }
}
