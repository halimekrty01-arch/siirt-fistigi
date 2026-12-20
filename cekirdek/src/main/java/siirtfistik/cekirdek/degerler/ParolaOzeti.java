package siirtfistik.cekirdek.degerler;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Parolanın tuzlu özeti (PBKDF2-HMAC-SHA256). Parola hiçbir yerde düz metin
 * olarak saklanmaz; giriş sırasında verilen parola aynı tuzla özetlenip
 * karşılaştırılır. Karşılaştırma sabit sürelidir (zamanlama saldırısı).
 *
 * <p>Saklama biçimi tek metin: {@code pbkdf2$<tekrar>$<tuz base64>$<özet base64>}.
 * Tekrar sayısı metinde durduğu için ileride artırılabilir; eski özetler
 * yine doğrulanır.
 */
public final class ParolaOzeti {

    private static final String ALGORITMA = "PBKDF2WithHmacSHA256";
    private static final int TEKRAR = 120_000;
    private static final int TUZ_BAYT = 16;
    private static final int OZET_BIT = 256;

    private final int tekrar;
    private final byte[] tuz;
    private final byte[] ozet;

    private ParolaOzeti(int tekrar, byte[] tuz, byte[] ozet) {
        this.tekrar = tekrar;
        this.tuz = tuz;
        this.ozet = ozet;
    }

    /** Yeni parola için rastgele tuzla özet üretir. */
    public static ParolaOzeti olustur(String parola, SecureRandom rastgele) {
        Objects.requireNonNull(parola, "parola");
        byte[] tuz = new byte[TUZ_BAYT];
        rastgele.nextBytes(tuz);
        return new ParolaOzeti(TEKRAR, tuz, hesapla(parola, tuz, TEKRAR));
    }

    /** Saklanan metinden okur ({@link #metin()}'in tersi). */
    public static ParolaOzeti metindenOku(String metin) {
        String[] parca = Objects.requireNonNull(metin, "metin").split("\\$");
        if (parca.length != 4 || !parca[0].equals("pbkdf2")) {
            throw new IllegalArgumentException("Parola özeti biçimi tanınmadı.");
        }
        Base64.Decoder c = Base64.getDecoder();
        return new ParolaOzeti(Integer.parseInt(parca[1]), c.decode(parca[2]), c.decode(parca[3]));
    }

    /** Veritabanında saklanan biçim. */
    public String metin() {
        Base64.Encoder k = Base64.getEncoder();
        return "pbkdf2$" + tekrar + "$" + k.encodeToString(tuz) + "$" + k.encodeToString(ozet);
    }

    /** Verilen parola bu özetin parolası mı? */
    public boolean dogrula(String parola) {
        if (parola == null) {
            return false;
        }
        return MessageDigest.isEqual(ozet, hesapla(parola, tuz, tekrar));
    }

    private static byte[] hesapla(String parola, byte[] tuz, int tekrar) {
        PBEKeySpec anahtar = new PBEKeySpec(parola.toCharArray(), tuz, tekrar, OZET_BIT);
        try {
            return SecretKeyFactory.getInstance(ALGORITMA).generateSecret(anahtar).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 kullanılamıyor", e);
        } finally {
            anahtar.clearPassword();
        }
    }

    @Override
    public String toString() {
        return "ParolaOzeti[gizli]";
    }
}
