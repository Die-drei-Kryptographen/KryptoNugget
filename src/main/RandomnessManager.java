package main;

import main.math.PseudoRandomNumberGenerator;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

public class RandomnessManager {

    private static BigInteger seed = new BigInteger("69"); // 69 für first in 2s, 187 für first in 8 aber danach erstmal schnell
    private static BigInteger centralCounter = BigInteger.ONE;

    /**
     * Needed for creating unimodular matrices
     * @param min the lower bound (inclusive)
     * @param max the upper bound (exclusive)
     * @return a pseudo-random int
     */
    public static int getRandomInt(int min, int max) {
        int result = PseudoRandomNumberGenerator.getRandomNumber(seed.intValue(), centralCounter.intValue(), min, max);
        centralCounter = centralCounter.add(BigInteger.ONE);
        return result;
    }

    /**
     * Generates a pseudo random {@code BigDecimal} using the central counter, which is incremented after each generation
     * @param min the lower bound (inclusive)
     * @param max the upper bound (exclusive)
     * @return a pseudo random {@code BigDecimal}
     */
    public static BigDecimal getRandomNumber(BigDecimal min, BigDecimal max) {
        BigDecimal result = PseudoRandomNumberGenerator.getRandomBigDecimal(seed, centralCounter, min, max);
        centralCounter = centralCounter.add(BigInteger.ONE);
        return result;
    }

    /**
     * Generates a pseudo-random BigInteger with the central counter, which is incremented after generation
     * Uses the given seed for number generation and saves it for future uses
     * @param seed the seed used for number generation
     * @param min the lower bound (inclusive)
     * @param max the upper bound (exclusive)
     * @return a pseudo-random BigInteger
     */
    public static BigInteger getRandomNumber(BigInteger seed, BigInteger min, BigInteger max) {
        if(!isSeedValid(seed)) throw new IllegalArgumentException("seed cannot be a square number");
        RandomnessManager.seed = seed;
        BigInteger result = PseudoRandomNumberGenerator.getRandomBigInteger(seed, centralCounter, min, max);
        centralCounter = centralCounter.add(BigInteger.ONE);
        return result;
    }

    /**
     * Generates a pseudo-random BigInteger with the central counter, which is incremented after generation
     * Uses the previously used seed, or the default if there was none used before
     * @param min the lower bound (inclusive)
     * @param max the upper bound (exclusive)
     * @return a pseudo-random BigInteger
     */
    public static BigInteger getRandomNumber(BigInteger min, BigInteger max) {
        BigInteger result = PseudoRandomNumberGenerator.getRandomBigInteger(seed, centralCounter, min, max);
        centralCounter = centralCounter.add(BigInteger.ONE);
        return result;
    }

    /**
     * Generates a pseudo-random BigInteger with the central counter, which is incremented after generation
     * Uses the given seed for number generation and saves it for future uses
     * @param seed the seed used for number generation
     * @param bits the number of bits the pseudo-random number will have
     * @return a pseudo-random BigInteger
     */
    public static BigInteger getRandomNumber(BigInteger seed, int bits) {
        if(!isSeedValid(seed)) throw new IllegalArgumentException("seed cannot be a square number");
        RandomnessManager.seed = seed;
        BigInteger result = PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, centralCounter, bits);
        centralCounter = centralCounter.add(BigInteger.ONE);
        return result;
    }

    /**
     * Generates a pseudo-random BigInteger with the central counter, which is incremented after generation
     * Uses the previously used seed, or the default if there was none used before
     * @param bits the number of bits the pseudo-random number will have
     * @return a pseudo-random BigInteger
     */
    public static BigInteger getRandomNumber(int bits) {
        BigInteger result = PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, centralCounter, bits);
        centralCounter = centralCounter.add(BigInteger.ONE);
        return result;
    }

    /**
     * @return the central counter as a BigInteger
     */
    public static BigInteger getCentralCounter() {
        return centralCounter;
    }

    /**
     * Resets the central Counter to BigInteger.ONE
     */
    public static void resetCentralCounter() {
        centralCounter = BigInteger.ONE;
    }

    private static boolean isSeedValid(BigInteger seed) {
        BigDecimal seedBigDecimal = new BigDecimal(seed);
        MathContext mc = new MathContext(Constants.NUMBER_GENERATION_PRECISION);
        seedBigDecimal = seedBigDecimal.sqrt(mc);
        try {
            seedBigDecimal.toBigIntegerExact();
        } catch(Exception e) {
            return true;
        }
        return false;
    }
}
