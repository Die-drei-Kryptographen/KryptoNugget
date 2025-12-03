package main.krypto;

import javafx.util.Pair;

import java.math.BigInteger;

public class RSAKeySet {

    private final RSAPublicKey publicKey;
    private final RSAPrivateKey privateKey;

    /**
     * Creates a RSAKeySet with (n, e) as the publicKey and (n, d) as the privateKey
     * @param n n
     * @param e e
     * @param d d
     */
    public RSAKeySet(BigInteger n, BigInteger e, BigInteger d) {
        publicKey = new RSAPublicKey(n, e);
        privateKey = new RSAPrivateKey(n, d);
    }

    /**
     * When n = 0, the key generation failed
     */
    public boolean isEmpty() {
        return publicKey.getN().compareTo(BigInteger.ZERO) == 0;
    }

    /**
     * @return the publicKey (n, e)
     */
    public RSAPublicKey getPublicKey() {
        return publicKey;
    }

    /**
     * @return the privateKey (n, d)
     */
    public RSAPrivateKey getPrivateKey() {
        return privateKey;
    }

    @Override
    public String toString() {
        return "RSAKeySet [publicKey=(" + publicKey.getN() + "," + publicKey.getE()
                + "), privateKey=(" + privateKey.getN() + "," + privateKey.getD() + ")]";
    }
}
