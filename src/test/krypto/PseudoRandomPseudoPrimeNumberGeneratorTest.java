package test.krypto;

import main.RandomnessManager;
import main.krypto.MillerRabinTest;
import main.krypto.PseudoRandomPseudoPrimeNumberGenerator;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

public class PseudoRandomPseudoPrimeNumberGeneratorTest {

    @Test
    public void checksInvalidRanges() {
        BigInteger p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(
                new BigInteger("0"), new BigInteger("3"), 40
        );
        assertNull(p); // Keine validen Primzahlen in (0..2)

        p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(
                new BigInteger("4"), new BigInteger("4"), 40
        );
        assertNull(p); // Keine valide Range: min == max

        p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(
                new BigInteger("5"), new BigInteger("4"), 40
        );
        assertNull(p); // Keine valide Range: min > max

        p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(
                new BigInteger("4"), new BigInteger("5"), 40
        );
        assertEquals(0, p.compareTo(BigInteger.ZERO)); // Nur eine gerade Zahl in der Range

        p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(
                new BigInteger("9"), new BigInteger("10"), 40
        );
        assertEquals(0, p.compareTo(BigInteger.ZERO)); // Nur eine kleine, sicher nicht prime Zahl ist in der Range
    }

    @Test
    public void terminatesAfterTooManyTries() {
        BigInteger p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(
                new BigInteger("10000"), new BigInteger("10002"), 40
        );
        assertEquals(0, p.compareTo(BigInteger.ONE)); // sowohl 10000 als auch 10001 sind keine Primzahlen
    }

    @Test
    public void generatesLowPrimes() {
        BigInteger[] primes = new BigInteger[100];
        for (int i = 0; i < primes.length; i++) {
            primes[i] = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(
                    BigInteger.ZERO, new BigInteger("1000"), 40
            );
            assertTrue(PseudoRandomPseudoPrimeNumberGenerator.doSimplePrimeCheck(primes[i]));
            assertTrue(primes[i].isProbablePrime(1000));
        }
    }

    @Test
    public void testRuntime() {
        int count = 2;
        int bits = 512;
        int rounds = 40;
        BigInteger seed = new BigInteger("42");
        BigInteger max = BigInteger.TWO.pow(bits).subtract(BigInteger.ONE);
        BigInteger min = max.divide(BigInteger.TWO);

        long start = System.currentTimeMillis();
        for (int i = 0; i < count; i++) {
            System.out.println(PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(seed, min, max, rounds));
        }
        long end = System.currentTimeMillis();

        System.out.println("Time needed to generate " + count + " " + bits + " bit number(s) with " + rounds + " rounds: " + (end - start) + "ms");
        System.out.println("MillerRabin total executes: " + MillerRabinTest.millerRabinCounter);
        System.out.println("MillerRabin executed rounds: " + MillerRabinTest.millerRabinRounds);
        System.out.println("Total number of random numbers retrieved: " + RandomnessManager.getCentralCounter());
    }
}
