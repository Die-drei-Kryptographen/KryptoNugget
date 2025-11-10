package main.krypto;

import main.RandomnessManager;
import main.math.ExtendedEuclideanAlgorithm;
import main.math.FastExponentiation;

import java.math.BigInteger;

public class RSAKeyGenerator {

    public static RSAKeySet generate(BigInteger seed, int bits, int rounds) {
        BigInteger p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(seed, bits / 2, rounds);
        BigInteger q = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(seed, bits / 2, rounds);
        BigInteger n = p.multiply(q);
        BigInteger phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));
        BigInteger e;
        ExtendedEuclideanAlgorithm.Result eeaResult;
        do {
            BigInteger min = FastExponentiation.squareAndMultiply(BigInteger.TWO, new BigInteger("64"));
            BigInteger max = FastExponentiation.squareAndMultiply(BigInteger.TWO, new BigInteger("96"));
            e = RandomnessManager.getRandomNumber(seed, min, max);
            eeaResult = ExtendedEuclideanAlgorithm.compute(e, phi);
        } while(eeaResult.gcd.compareTo(BigInteger.ONE) != 0);
        BigInteger d = ExtendedEuclideanAlgorithm.modInverse(e, phi);
        return new RSAKeySet(n, e, d);
    }

    public static RSAKeySet generate(int bits, int rounds) {
        BigInteger p = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(bits / 2, rounds);
        BigInteger q = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(bits / 2, rounds);
        BigInteger n = p.multiply(q);
        BigInteger phi = p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE));
        BigInteger e;
        ExtendedEuclideanAlgorithm.Result eeaResult;
        do {
            BigInteger min = FastExponentiation.squareAndMultiply(BigInteger.TWO, new BigInteger("64"));
            BigInteger max = FastExponentiation.squareAndMultiply(BigInteger.TWO, new BigInteger("96"));
            e = RandomnessManager.getRandomNumber(min, max);
            eeaResult = ExtendedEuclideanAlgorithm.compute(e, phi);
        } while(eeaResult.gcd.compareTo(BigInteger.ONE) != 0);
        BigInteger d = ExtendedEuclideanAlgorithm.modInverse(e, phi);
        return new RSAKeySet(n, e, d);
    }
}
