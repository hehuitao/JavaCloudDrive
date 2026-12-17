import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Passwords {
    private static final int ROUNDS = 600000;
    private static byte[] derive(String password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(),salt,ROUNDS,256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
    static String hash(String password) throws GeneralSecurityException {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        var encoder = Base64.getEncoder();
        return "pbkdf2-sha256:"+ROUNDS+":"+encoder.encodeToString(salt)+":"+encoder.encodeToString(derive(password,salt));
    }
    static boolean matches(String password, String hash) throws GeneralSecurityException {
        String[] parts = hash.split(":");
        if (parts.length != 4 || !"pbkdf2-sha256".equals(parts[0]) || !Integer.toString(ROUNDS).equals(parts[1])) return false;
        var decoder = Base64.getDecoder();
        return MessageDigest.isEqual(decoder.decode(parts[3]),derive(password,decoder.decode(parts[2])));
    }
}
