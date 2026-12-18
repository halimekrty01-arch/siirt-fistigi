package siirtfistik.api.fiyat;

/** "Fişi fiyatlandır" gövdesi: yalnızca fiş no; fiyat ve tutarı cekirdek bulur. */
public record FiyatlandirmaIstegi(Long fisId) {
}
