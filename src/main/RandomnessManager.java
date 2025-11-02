package main;

import main.math.PseudoRandomNumberGenerator;

import java.math.BigInteger;

public class RandomnessManager {

    private static BigInteger seed = new BigInteger("187");
    private static BigInteger centralCounter = BigInteger.ONE;

    public static BigInteger getRandomNumber(BigInteger min, BigInteger max) {
        BigInteger result = PseudoRandomNumberGenerator.getRandomBigInteger(seed, centralCounter, min, max);
        centralCounter = centralCounter.add(BigInteger.ONE);
        return result;
    }

    public static BigInteger getCentralCounter() {
        return centralCounter;
    }
}
