package siirtfistik.api.ortak;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

/**
 * Veritabanı kısıt ihlali de tek hata biçiminde döner (K46, S32). Bu durum
 * iş akışları önce denetlediği için HTTP'den tetiklenemez; işleyici doğrudan
 * çağrılarak sınanır.
 */
class HataYakalayiciTest {

    @Test
    void kisitIhlali409VeTekBicim() {
        ResponseEntity<HataYaniti> yanit = new HataYakalayici()
                .kisitIhlali(new DataIntegrityViolationException("UNIQUE constraint failed: fis_fiyati.fis_id"));

        assertEquals(HttpStatus.CONFLICT, yanit.getStatusCode());
        HataYaniti govde = yanit.getBody();
        assertEquals("KAYIT_CAKISMASI", govde == null ? null : govde.kod());
        assertNull(govde == null ? "x" : govde.alan());
    }

    /** K50: beklenmeyen hata da tek biçimde; iç ayrıntı (SQL, sınıf adı) istemciye sızmaz. */
    @Test
    void beklenmeyenHata500VeTekBicim_ayrintiSizmaz() {
        ResponseEntity<HataYaniti> yanit = new HataYakalayici()
                .beklenmeyen(new IllegalStateException("SQLITE_BUSY: database is locked"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, yanit.getStatusCode());
        HataYaniti govde = yanit.getBody();
        assertEquals("BEKLENMEYEN_HATA", govde == null ? null : govde.kod());
        assertNull(govde == null ? "x" : govde.alan());
        assertEquals(false, govde == null || govde.mesaj().contains("SQLITE"));
    }
}
