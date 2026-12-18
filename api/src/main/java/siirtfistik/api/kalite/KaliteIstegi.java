package siirtfistik.api.kalite;

/** POST /api/kalite-analizleri ve /onizleme gövdesi; oranlar metin (KS-01). */
public record KaliteIstegi(Long fisId, String kaliteSinifiKodu, String nemOrani, String yabanciMaddeOrani) {
}
