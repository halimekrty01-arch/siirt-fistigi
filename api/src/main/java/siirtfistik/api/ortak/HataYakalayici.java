package siirtfistik.api.ortak;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

/**
 * Hataları HTTP yanıtına çevirir; tüm uç noktalar için tek yer (K29, K33).
 * <ul>
 *   <li>İş kuralı ihlali → 422 Unprocessable Content (istek okundu, veri kurala uymuyor)</li>
 *   <li>Okunamayan / eksik istek → 400 Bad Request</li>
 * </ul>
 */
@RestControllerAdvice
class HataYakalayici {

    @ExceptionHandler(IsKuraliIhlali.class)
    ResponseEntity<HataYaniti> isKurali(IsKuraliIhlali ihlal) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
                .body(new HataYaniti(ihlal.kod().name(), ihlal.getMessage(), alan(ihlal.kod())));
    }

    @ExceptionHandler(GecersizIstek.class)
    ResponseEntity<HataYaniti> gecersiz(GecersizIstek hata) {
        return ResponseEntity.badRequest().body(new HataYaniti("GECERSIZ_ISTEK", hata.getMessage(), hata.alan()));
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
        };
    }
}
