package test.krypto;

import main.krypto.RSAKeySet;
import main.krypto.RSAPrivateKey;
import main.krypto.RSAPublicKey;
import main.krypto.RSASignature;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;

import static org.junit.jupiter.api.Assertions.*;

class RSASignatureTest {

    /**
     * Generates an RSAKeySet with sufficiently large modulus n (2048 bit),
     * so that SHA-256(message) < n holds in practice.
     */
    private static RSAKeySet generateLargeKeySet() throws Exception {
        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048);
        KeyPair kp = kpg.generateKeyPair();

        java.security.interfaces.RSAPublicKey pub = (java.security.interfaces.RSAPublicKey) kp.getPublic();
        java.security.interfaces.RSAPrivateKey priv = (java.security.interfaces.RSAPrivateKey) kp.getPrivate();

        return new RSAKeySet(pub.getModulus(), pub.getPublicExponent(), priv.getPrivateExponent());
    }

    @Test
    void sha256ToBigInteger_nullMessage_throws() {
        assertThrows(NullPointerException.class, () -> RSASignature.sha256ToBigInteger(null));
        // message.getBytes(...) will throw NPE; RSASignature does not guard this method.
    }

    @Test
    void sign_nullMessage_throws() {
        RSAPrivateKey pk = new RSAPrivateKey(BigInteger.valueOf(97), BigInteger.ONE);
        assertThrows(IllegalArgumentException.class, () -> RSASignature.sign(null, pk));
    }

    @Test
    void sign_nullPrivateKey_throws() {
        assertThrows(IllegalArgumentException.class, () -> RSASignature.sign("x", (RSAPrivateKey) null));
    }

    @Test
    void sign_invalidN_throws() {
        RSAPrivateKey pk = new RSAPrivateKey(BigInteger.ZERO, BigInteger.ONE);
        assertThrows(IllegalArgumentException.class, () -> RSASignature.sign("x", pk));
    }

    @Test
    void sign_invalidD_throws() {
        RSAPrivateKey pk = new RSAPrivateKey(BigInteger.valueOf(97), BigInteger.ZERO);
        assertThrows(IllegalArgumentException.class, () -> RSASignature.sign("x", pk));
    }

    @Test
    void sign_smallModulus_hashTooLarge_throws() {
        // Small textbook RSA modulus => SHA-256 hash will be >= n for any normal message.
        BigInteger n = BigInteger.valueOf(3233);
        RSAPrivateKey pk = new RSAPrivateKey(n, BigInteger.valueOf(2753));

        assertThrows(IllegalArgumentException.class, () -> RSASignature.sign("any", pk));
    }

    @Test
    void verify_nullMessage_throws() throws Exception {
        RSAKeySet ks = generateLargeKeySet();
        assertThrows(IllegalArgumentException.class, () -> RSASignature.verify(null, BigInteger.ONE, ks.getPublicKey()));
    }

    @Test
    void verify_nullSignature_throws() throws Exception {
        RSAKeySet ks = generateLargeKeySet();
        assertThrows(IllegalArgumentException.class, () -> RSASignature.verify("x", null, ks.getPublicKey()));
    }

    @Test
    void verify_nullPublicKey_throws() {
        assertThrows(IllegalArgumentException.class, () -> RSASignature.verify("x", BigInteger.ONE, (RSAPublicKey) null));
    }

    @Test
    void verify_invalidN_throws() {
        RSAPublicKey pub = new RSAPublicKey(BigInteger.ZERO, BigInteger.ONE);
        assertThrows(IllegalArgumentException.class, () -> RSASignature.verify("x", BigInteger.ONE, pub));
    }

    @Test
    void verify_invalidE_throws() {
        RSAPublicKey pub = new RSAPublicKey(BigInteger.valueOf(97), BigInteger.ZERO);
        assertThrows(IllegalArgumentException.class, () -> RSASignature.verify("x", BigInteger.ONE, pub));
    }

    @Test
    void verify_signatureNegative_returnsFalse() throws Exception {
        RSAKeySet ks = generateLargeKeySet();
        assertFalse(RSASignature.verify("x", BigInteger.valueOf(-1), ks.getPublicKey()));
    }

    @Test
    void verify_signatureGeN_returnsFalse() throws Exception {
        RSAKeySet ks = generateLargeKeySet();
        BigInteger n = ks.getPublicKey().getN();
        assertFalse(RSASignature.verify("x", n, ks.getPublicKey()));
    }

    @Test
    void verify_smallModulus_hashTooLarge_returnsFalse() {
        BigInteger n = BigInteger.valueOf(3233);
        BigInteger e = BigInteger.valueOf(17);
        RSAPublicKey pub = new RSAPublicKey(n, e);

        assertFalse(RSASignature.verify("any", BigInteger.ONE, pub));
    }

    @Test
    void signAndVerify_validSignature_returnsTrue() throws Exception {
        RSAKeySet ks = generateLargeKeySet();
        String msg = "hello signature";

        BigInteger sig = RSASignature.sign(msg, ks.getPrivateKey());
        assertTrue(RSASignature.verify(msg, sig, ks.getPublicKey()));
    }

    @Test
    void verify_modifiedSignature_returnsFalse() throws Exception {
        RSAKeySet ks = generateLargeKeySet();
        String msg = "hello signature";

        BigInteger sig = RSASignature.sign(msg, ks.getPrivateKey());

        // Manipulate signature but keep it within [0, n-1]
        BigInteger n = ks.getPublicKey().getN();
        BigInteger modified = sig.add(BigInteger.ONE).mod(n);

        assertFalse(RSASignature.verify(msg, modified, ks.getPublicKey()));
    }

    @Test
    void verify_wrongMessage_returnsFalse() throws Exception {
        RSAKeySet ks = generateLargeKeySet();

        BigInteger sig = RSASignature.sign("message A", ks.getPrivateKey());
        assertFalse(RSASignature.verify("message B", sig, ks.getPublicKey()));
    }

    @Test
    void verify_wrongPublicKey_returnsFalse() throws Exception {
        RSAKeySet ks1 = generateLargeKeySet();
        RSAKeySet ks2 = generateLargeKeySet();

        String msg = "same message";
        BigInteger sig = RSASignature.sign(msg, ks1.getPrivateKey());

        assertFalse(RSASignature.verify(msg, sig, ks2.getPublicKey()));
    }

    @Test
    void signAndVerify_emptyMessage_ok() throws Exception {
        RSAKeySet ks = generateLargeKeySet();

        BigInteger sig = RSASignature.sign("", ks.getPrivateKey());
        assertTrue(RSASignature.verify("", sig, ks.getPublicKey()));
    }

    @Test
    void signAndVerify_unicodeMessage_ok() throws Exception {
        RSAKeySet ks = generateLargeKeySet();
        String msg = "Hällo Σ 😊";

        BigInteger sig = RSASignature.sign(msg, ks.getPrivateKey());
        assertTrue(RSASignature.verify(msg, sig, ks.getPublicKey()));
    }

    @Test
    void exponentOneBranches_areExecuted_viaCustomKeys() throws Exception {
        // We want to execute FastExponentiation.squareAndMultiplyAndMod exponent==1 early-return.
        // Use a large modulus n so hash < n, then choose d=1 and e=1.
        RSAKeySet large = generateLargeKeySet();
        BigInteger n = large.getPublicKey().getN();

        RSAPrivateKey privD1 = new RSAPrivateKey(n, BigInteger.ONE);
        RSAPublicKey pubE1 = new RSAPublicKey(n, BigInteger.ONE);

        String msg = "branch coverage";

        // With d=1: signature = h^1 mod n = h
        BigInteger sig = RSASignature.sign(msg, privD1);

        // With e=1: v = sig^1 mod n = sig = h => should verify true
        assertTrue(RSASignature.verify(msg, sig, pubE1));
    }

    @Test
    public void ensureSignThrowsExceptionIfPrivateKeyContainsNull() {
        RSAKeySet k0 = new RSAKeySet(null, BigInteger.ZERO, BigInteger.ZERO);
        RSAKeySet k1 = new RSAKeySet(BigInteger.ZERO, BigInteger.ZERO, null);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RSASignature.sign("hello", k0.getPrivateKey());
        });
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RSASignature.sign("hello", k1.getPrivateKey());
        });
    }

    @Test
    public void ensureVerifyThrowsExceptionIfPublicKeyContainsNull() {
        RSAKeySet k0 = new RSAKeySet(null, BigInteger.ZERO, BigInteger.ZERO);
        RSAKeySet k1 = new RSAKeySet(BigInteger.ZERO, null, BigInteger.ZERO);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RSASignature.verify("hello", BigInteger.ZERO, k0.getPublicKey());
        });
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            RSASignature.verify("hello", BigInteger.ZERO, k1.getPublicKey());
        });
    }
}
