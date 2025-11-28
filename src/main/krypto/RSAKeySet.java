package main.krypto;

import javafx.util.Pair;

import java.math.BigInteger;

public class RSAKeySet {

    private final Pair<BigInteger, BigInteger> publicKey;
    private final Pair<BigInteger, BigInteger> privateKey;

    /**
     * Creates a RSAKeySet with (n, e) as the publicKey and (n, d) as the privateKey
     * @param n n
     * @param e e
     * @param d d
     */
    public RSAKeySet(BigInteger n, BigInteger e, BigInteger d) {
        publicKey = new Pair<>(n, e);
        privateKey = new Pair<>(n, d);
    }

    /**
     * When n = 0, the key generation failed
     */
    public boolean isEmpty() {
        return publicKey.getKey().compareTo(BigInteger.ZERO) == 0;
    }

    /**
     * @return the publicKey (n, e)
     */
    public Pair<BigInteger, BigInteger> getPublicKey() {
        return publicKey;
    }

    /**
     * @return the privateKey (n, d)
     */
    public Pair<BigInteger, BigInteger> getPrivateKey() {
        return privateKey;
    }

    @Override
    public String toString() {
        return "RSAKeySet [publicKey=(" + publicKey.getKey() + "," + publicKey.getValue()
                + "), privateKey=(" + privateKey.getKey() + "," + privateKey.getValue() + ")]";
    }
}
