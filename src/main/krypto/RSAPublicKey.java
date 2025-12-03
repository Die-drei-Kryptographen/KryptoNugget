package main.krypto;

import javafx.util.Pair;

import java.math.BigInteger;

public class RSAPublicKey {

    private final BigInteger n, e;

    public RSAPublicKey(BigInteger n, BigInteger e) {
        this.n = n;
        this.e = e;
    }

    public BigInteger getN() {
        return n;
    }

    public BigInteger getE() {
        return e;
    }

    @Override
    public String toString() {
        return "RSAPublicKey [n=" + n + ", e=" + e + "]";
    }
}
