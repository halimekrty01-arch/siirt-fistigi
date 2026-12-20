package siirtfistik.api.ortak;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;

/**
 * K53: paketlenmiş uygulamada sayfa adresleri index.html'e düşer; API
 * adresleri ve eksik dosyalar düşmez (yanlış API adresi sayfa döndürmesin).
 */
class ArayuzSunucusuTest {

    @TempDir
    Path klasor;

    private Resource coz(String yol) throws IOException {
        return new ArayuzSunucusu.TekSayfaCozucu().getResource(yol, new FileSystemResource(klasor.toString() + "/"));
    }

    private void arayuzDerlenmis() throws IOException {
        Files.writeString(klasor.resolve("index.html"), "<!doctype html>");
        Files.createDirectories(klasor.resolve("assets"));
        Files.writeString(klasor.resolve("assets/uygulama.js"), "//");
    }

    @Test
    void sayfaAdresleri_indexHtml() throws IOException {
        arayuzDerlenmis();
        for (String yol : new String[] {"", "kantar", "kayit", "uretici/12"}) {
            assertEquals("index.html", coz(yol).getFilename(), yol);
        }
    }

    @Test
    void varOlanDosya_kendisi() throws IOException {
        arayuzDerlenmis();
        assertEquals("uygulama.js", coz("assets/uygulama.js").getFilename());
    }

    @Test
    void apiAdresleriVeEksikDosyalar_sayfayaDusmez() throws IOException {
        arayuzDerlenmis();
        assertNull(coz("api"));
        assertNull(coz("api/yok"));
        assertNull(coz("api/ureticiler/99"));
        assertNull(coz("assets/yok.js"));
    }

    @Test
    void arayuzDerlenmemisse_hicbirSeyDonmez() throws IOException {
        assertNull(coz("kantar"));
        assertNull(coz(""));
    }
}
