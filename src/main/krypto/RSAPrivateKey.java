package main.krypto;

import java.math.BigInteger;

public class RSAPrivateKey {

    private final BigInteger n, d;

    public RSAPrivateKey(BigInteger n, BigInteger d) {
        this.n = n;
        this.d = d;
    }

    public BigInteger getN() {
        return n;
    }

    public BigInteger getD() {
        return d;
    }

    @Override
    public String toString() {
        return "RSAPrivateKey [n=" + n + ", d=" + d + "]";
    }
}
