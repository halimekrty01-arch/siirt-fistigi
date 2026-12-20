package siirtfistik.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.web.server.context.WebServerInitializedEvent;
import org.springframework.context.annotation.Import;
import org.springframework.context.event.EventListener;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import siirtfistik.cekirdek.kayitlar.IUreticiKayitlari;

/**
 * Eşzamanlılık (K50, DURUM_VE_SOZLESMELER §9, S32): gerçek web sunucusu ve
 * gerçek dosya veritabanıyla, aynı anda gelen istekler.
 *
 * <p>Bu sınıfın sınadığı iki hatayı doğrulama paketi (dogrulama/) canlı
 * sunucuda buldu: açılışta örnek veri yazılırken gelen istek uygulamayı
 * düşürüyordu; aynı anda iki yazma işleminden biri SQLITE_BUSY alıyordu.
 * MockMvc ve bellek içi veritabanıyla çalışan diğer API testleri ikisini de
 * göremez (tek bağlantı, tek iş parçacığı).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(EszamanliIstekTest.AcilisGozlemcisi.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class EszamanliIstekTest {

    private static final AtomicInteger SAYAC = new AtomicInteger();

    @LocalServerPort
    private int port;

    @Autowired
    private AcilisGozlemcisi gozlemci;

    private final HttpClient istemci = HttpClient.newHttpClient();

    /** Her bağlam kendi boş dosyasıyla açılır: TASLAK VERİ her seferinde yüklenir. */
    @DynamicPropertySource
    static void veritabani(DynamicPropertyRegistry ayar) {
        ayar.add("siirtfistik.veritabani", () -> {
            try {
                Path klasor = Files.createTempDirectory("siirtfistik-eszamanli");
                klasor.toFile().deleteOnExit();
                return klasor.resolve("db" + SAYAC.incrementAndGet() + ".db").toString();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    /** Web sunucusu istek almaya başladığı an veritabanında kaç üretici olduğunu kaydeder. */
    @TestConfiguration
    static class AcilisGozlemcisi {
        private final IUreticiKayitlari ureticiler;
        volatile int acilistakiUreticiSayisi = -1;

        AcilisGozlemcisi(IUreticiKayitlari ureticiler) {
            this.ureticiler = ureticiler;
        }

        @EventListener(WebServerInitializedEvent.class)
        void sunucuAcildi() {
            acilistakiUreticiSayisi = ureticiler.hepsi().size();
        }
    }

    private HttpResponse<String> gonder(String yol, String govde) throws IOException, InterruptedException {
        HttpRequest istek = HttpRequest.newBuilder(URI.create("http://localhost:" + port + yol))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(govde)).build();
        return istemci.send(istek, HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> getir(String yol) throws IOException, InterruptedException {
        return istemci.send(HttpRequest.newBuilder(URI.create("http://localhost:" + port + yol)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    /** n isteği aynı anda başlatır; durum kodlarını sayar (ör. {201=1, 422=5}). */
    private Map<Integer, Integer> ayniAnda(int n, Callable<HttpResponse<String>> is) throws Exception {
        CountDownLatch basla = new CountDownLatch(1);
        ExecutorService havuz = Executors.newFixedThreadPool(n);
        try {
            List<Future<HttpResponse<String>>> sonuclar = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                sonuclar.add(havuz.submit(() -> {
                    basla.await();
                    return is.call();
                }));
            }
            basla.countDown();
            Map<Integer, Integer> sayim = new TreeMap<>();
            for (Future<HttpResponse<String>> s : sonuclar) {
                HttpResponse<String> y = s.get();
                sayim.merge(y.statusCode(), 1, Integer::sum);
                assertTrue(y.statusCode() < 500, "sunucu hatası: " + y.body());
            }
            return sayim;
        } finally {
            havuz.shutdownNow();
        }
    }

    @Test
    void webSunucusuAcildigindaTaslakVeriHazir() {
        // Önceden TASLAK VERİ web sunucusu açıldıktan SONRA yükleniyordu (0 üretici).
        assertEquals(5, gozlemci.acilistakiUreticiSayisi);
    }

    @Test
    void ayniUreticiyeAyniAndaAltiOdeme_yalnizcaBiriKaydedilir() throws Exception {
        // TASLAK üretici 2'nin "Fiyatlandı" durumunda bir fişi var.
        Map<Integer, Integer> sayim = ayniAnda(6, () -> gonder("/api/odemeler", "{\"ureticiId\":2}"));

        assertEquals(Map.of(201, 1, 422, 5), sayim, "tam bir ödeme; diğerleri ODENECEK_FIS_YOK");
        String odemeler = getir("/api/odemeler?ureticiId=2").body();
        assertEquals(1, odemeler.split("\"odemeTarihi\"").length - 1, odemeler);
    }

    @Test
    void ayniAndaYirmiTartim_hepsiKaydedilir_numaralarFarkli() throws Exception {
        int once = getir("/api/kantar-fisleri").body().split("\"tartimZamani\"").length - 1;

        Map<Integer, Integer> sayim = ayniAnda(20,
                () -> gonder("/api/kantar-fisleri", "{\"ureticiId\":1,\"brut\":\"100\",\"dara\":\"1\"}"));

        assertEquals(Map.of(201, 20), sayim);
        assertEquals(once + 20, getir("/api/kantar-fisleri").body().split("\"tartimZamani\"").length - 1);
    }
}
