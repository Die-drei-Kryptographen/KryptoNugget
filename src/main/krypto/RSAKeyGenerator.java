package main.krypto;

import javafx.util.Pair;
import main.RandomnessManager;
import main.math.ExtendedEuclideanAlgorithm;

import java.math.BigInteger;

public class RSAKeyGenerator {

    private static final int MAX_TRIES = 1000;

    /**
     * Generates a RSAKeySet where p and q are probable primes with bits/2 bits and e ranging from 3 to n-1
     * @param seed the sees used for number generation
     * @param bits the number of bits for n, should be even and at least 4, otherwise returns an empty RSAKeySet
     * @param rounds the number of miller-rabin rounds for the primality test
     * @return a RSAKeySet which consists of two keys (public and private).
     * Each key contains two BigIntegers, the public key contains n and e, the private key contains n and d
     * @throws IllegalArgumentException if bits < 6
     * @throws ArithmeticException if no two primes could be found in the range, is very unlikely because MAX_TRIES is 1000
     */
    public static RSAKeySet generate(BigInteger seed, int bits, int rounds) {
        if(bits % 2 != 0) throw new IllegalArgumentException("bits must be even");
        if(bits < 6) throw new IllegalArgumentException("bits must be at least 6");
        Pair<BigInteger, BigInteger> primes = generateTwoDifferentPrimes(seed, bits, rounds);
        BigInteger p = primes.getKey();
        BigInteger q = primes.getValue();
        BigInteger n = p.multiply(q);
        BigInteger phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));
        BigInteger e;
        ExtendedEuclideanAlgorithm.Result eeaResult;
        BigInteger min = new BigInteger("3");
        BigInteger max = n.subtract(BigInteger.ONE);
        do {
            e = RandomnessManager.getRandomNumber(seed, min, max);
            eeaResult = ExtendedEuclideanAlgorithm.compute(e, phi);
        } while(eeaResult.gcd.compareTo(BigInteger.ONE) != 0);
        BigInteger d = ExtendedEuclideanAlgorithm.modInverse(e, phi);
        return new RSAKeySet(n, e, d);
    }

    /**
     * Generates a RSAKeySet where p and q are probable primes with bits/2 bits and e ranging from 3 to n-1
     * @param bits the number of bits for n, should be even and at least 4, otherwise returns an empty RSAKeySet
     * @param rounds the number of miller-rabin rounds for the primality test
     * @return a RSAKeySet which consists of two keys (public and private).
     * Each key contains two BigIntegers, the public key contains n and e, the private key contains n and d
     * @throws IllegalArgumentException if bits < 6
     * @throws ArithmeticException if no two primes could be found in the range, is very unlikely because MAX_TRIES is 1000
     */
    public static RSAKeySet generate(int bits, int rounds) {
        if(bits % 2 != 0) throw new IllegalArgumentException("bits must be even");
        if(bits < 6) throw new IllegalArgumentException("bits must be at least 6");
        Pair<BigInteger, BigInteger> primes = generateTwoDifferentPrimes(bits, rounds);
        BigInteger p = primes.getKey();
        BigInteger q = primes.getValue();
        BigInteger n = p.multiply(q);
        BigInteger phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));
        BigInteger e;
        ExtendedEuclideanAlgorithm.Result eeaResult;
        BigInteger min = new BigInteger("3");
        BigInteger max = n.subtract(BigInteger.ONE);
        do {
            e = RandomnessManager.getRandomNumber(min, max);
            eeaResult = ExtendedEuclideanAlgorithm.compute(e, phi);
        } while(eeaResult.gcd.compareTo(BigInteger.ONE) != 0);
        BigInteger d = ExtendedEuclideanAlgorithm.modInverse(e, phi);
        return new RSAKeySet(n, e, d);
    }

    /**
     * Should only be used internally and for testing
     * @param bits the number of bits the primes should have
     * @param rounds the number of Miller-Rabin rounds
     * @return two different primes with n bits
     * @throws ArithmeticException if no two primes could be found in range
     */
    public static Pair<BigInteger, BigInteger> generateTwoDifferentPrimes(BigInteger seed, int bits, int rounds) {
        BigInteger p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(seed, bits / 2, rounds);
        BigInteger q = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(seed, bits / 2, rounds);
        int tries = 0;
        while(tries < MAX_TRIES && p.compareTo(q) == 0) {
            q = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(seed, bits / 2, rounds);
            tries++;
        }
        if(p.compareTo(q) == 0) {
            // very unlikely to occur because MAX_TRIES is 1000, therefore not testable
            throw new ArithmeticException("no two primes could be found in range in " + MAX_TRIES + " tries");
        }
        return new Pair<>(p, q);
    }

    /**
     * Should only be used internally and for testing
     * @param bits the number of bits the primes should have
     * @param rounds the number of Miller-Rabin rounds
     * @return two different primes with n bits
     * @throws ArithmeticException if no two primes could be found in range
     */
    public static Pair<BigInteger, BigInteger> generateTwoDifferentPrimes(int bits, int rounds) {
        BigInteger p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(bits / 2, rounds);
        BigInteger q = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(bits / 2, rounds);
        int tries = 0;
        while(tries < MAX_TRIES && p.compareTo(q) == 0) {
            q = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(bits / 2, rounds);
            tries++;
        }
        if(p.compareTo(q) == 0) {
            // very unlikely to occur because MAX_TRIES is 1000, therefore not testable
            throw new ArithmeticException("no two primes could be found in range in " + MAX_TRIES + " tries");
        }
        return new Pair<>(p, q);
    }
}
