package main.krypto;

import javafx.util.Pair;
import main.math.BigDecimalMatrix;

public class GGHKeySet {

    private final BigDecimalMatrix publicKey;
    private final Pair<BigDecimalMatrix, BigDecimalMatrix> privateKey;

    /**
     * Creates a GGHKeySet with the bad base as the publicKey and (good base, product of unimodular matrices) as the privateKey
     * @param goodBase the good base which is a diagonal matrix with b as entries on the diagonal
     * @param uniMat the product of unimodular matrices
     * @param badBase the bad base = goodBase * uniMat
     */
    public GGHKeySet(BigDecimalMatrix goodBase, BigDecimalMatrix uniMat, BigDecimalMatrix badBase) {
        publicKey =  badBase;
        privateKey = new Pair<>(goodBase, uniMat);
    }

    /**
     * @return the publicKey which is a BigDecimalMatrix containing the bad base
     */
    public BigDecimalMatrix getPublicKey() {
        return publicKey;
    }

    /**
     * @return the privateKey (goodBase, uniMat)
     */
    public Pair<BigDecimalMatrix, BigDecimalMatrix> getPrivateKey() {
        return privateKey;
    }

    @Override
    public String toString() {
        return "GGHKeySet [\npublicKey=(\n" + publicKey + "),\nprivateKey=(\n" + privateKey.getKey() + ",\n" + privateKey.getValue() + ")]";
    }
}