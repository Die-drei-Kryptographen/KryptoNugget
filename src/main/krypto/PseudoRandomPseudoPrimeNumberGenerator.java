package main.krypto;

import main.RandomnessManager;
import main.math.ListOfLowPrimes;

import java.math.BigInteger;
import java.util.concurrent.TimeUnit;

public class PseudoRandomPseudoPrimeNumberGenerator {

    public static void main(String[] args) {
        int count = 20;
        int bits = 2048;
        int rounds = 40;
        BigInteger max = BigInteger.TWO.pow(bits).subtract(BigInteger.ONE);
        BigInteger min = max.divide(BigInteger.TWO);

        try {
            TimeUnit.SECONDS.sleep(5);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        long start = System.currentTimeMillis();
        for(int i = 0; i < count; i++) {
            System.out.println(getPseudoRandomPseudoPrimeNumber(min, max, rounds));
        }
        long end = System.currentTimeMillis();
        System.out.println("Time needed to generate " + count + " " + bits + " bit number(s) with " + rounds + " rounds: " + (end - start) + "ms");
        System.out.println("MillerRabin total executes: " + MillerRabinTest.millerRabinCounter);
        System.out.println("MillerRabin executed rounds: " + MillerRabinTest.millerRabinRounds);
        System.out.println("Total number of random numbers retrieved: " + RandomnessManager.getCentralCounter());
    }

    public static BigInteger getPseudoRandomPseudoPrimeNumber(BigInteger min, BigInteger max, int rounds) {
        BigInteger p;
        do {
            p = RandomnessManager.getRandomNumber(min, max);
        } while (!doSimplePrimeCheck(p) || !MillerRabinTest.executeMillerRabin(p, rounds));
        return p;
    }

    public static BigInteger getPseudoRandomPseudoPrimeNumber(BigInteger seed, int bits, int rounds) {
        BigInteger p;
        do {
            p = RandomnessManager.getRandomNumber(seed, bits);
        } while (!doSimplePrimeCheck(p) || !MillerRabinTest.executeMillerRabin(p, rounds));
        return p;
    }

    public static BigInteger getPseudoRandomPseudoPrimeNumber(int bits, int rounds) {
        BigInteger p;
        do {
            p = RandomnessManager.getRandomNumber(bits);
        } while (!doSimplePrimeCheck(p) || !MillerRabinTest.executeMillerRabin(p, rounds));
        return p;
    }

    public static boolean doSimplePrimeCheck(BigInteger p) {
        if(p.mod(BigInteger.TWO).compareTo(BigInteger.ZERO) == 0) return false;
        if(p.compareTo(BigInteger.ONE) == 0) return false;
        String[] lowPrimes = ListOfLowPrimes.lowPrimes;
        if(p.compareTo(new BigInteger(lowPrimes[lowPrimes.length - 1])) <= 0) return checkSmallPrimes(p);
        for(int i = 0; i < lowPrimes.length - 1; i++) {
            if(p.mod(new BigInteger(lowPrimes[i])).compareTo(BigInteger.ZERO) == 0) return false;
        }
        return true;
    }

    public static boolean checkSmallPrimes(BigInteger p) {
        String[] lowPrimes = ListOfLowPrimes.lowPrimes;
        for(int i = 0; i < lowPrimes.length; i++) {
            if(p.compareTo(new BigInteger(lowPrimes[i])) == 0) return true;
        }
        return false;
    }
}
