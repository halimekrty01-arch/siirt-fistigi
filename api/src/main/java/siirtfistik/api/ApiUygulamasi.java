package siirtfistik.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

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
        SpringApplication.run(ApiUygulamasi.class, args);
    }
}
