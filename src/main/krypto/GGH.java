package main.krypto;

import main.math.BigDecimalMatrix;
import main.math.BigDecimalVector;
import main.math.BigIntegerVector;

import java.math.BigInteger;

public class GGH {

    /**
     * Encrypts a given message using the GGH encryption
     * @param vector the vector to be encrypted
     * @param keySet a GGHKeySet
     * @param n the number of dimensions
     * @param b the value used in the good base
     * @return a BigIntegerVector representing the encrypted message
     */
    public static BigIntegerVector encrypt(BigIntegerVector vector, GGHKeySet keySet, int n, BigInteger b) {
        BigIntegerVector errorVector = BigDecimalVector.createRandom(n, BigInteger.ZERO, b.divide(BigInteger.TWO)).toBigIntegerVector();
        BigIntegerVector mB = BigDecimalMatrix.fromRowVectors(vector.toBigDecimalVector()).multiply(keySet.getPublicKey()).getRowVector(0).toBigIntegerVector();
        return mB.add(errorVector);
    }

    /**
     * Decrypts a given message using the GGH decryption
     * @param vector
     * @param keySet
     * @return
     */
    public static BigIntegerVector decrypt(BigIntegerVector vector, GGHKeySet keySet) {
        BigDecimalMatrix bInv = keySet.getPrivateKey().getKey().getInverse();
        BigDecimalVector cerr = BigDecimalMatrix.fromRowVectors(vector.toBigDecimalVector()).multiply(bInv).getRowVector(0);
        cerr.roundToIntegers();
        BigDecimalMatrix cUt = BigDecimalMatrix.fromRowVectors(cerr);
        return cUt.multiply(keySet.getPrivateKey().getValue().getInverse()).getRowVector(0).roundToIntegers().toBigIntegerVector();
    }
}
