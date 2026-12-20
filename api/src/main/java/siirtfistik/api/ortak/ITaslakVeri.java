package siirtfistik.api.ortak;

/**
 * Bir modülün TASLAK VERİ yükleyicisi (K24, K43). Sıra sınıfın
 * {@code @Order} değeriyle verilir (üreticiler 1, fişler 2, kalite 3, fiyat 4,
 * avans ve kesinti 5); her biri öncekilerin kayıtlarına bağlanır.
 * {@link TaslakVeriYukleyici} hepsini web sunucusu açılmadan önce çağırır.
 */
public interface ITaslakVeri {

    /** Örnekleri yazar; {@link TaslakVeriKarari} "yükleme" diyorsa hiçbir şey yapmaz. */
    void yukle();
}
