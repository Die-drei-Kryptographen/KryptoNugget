package main.math;

import main.math.PseudoRandomNumberGenerator;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;

public class FastExponentiation {

    private static HashMap<Vector<BigInteger>, BigInteger> cache = new HashMap<>();
    private static HashMap<Vector<BigInteger>, BigInteger> cache2 = new HashMap<>();

    public static void main(String[] args) {
        benchmark(7, new BigInteger("2000000"), 10000);
    }

    public static void benchmark(int seed, BigInteger modulus, int rounds) {
        System.out.println("Benchmark:");
        ArrayList<BigInteger> resultsModPow = new ArrayList<BigInteger>();
        ArrayList<BigInteger> resultsSAMMod = new ArrayList<BigInteger>();
        ArrayList<BigInteger> resultsFast = new ArrayList<BigInteger>();
        ArrayList<BigInteger> resultsMod = new ArrayList<BigInteger>();
        long start = System.currentTimeMillis();
        for (int i = 0; i < rounds; i++) {
            BigInteger base = new BigInteger(PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 100000, 1000000) + "");
            BigInteger exponent = new BigInteger(PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 2048, 65536) + "");
            resultsModPow.add(base.modPow(exponent, modulus));
        }
        long end = System.currentTimeMillis();
        System.out.println("modPow time: " + (end - start) + "ms");
        start = System.currentTimeMillis();
        for (int i = 0; i < rounds; i++) {
            BigInteger base = new BigInteger(PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 100000, 1000000) + "");
            BigInteger exponent = new BigInteger(PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 2048, 65536) + "");
            resultsFast.add(squareAndMultiplyAndMod(base, exponent, modulus));
        }
        end = System.currentTimeMillis();
        System.out.println("squareAndMultiplyAndMod time: " + (end - start) + "ms");
        start = System.currentTimeMillis();
        for (int i = 0; i < rounds; i++) {
            BigInteger base = new BigInteger(PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 100000, 1000000) + "");
            BigInteger exponent = new BigInteger(PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 2048, 65536) + "");
            resultsFast.add(fastExponentiationWithModulo(base, exponent, modulus));
        }
        end = System.currentTimeMillis();
        System.out.println("fastExponentiationWithModulo time: " + (end - start) + "ms");
        start = System.currentTimeMillis();
        for (int i = 0; i < rounds; i++) {
            BigInteger base = new BigInteger(PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 100000, 1000000) + "");
            BigInteger exponent = new BigInteger(PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 2048, 65536) + "");
            resultsMod.add(base.pow(exponent.intValue()).mod(modulus));
        }
        end = System.currentTimeMillis();
        System.out.println("pow and mod time: " + (end - start) + "ms");
    }

    /**
     * Uses fast exponentiation to calculate base^exponent
     * @param base the base
     * @param exponent the exponent
     * @return
     */
    @Deprecated
    public static BigInteger fastExponentiation(BigInteger base, BigInteger exponent) {
        if(exponent.compareTo(BigInteger.ZERO) == 0) return BigInteger.ONE;
        BigInteger result = BigInteger.ONE;
        while (exponent.longValue() >= 1) {
            if ((exponent.and(BigInteger.ONE)).longValue() == 0) {
                base = base.multiply(base);
                exponent = exponent.divide(BigInteger.TWO);
            } else {
                result = result.multiply(base);
                exponent = exponent.subtract(BigInteger.ONE);
            }
        }
        return result;
    }

    /**
     * Uses fast exponentiation to calculate base^exponent modulo mod
     * @param base the base
     * @param exponent the exponent
     * @param mod the module
     * @return
     */
    @Deprecated
    public static BigInteger fastExponentiationWithModulo(BigInteger base, BigInteger exponent, BigInteger mod) {
        if(exponent.compareTo(BigInteger.ZERO) == 0) return BigInteger.ONE;
        BigInteger result = BigInteger.ONE;
        while (exponent.compareTo(BigInteger.ONE) >= 0) {
            if (exponent.compareTo(BigInteger.ONE) == 0) {
                base = base.multiply(base);
                base = base.mod(mod);
                exponent = exponent.divide(BigInteger.TWO);
            } else {
                result = result.multiply(base);
                result = result.mod(mod); // ist das nötig? (ggf lieber nur am ende der funktion?)
                exponent = exponent.subtract(BigInteger.ONE);
            }
        }
        return result;
    }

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

    public static BigInteger squareAndMultiplyAndMod(BigInteger base, BigInteger exponent, BigInteger modulus) {
        if(exponent.compareTo(BigInteger.ZERO) == 0) return BigInteger.ONE;
        if(exponent.compareTo(BigInteger.ONE) == 0) return base;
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
