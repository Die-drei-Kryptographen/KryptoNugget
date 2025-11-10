package main;

import main.math.PseudoRandomNumberGenerator;

import java.math.BigInteger;

public class RandomnessManager {

    private static BigInteger seed = new BigInteger("42"); // 69 für first in 2s, 187 für first in 8 aber danach erstmal schnell
    private static BigInteger centralCounter = BigInteger.ONE;

    public static BigInteger getRandomNumber(BigInteger min, BigInteger max) {
        BigInteger result = PseudoRandomNumberGenerator.getRandomBigInteger(seed, centralCounter, min, max);
        centralCounter = centralCounter.add(BigInteger.ONE);
        return result;
    }

    public static BigInteger getRandomNumber(BigInteger seed, BigInteger min, BigInteger max) {
        BigInteger result = PseudoRandomNumberGenerator.getRandomBigInteger(seed, centralCounter, min, max);
        centralCounter = centralCounter.add(BigInteger.ONE);
        return result;
    }

    public static BigInteger getRandomNumber(BigInteger seed, int bits) {
        RandomnessManager.seed = seed;
        BigInteger result = PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, centralCounter, bits);
        centralCounter = centralCounter.add(BigInteger.ONE);
        return result;
    }

    public static BigInteger getRandomNumber(int bits) {
        BigInteger result = PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, centralCounter, bits);
        centralCounter = centralCounter.add(BigInteger.ONE);
        return result;
    }

    public static BigInteger getCentralCounter() {
        return centralCounter;
    }

    public static void resetCentralCounter() {
        centralCounter = BigInteger.ONE;
    }
}
