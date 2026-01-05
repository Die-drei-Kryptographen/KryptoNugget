package main.krypto;

import main.math.FastExponentiation;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class RSASignature {

    private RSASignature() {
        // Utility class
    }

    /**
     * Hashes message with SHA-256 and returns the positive BigInteger representation.
     */
    public static BigInteger sha256ToBigInteger(String message) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(message.getBytes(StandardCharsets.UTF_8));
            // BigInteger(1, ...) makes it positive
            return new BigInteger(1, hash);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed in standard Java runtimes; if missing, it's a fatal configuration issue.
            throw new IllegalStateException("SHA-256 not available in this Java runtime.", e);
        }
    }

    /**
     * Computes RSA signature: s = H(m)^d mod n
     *
     * Error handling for small modulus:
     * If H(m) >= n, RSA signing (without padding) is not defined in the intended way.
     * We throw an exception to force the caller/GUI to show a meaningful error.
     */
    public static BigInteger sign(String message, RSAPrivateKey privateKey) {
        if (message == null) throw new IllegalArgumentException("message must not be null");
        if (privateKey == null) throw new IllegalArgumentException("privateKey must not be null");

        BigInteger n = privateKey.getN();
        BigInteger d = privateKey.getD();

        if (n == null || d == null) throw new IllegalArgumentException("Private key contains null values");
        if (n.signum() <= 0) throw new IllegalArgumentException("Modulus n must be positive");
        if (d.signum() <= 0) throw new IllegalArgumentException("Exponent d must be positive");

        BigInteger h = sha256ToBigInteger(message);

        // Required by your assignment: "Fehlerhandling bei kleinen Modulgrößen"
        if (h.compareTo(n) >= 0) {
            throw new IllegalArgumentException(
                    "Modulus n is too small for SHA-256 hash. Need n > SHA-256(message). " +
                            "Generate larger RSA keys."
            );
        }

        // s = h^d mod n
        return FastExponentiation.squareAndMultiplyAndMod(h, d, n);
        // Alternative wäre: return h.modPow(d, n);
    }

    /**
     * Verifies RSA signature: compute v = s^e mod n and compare to H(m).
     */
    public static boolean verify(String message, BigInteger signature, RSAPublicKey publicKey) {
        if (message == null) throw new IllegalArgumentException("message must not be null");
        if (signature == null) throw new IllegalArgumentException("signature must not be null");
        if (publicKey == null) throw new IllegalArgumentException("publicKey must not be null");

        BigInteger n = publicKey.getN();
        BigInteger e = publicKey.getE();

        if (n == null || e == null) throw new IllegalArgumentException("Public key contains null values");
        if (n.signum() <= 0) throw new IllegalArgumentException("Modulus n must be positive");
        if (e.signum() <= 0) throw new IllegalArgumentException("Exponent e must be positive");

        // Signature should be in [0, n-1]
        if (signature.signum() < 0 || signature.compareTo(n) >= 0) return false;

        BigInteger h = sha256ToBigInteger(message);
        if (h.compareTo(n) >= 0) {
            // Same small-modulus issue: verification cannot succeed in the intended way.
            // Here we return false instead of throwing, depending on your preference.
            return false;
        }

        BigInteger v = FastExponentiation.squareAndMultiplyAndMod(signature, e, n);
        return v.equals(h);
    }
}
