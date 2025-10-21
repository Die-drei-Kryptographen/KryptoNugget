package main.math;

import main.math.PseudoRandomNumberGenerator;

import java.math.BigInteger;
import java.util.ArrayList;

public class FastExponentiation {

    public static void main(String[] args) {
        BigInteger modulus = new BigInteger("2").pow(2048);

        BigInteger base = new BigInteger("777777");
        BigInteger exponent = new BigInteger("8192");
        BigInteger result = base.modPow(exponent, modulus);
        //System.out.println(result);
        //System.out.println(fastExponentiationWithModulo(base, exponent, modulus));

        BigInteger seed = new BigInteger("7");
        BigInteger index = BigInteger.ONE;
        BigInteger min = BigInteger.ZERO;
        BigInteger max = BigInteger.TEN;
        for(int i = 0; i < 100; i++) {
            BigInteger rand = main.math.PseudoRandomNumberGenerator.getRandomBigInteger(seed, index, min, max);
            System.out.println(rand);
            index = index.add(BigInteger.ONE);
        }
        //benchmark(69420, modulus, 100);
    }

    private static void benchmark(int seed, BigInteger modulus, int rounds) {
        System.out.println("Benchmark:");
        ArrayList<BigInteger> resultsModPow = new ArrayList<BigInteger>();
        ArrayList<BigInteger> resultsFast = new ArrayList<BigInteger>();
        ArrayList<BigInteger> resultsMod = new ArrayList<BigInteger>();
        long start = System.currentTimeMillis();
        for (int i = 0; i < rounds; i++) {
            BigInteger base = new BigInteger(PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 100000, 1000000) + "");
            BigInteger exponent = new BigInteger(main.math.PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 2048, 65536) + "");
            resultsModPow.add(base.modPow(exponent, modulus));
        }
        long end = System.currentTimeMillis();
        System.out.println("modPow time: " + (end - start) + "ms");
        start = System.currentTimeMillis();
        for (int i = 0; i < rounds; i++) {
            BigInteger base = new BigInteger(main.math.PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 100000, 1000000) + "");
            BigInteger exponent = new BigInteger(main.math.PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 2048, 65536) + "");
            resultsFast.add(fastExponentiationWithModulo(base, exponent, modulus));
        }
        end = System.currentTimeMillis();
        System.out.println("fastExponentiationWithModulo time: " + (end - start) + "ms");
        start = System.currentTimeMillis();
        for (int i = 0; i < rounds; i++) {
            BigInteger base = new BigInteger(main.math.PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 100000, 1000000) + "");
            BigInteger exponent = new BigInteger(main.math.PseudoRandomNumberGenerator.getRandomNumber(seed, i + 1, 2048, 65536) + "");
            resultsMod.add(base.pow(exponent.intValue()).mod(modulus));
        }
        end = System.currentTimeMillis();
        System.out.println("pow and mod time: " + (end - start) + "ms");
        resultsMod.forEach((num) -> {
            System.out.println(num);
        });
    }

    /**
     * Uses fast exponentiation to calculate base^exponent
     * @param base the base
     * @param exponent the exponent
     * @return
     */
    public static BigInteger fastExponentiation(BigInteger base, BigInteger exponent) {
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
    public static BigInteger fastExponentiationWithModulo(BigInteger base, BigInteger exponent, BigInteger mod) {
        BigInteger result = BigInteger.ONE;
        while (exponent.longValue() >= 1) {
            if ((exponent.and(BigInteger.ONE)).longValue() == 0) {
                base = base.multiply(base);
                base.mod(mod);
                exponent = exponent.divide(BigInteger.TWO);
            } else {
                result = result.multiply(base);
                result = result.mod(mod); // ist das nötig? (ggf lieber nur am ende der funktion?)
                exponent = exponent.subtract(BigInteger.ONE);
            }
        }
        return result;
    }
}
