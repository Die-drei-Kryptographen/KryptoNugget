package main.math;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Vector;

public class FastExponentiation {

    private static final HashMap<Vector<BigInteger>, BigInteger> cache = new HashMap<>();
    private static final HashMap<Vector<BigInteger>, BigInteger> cache2 = new HashMap<>();

    /**
     * Uses the square and multiply algorithm to calculate base^exponent
     * @param base the base of the exponentiation
     * @param exponent the exponent of the exponentiation
     * @return base^exponent
     */
    public static BigInteger squareAndMultiply(BigInteger base, BigInteger exponent) {
        if(exponent.compareTo(BigInteger.ZERO) == 0) return BigInteger.ONE;
        BigInteger result = base;
        String binary = exponent.toString(2);
        for(int i = 1; i < binary.length(); i++) {
            result = result.multiply(result);
            if(binary.charAt(i) == '1') {
                result = result.multiply(base);
            }
        }
        return result;
    }

    /**
     * Uses the square and multiply algorithm to calculate base^exponent mod modulus.
     * Uses caching to improves performance
     * @param base the base of the exponentiation
     * @param exponent the exponent of the exponentiation
     * @param modulus the modulus
     * @return base^exponent mod modulus
     */
    public static BigInteger squareAndMultiplyAndMod(BigInteger base, BigInteger exponent, BigInteger modulus) {
        if(exponent.compareTo(BigInteger.ZERO) == 0) return BigInteger.ONE;
        if(exponent.compareTo(BigInteger.ONE) == 0) return base;
        //if(modulus.compareTo(base) >= 0) base = base.mod(modulus); // sollte bei uns nie der fall sein
        Vector<BigInteger> params = new Vector<>(3);
        params.add(base);
        params.add(exponent);
        params.add(modulus);
        if(cache.containsKey(params)) return cache.get(params);
        BigInteger result = base;
        String binary = exponent.toString(2);
        for(int i = 1; i < binary.length(); i++) {
            Vector<BigInteger> squareMod = new Vector<>(2);
            squareMod.add(result);
            squareMod.add(modulus);
            if(cache2.containsKey(squareMod)) result = cache2.get(squareMod);
            else {
                result = result.multiply(result).mod(modulus);
                cache2.put(squareMod, result);
            }
            if(binary.charAt(i) == '1') {
                result = result.multiply(base).mod(modulus);
            }
        }
        cache.put(params, result);
        return result;
    }
}
