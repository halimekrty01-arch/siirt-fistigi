package siirtfistik.api.ortak;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import siirtfistik.api.oturum.OturumHatasi;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

/**
 * Hataları HTTP yanıtına çevirir; tüm uç noktalar için tek yer (K29, K33).
 * <ul>
 *   <li>İş kuralı ihlali → 422 Unprocessable Content (istek okundu, veri kurala uymuyor)</li>
 *   <li>Okunamayan / eksik istek, eksik ya da biçimsiz sorgu/yol parametresi → 400 Bad Request</li>
 *   <li>Adresteki numarayla kayıt yok ({@link KayitBulunamadi}) → 404 Not Found</li>
 *   <li>Giriş/oturum/yetki ({@code OturumHatasi}) → 401 ya da 403 (K54)</li>
 *   <li>Beklenmeyen hata (yazılım hatası, veritabanı 5 sn içinde yanıt vermedi) → 500 (K50)</li>
 * </ul>
 * Hepsinin gövdesi aynı biçimdedir: {@code {kod, mesaj, alan}} (K33, K46).
 */
@RestControllerAdvice
class HataYakalayici {

    private static final Logger GUNLUK = LoggerFactory.getLogger(HataYakalayici.class);

    /**
     * Son güvenlik ağı (K50): yukarıdaki işleyicilerin hiçbirine uymayan hata.
     * Önceden Spring'in kendi gövdesi ({@code timestamp, status, error})
     * dönüyordu; sözleşme ise her hatada {@code {kod, mesaj, alan}} ister (K46).
     * Ayrıntı istemciye değil günlüğe yazılır. Spring'in kendi durumları
     * (olmayan adres 404, yanlış yöntem 405) {@code RuntimeException} değildir,
     * buraya düşmez; daha özel işleyiciler de her zaman önce seçilir.
     */
    @ExceptionHandler(RuntimeException.class)
    ResponseEntity<HataYaniti> beklenmeyen(RuntimeException hata) {
        GUNLUK.error("Beklenmeyen hata", hata);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new HataYaniti("BEKLENMEYEN_HATA",
                "Beklenmeyen bir hata oluştu; işlem tamamlanmadı. Tekrar deneyin, sürerse yöneticiye bildirin.", null));
    }

    @ExceptionHandler(IsKuraliIhlali.class)
    ResponseEntity<HataYaniti> isKurali(IsKuraliIhlali ihlal) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
                .body(new HataYaniti(ihlal.kod().name(), ihlal.getMessage(), alan(ihlal.kod())));
    }

    /** Giriş ve yetki: 401 {@code GIRIS_BASARISIZ} / {@code OTURUM_GEREKLI}, 403 {@code YETKI_YOK} (K54). */
    @ExceptionHandler(OturumHatasi.class)
    ResponseEntity<HataYaniti> oturum(OturumHatasi hata) {
        return ResponseEntity.status(hata.durum()).body(new HataYaniti(hata.kod(), hata.getMessage(), hata.alan()));
    }

    @ExceptionHandler(GecersizIstek.class)
    ResponseEntity<HataYaniti> gecersiz(GecersizIstek hata) {
        return ResponseEntity.badRequest().body(new HataYaniti("GECERSIZ_ISTEK", hata.getMessage(), hata.alan()));
    }

    @ExceptionHandler(KayitBulunamadi.class)
    ResponseEntity<HataYaniti> bulunamadi(KayitBulunamadi hata) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new HataYaniti(hata.kod().name(), hata.getMessage(), null));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    ResponseEntity<HataYaniti> parametreEksik(MissingServletRequestParameterException hata) {
        String ad = hata.getParameterName();
        return ResponseEntity.badRequest().body(new HataYaniti("GECERSIZ_ISTEK", "'" + ad + "' parametresi gerekli.", ad));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<HataYaniti> parametreBicimsiz(MethodArgumentTypeMismatchException hata) {
        String ad = hata.getName();
        return ResponseEntity.badRequest()
                .body(new HataYaniti("GECERSIZ_ISTEK", "'" + ad + "' bir sayı olmalıdır: " + hata.getValue(), ad));
    }

    /**
     * Veritabanı kısıtı (UNIQUE / FOREIGN KEY) ihlali. İş kuralları bunu önce
     * cekirdek'te yakalar; buraya düşmesi iki isteğin aynı anda aynı kaydı
     * yazması gibi beklenmedik bir durumdur (S32). Yine de gövde tek biçimde
     * döner ve hiçbir şey yazılmamıştır (işlem geri alınır, K43).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<HataYaniti> kisitIhlali(DataIntegrityViolationException hata) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new HataYaniti("KAYIT_CAKISMASI",
                "Kayıt veritabanındaki bir kısıta uymadı (aynı kayıt aynı anda iki kez yazılmak istenmiş olabilir); "
                        + "hiçbir şey kaydedilmedi. Sayfayı yenileyip tekrar deneyin.", null));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<HataYaniti> okunamadi(HttpMessageNotReadableException hata) {
        return ResponseEntity.badRequest().body(new HataYaniti("GECERSIZ_ISTEK", "İstek gövdesi okunamadı.", null));
    }

    /**
     * Kural kodunun hangi form alanına ait olduğu; arayüz mesajı o alanın altında
     * gösterir. Yeni bir kod eklenince buraya da eklenir (derleyici, eksik
     * dalı switch'in kapsamlılık denetimiyle yakalar).
     */
    static String alan(IsKuraliKodu kod) {
        return switch (kod) {
            case BRUT_SIFIR_VEYA_EKSI -> "brut";
            case DARA_EKSI, DARA_BRUTTEN_BUYUK_VEYA_ESIT -> "dara";
            case NET_AGIRLIK_SIFIR_VEYA_EKSI -> null;
            case AD_SOYAD_BOS -> "adSoyad";
            case KIMLIK_NO_GECERSIZ, TC_KIMLIK_NO_GECERSIZ, KIMLIK_NO_ZATEN_KAYITLI -> "kimlikNo";
            case IBAN_GECERSIZ -> "iban";
            case TELEFON_GECERSIZ -> "telefon";
            case URETICI_BULUNAMADI -> "ureticiId";
            case DURUM_GECISI_GECERSIZ -> null;
            case FIS_BULUNAMADI, FIS_KALITE_BEKLEMIYOR -> "fisId";
            case KALITE_SINIFI_BULUNAMADI -> "kaliteSinifiKodu";
            case FIYAT_ZATEN_GIRILMIS -> "tarih";
            case FIS_FIYAT_BEKLEMIYOR, FIYAT_BULUNAMADI -> "fisId";
            case KESINTI_TURU_BOS -> "tur";
            case KESINTI_TARIHLERI_GECERSIZ, KESINTI_ZATEN_BITMIS -> "bitis";
            case KESINTI_TARIH_CAKISMASI -> "baslangic";
            case KESINTI_PARAMETRESI_BULUNAMADI -> null;
            case KESINTI_TOPLAMI_BRUTU_ASIYOR -> "brut";
            case AVANS_TUTARI_GECERSIZ -> "tutar";
            case AVANS_TARIHI_GELECEKTE -> "verilisTarihi";
            case ODENECEK_FIS_YOK -> "ureticiId";
            case RAPOR_TARIHLERI_GECERSIZ -> "bitis";
            case KULLANICI_ADI_GECERSIZ, KULLANICI_ADI_ZATEN_KAYITLI -> "kullaniciAdi";
            case KULLANICI_BULUNAMADI, SON_YONETICI, YEDEK_BULUNAMADI -> null;
            case PAROLA_ZAYIF -> "parola";
            case PAROLA_YANLIS -> "eskiParola";
        };
    }
}
