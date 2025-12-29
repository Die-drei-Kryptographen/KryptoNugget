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
     * @return a BigIntegerVector representing the encrypted message
     * @throws ArithmeticException if the dimensions of the vector and the matrices do not match
     */
    public static BigIntegerVector encrypt(BigIntegerVector vector, GGHKeySet keySet) {
        int dimensions = keySet.getPublicKey().rows();
        if(vector.size() != dimensions) {
            throw new ArithmeticException("Dimension mismatch: expected " + dimensions + " but got vector with " + vector.size());
        }
        BigInteger b = keySet.getPrivateKey().getKey().get(0, 0).toBigInteger();
        BigIntegerVector errorVector = BigDecimalVector.createRandom(dimensions, BigInteger.ZERO, b.divide(BigInteger.TWO)).toBigIntegerVector();
        BigIntegerVector mB = BigDecimalMatrix.fromRowVectors(vector.toBigDecimalVector()).multiply(keySet.getPublicKey()).getRowVector(0).toBigIntegerVector();
        return mB.add(errorVector);
    }

    /**
     * Decrypts a given message using the GGH decryption
     * @param vector the encrypted vector
     * @param keySet the GGHKeySet which was also used for encryption
     * @return a BigIntegerVector containing the decrypted message
     * @throws ArithmeticException if the dimensions of the vector and the matrices do not match
     */
    public static BigIntegerVector decrypt(BigIntegerVector vector, GGHKeySet keySet) {
        if(vector.size() != keySet.getPrivateKey().getKey().rows()) {
            throw new ArithmeticException("Dimension mismatch: expected " + vector.size() + " but got vector with " + vector.size());
        }
        BigDecimalMatrix bInv = keySet.getPrivateKey().getKey().getInverse();
        BigDecimalVector cerr = BigDecimalMatrix.fromRowVectors(vector.toBigDecimalVector()).multiply(bInv).getRowVector(0);
        cerr.roundToIntegers();
        BigDecimalMatrix cUt = BigDecimalMatrix.fromRowVectors(cerr);
        return cUt.multiply(keySet.getPrivateKey().getValue().getInverse()).getRowVector(0).roundToIntegers().toBigIntegerVector();
    }
}
