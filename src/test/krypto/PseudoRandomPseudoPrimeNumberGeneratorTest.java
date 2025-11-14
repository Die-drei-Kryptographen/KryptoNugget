package test.krypto;

import main.krypto.PseudoRandomPseudoPrimeNumberGenerator;
import org.junit.Assert;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class PseudoRandomPseudoPrimeNumberGeneratorTest {

    @Test
    public void checksInvalidRanges() {
        BigInteger p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(new BigInteger("0"), new BigInteger("3"), 40);
        Assert.assertNull(p); // Keine validen Primzahlen in (0..2)
        p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(new BigInteger("4"), new BigInteger("4"), 40);
        Assert.assertNull(p); // Keine valide Range: min == max
        p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(new BigInteger("5"), new BigInteger("4"), 40);
        Assert.assertNull(p); // Keine valide Range: min > max
        p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(new BigInteger("4"), new BigInteger("5"), 40);
        Assert.assertEquals(0, p.compareTo(BigInteger.ZERO)); // Nur eine gerade Zahl in der Range
        p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(new BigInteger("9"), new BigInteger("10"), 40);
        Assert.assertEquals(0, p.compareTo(BigInteger.ZERO)); // Nur eine kleine, sicher nicht prime zahl ist in der Range
    }

    @Test
    public void terminatesAfterTooManyTries() {
        BigInteger p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(new BigInteger("10000"), new BigInteger("10002"), 40);
        Assert.assertEquals(0, p.compareTo(BigInteger.ONE)); // sowohl 10000 als auch 10001 sind keine Primzahlen, es können also keine gefunden werden
    }

    @Test
    public void generatesLowPrimes() {
        BigInteger[] primes = new BigInteger[100];
        for (int i = 0; i < primes.length; i++) {
            primes[i] = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(BigInteger.ZERO, new BigInteger("1000"), 40);
            Assert.assertTrue(PseudoRandomPseudoPrimeNumberGenerator.doSimplePrimeCheck(primes[i]));
            Assert.assertTrue(primes[i].isProbablePrime(1000));
        }
    }
}
