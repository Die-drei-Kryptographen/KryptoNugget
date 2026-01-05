package main.krypto;

import main.math.BigDecimalMatrix;

import java.math.BigInteger;

public class GGHKeyGenerator {

    /**
     * Generates a GGHKeySet
     * @param n the dimensions of the matrices
     * @param b the value on the diagonal of the good base
     * @param t the number of unimodular matrices that should be multiplied
     * @param x the number of rounds for the unimodular matrices
     * @param k the int[] containing all wanted factors for the unimodular matrices
     * @return a {@code GGHKeySet}
     */
    public static GGHKeySet generate(int n, BigInteger b, int t, int x, int[] k) {
        BigDecimalMatrix goodBase = BigDecimalMatrix.getUnitMatrix(n).scale(b);
        BigDecimalMatrix uniMod = BigDecimalMatrix.getUnimodularMatrix(n, x, k);
        for(int i = 1; i < t; i++) {
            uniMod.multiply(BigDecimalMatrix.getUnimodularMatrix(n, x, k));
        }
        return new GGHKeySet(goodBase, uniMod, uniMod.multiply(goodBase));
    }

    /**
     * Generates a GGHKeySet
     * @param n the dimensions of the matrices
     * @param b the value on the diagonal of the good base
     * @param t the number of unimodular matrices that should be multiplied
     * @param x the number of rounds for the unimodular matrices
     * @param maxK the max value for k[] = [-k,..,0,..,k] containing all wanted factors for the unimodular matrices
     * @return a {@code GGHKeySet}
     */ // TODO: testen
    public static GGHKeySet generate(int n, BigInteger b, int t, int x, int maxK) {
        int[] k = new int[2 * maxK];
        for(int j = maxK - 1; j >= 0; j--) {
            k[maxK + maxK - j - 1] = maxK - j;
            k[j] = -(maxK - j);
        }
        BigDecimalMatrix goodBase = BigDecimalMatrix.getUnitMatrix(n).scale(b);
        BigDecimalMatrix uniMod = BigDecimalMatrix.getUnimodularMatrix(n, x, k);
        for(int i = 1; i < t; i++) {
            uniMod.multiply(BigDecimalMatrix.getUnimodularMatrix(n, x, k));
        }
        return new GGHKeySet(goodBase, uniMod, uniMod.multiply(goodBase));
    }
}
