package siirtfistik.api.ortak;

import java.io.IOException;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

/**
 * Paketlenmiş uygulamada arayüzü de bu sunucu verir (K53): React arayüzünün
 * derlenmiş dosyaları jar'ın içinde {@code static/} klasöründedir
 * ({@code arayuz/dist}, api/pom.xml kopyalar). Böylece tarayıcı tek adresle
 * (ör. {@code http://localhost:8765}) hem sayfaları hem {@code /api}'yi görür.
 *
 * <p>Arayüz tek sayfalık bir uygulamadır: {@code /kantar} gibi adresler
 * tarayıcıda React Router ile çözülür, sunucuda öyle bir dosya yoktur. Bu
 * yüzden bulunamayan her sayfa adresine {@code index.html} verilir. Üç
 * istisna:
 * <ul>
 *   <li>{@code /api} ile başlayan adresler: yanlış bir API adresi sayfa değil,
 *       eskisi gibi gövdesiz 404 döner (API sözleşmesi §5).</li>
 *   <li>Uzantılı dosya adları ({@code assets/yok.js}): eksik dosya 404 olur,
 *       yanlışlıkla sayfa dönmez.</li>
 *   <li>Arayüz derlenmemişse ({@code index.html} yoksa) hiçbir şey
 *       değişmez; testler ve {@code npm run gelistir} bu durumdadır.</li>
 * </ul>
 * İş kuralı yok; yalnızca dosya sunma.
 */
@Configuration
class ArayuzSunucusu implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry kayit) {
        kayit.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new TekSayfaCozucu());
    }

    /** Dosya varsa onu, yoksa (API dışındaki adreslerde) index.html'i verir. */
    static final class TekSayfaCozucu extends PathResourceResolver {
        @Override
        protected Resource getResource(String yol, Resource konum) throws IOException {
            Resource dosya = konum.createRelative(yol);
            if (!yol.isEmpty() && dosya.exists() && dosya.isReadable()) {
                return dosya;
            }
            // API adresleri ve uzantılı dosya adları (eksik bir .js) sayfaya dönmez.
            if (yol.equals("api") || yol.startsWith("api/") || yol.substring(yol.lastIndexOf('/') + 1).contains(".")) {
                return null;
            }
            Resource giris = konum.createRelative("index.html");
            return giris.exists() && giris.isReadable() ? giris : null;
        }
    }
}
