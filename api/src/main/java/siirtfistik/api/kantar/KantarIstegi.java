package siirtfistik.api.kantar;

/**
 * POST /api/kantar-fisleri ve /onizleme gövdesi. Ağırlıklar metin olarak gelir
 * (KS-01); sayıya api çevirir, kuralları cekirdek denetler.
 * Önizlemede ureticiId boş olabilir.
 */
public record KantarIstegi(Long ureticiId, String brut, String dara, String plakaVeyaPartiNo) {
}
