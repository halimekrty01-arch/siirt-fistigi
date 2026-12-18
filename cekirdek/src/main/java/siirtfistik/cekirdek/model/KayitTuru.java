package siirtfistik.cekirdek.model;

/**
 * Sistemde kayıtlı kişinin türü. VARSAYIM (DOĞRULANMALI) — S3: kullanıcı isteğindeki
 * örneklerden alındı; türlerin hesaba etkisi (ör. tüccardan stopaj kesilir mi, S8)
 * henüz yok — şimdilik yalnızca etikettir.
 */
public enum KayitTuru {
    /** Kendi bahçesinin fıstığını getiren çiftçi. */
    URETICI,
    /** Başkasından alıp getiren aracı. */
    TUCCAR,
    /** Ortak bahçe; ödemenin nasıl bölüneceği AÇIK (S3). */
    ORTAK,
}
