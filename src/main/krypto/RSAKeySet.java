package main.krypto;

import javafx.util.Pair;

import java.math.BigInteger;

public class RSAKeySet {

    private Pair<BigInteger, BigInteger> publicKey;
    private Pair<BigInteger, BigInteger> privateKey;

    public RSAKeySet(BigInteger n, BigInteger e, BigInteger d) {
        publicKey = new Pair<>(n, e);
        privateKey = new Pair<>(n, d);
    }

    public Pair<BigInteger, BigInteger> getPublicKey() {
        return publicKey;
    }

    public Pair<BigInteger, BigInteger> getPrivateKey() {
        return privateKey;
    }
}
