package main.krypto;

import main.RandomnessManager;
import main.math.ExtendedEuclideanAlgorithm;
import main.math.FastExponentiation;

import java.math.BigInteger;

public class RSAKeyGenerator {

    private static final int MAX_TRIES = 100000;

    /**
     * Generates a RSAKeySet where p and q are propable primes with bits/2 bits and e ranging from 3 to n-1
     * @param seed the sees used for number generation
     * @param bits the number of bits for n, should be even and at least 4, otherwise returns an empty RSAKeySet
     * @param rounds the number of miller-rabin rounds for the primality test
     * @return a RSAKeySet which consists of two keys (public and private).
     * Each key contains two BigIntegers, the public key contains n and e, the private key contains n and d
     * Returns an empty RSAKeySet = (0, 0, 0) if something went wrong
     */
    public static RSAKeySet generate(BigInteger seed, int bits, int rounds) {
        if(bits % 2 != 0) return new RSAKeySet(BigInteger.ZERO, BigInteger.ZERO, BigInteger.ZERO);
        BigInteger p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(seed, bits / 2, rounds);
        BigInteger q = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(seed, bits / 2, rounds);
        if(p == null || q == null) return new RSAKeySet(BigInteger.ZERO, BigInteger.ZERO, BigInteger.ZERO);
        int tries = 0;
        while(tries < MAX_TRIES && (p.compareTo(q) == 0 || q == null)) {
            q = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(seed, bits / 2, rounds);
            tries++;
        }
        if(p.compareTo(q) == 0 || q == null) return new RSAKeySet(BigInteger.ZERO, BigInteger.ZERO, BigInteger.ZERO);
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
     * Generates a RSAKeySet where p and q are propable primes with bits/2 bits and e ranging from 3 to n-1
     * @param bits the number of bits for n, should be even and at least 4, otherwise returns an empty RSAKeySet
     * @param rounds the number of miller-rabin rounds for the primality test
     * @return a RSAKeySet which consists of two keys (public and private).
     * Each key contains two BigIntegers, the public key contains n and e, the private key contains n and d
     * Returns an empty RSAKeySet = (0, 0, 0) if something went wrong
     */
    public static RSAKeySet generate(int bits, int rounds) {
        if(bits % 2 != 0) return new RSAKeySet(BigInteger.ZERO, BigInteger.ZERO, BigInteger.ZERO);
        BigInteger p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(bits / 2, rounds);
        BigInteger q = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(bits / 2, rounds);
        if(p == null || q == null) return new RSAKeySet(BigInteger.ZERO, BigInteger.ZERO, BigInteger.ZERO);
        int tries = 0;
        while(tries < MAX_TRIES && (p.compareTo(q) == 0 || q == null)) {
            q = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(bits / 2, rounds);
            tries++;
        }
        if(p.compareTo(q) == 0 || q == null) return new RSAKeySet(BigInteger.ZERO, BigInteger.ZERO, BigInteger.ZERO);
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
}
