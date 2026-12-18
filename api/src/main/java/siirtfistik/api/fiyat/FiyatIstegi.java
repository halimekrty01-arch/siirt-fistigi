package siirtfistik.api.fiyat;

/**
 * "Günlük fiyat gir" formunun gövdesi. Alanlar metin: okuma ve biçim hatası
 * 400 ile alanına döner (K33); iş kuralları cekirdek'te.
 *
 * @param tarih      "2026-12-18" (ISO; tarayıcının tarih alanı bu biçimi gönderir)
 * @param birimFiyat TL/kg, ör. "285,50"
 */
public record FiyatIstegi(String tarih, String kaliteSinifiKodu, String birimFiyat) {
}
