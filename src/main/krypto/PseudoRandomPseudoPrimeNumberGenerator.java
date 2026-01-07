package main.krypto;

import main.RandomnessManager;
import main.math.ListOfLowPrimes;

import java.math.BigInteger;

public class PseudoRandomPseudoPrimeNumberGenerator {

    private static final int MAX_TRIES = 10_000;

    /**
     * Generates a pseudo random pseudo prime BigInteger, does never return 2!
     * @param seed the seed used for generating pseudo prime numbers
     * @param min < max, the lower bound for the range in which to find a prime number
     * @param max >= 4, the upper bound for the range in which to find a prime number
     * @param rounds the number of miller-rabin rounds
     * @return null if the given range is invalid,
     * BigInteger.ZERO if the range does certainly not contain a prime number,
     * BigInteger.ONE if it did not find a prime in 2^31 tries,
     * a probable prime number otherwise
     */
    @SuppressWarnings("unused")
    public static BigInteger getPseudoRandomPseudoPrimeNumber(BigInteger seed, BigInteger min, BigInteger max, int rounds) {
        if(max.compareTo(new BigInteger("3")) <= 0) return null; // kleinste Primzahl hier ist 3, max muss einen drüber sein (exklusive)
        if(min.compareTo(max) >= 0) return null; // max <= min? => ungültig
        if(min.add(BigInteger.ONE).compareTo(max) == 0 && !doSimplePrimeCheck(min)) return BigInteger.ZERO; // ranges mit einer geraden oder sicher nicht primen zahl rausfiltern
        BigInteger p;
        int i = 0;
        do {
            p = RandomnessManager.getRandomNumber(seed, min, max);
            i++;
        } while (i <= MAX_TRIES && (!doSimplePrimeCheck(p) || !MillerRabinTest.executeMillerRabin(p, rounds)));
        if(i == (MAX_TRIES + 1)) return BigInteger.ONE;
        return p;
    }

    /**
     * Generates a pseudo random pseudo prime BigInteger, does never return 2!
     * @param min < max, the lower bound for the range in which to find a prime number
     * @param max >= 4, the upper bound for the range in which to find a prime number
     * @param rounds the number of miller-rabin rounds
     * @return null if the given range is invalid,
     * BigInteger.ZERO if the range does certainly not contain a prime number,
     * BigInteger.ONE if it did not find a prime in 2^31 tries,
     * a probable prime number otherwise
     */
    public static BigInteger getPseudoRandomPseudoPrimeNumber(BigInteger min, BigInteger max, int rounds) {
        if(max.compareTo(new BigInteger("3")) <= 0) return null; // kleinste Primzahl hier ist 3, max muss einen drüber sein (exklusive)
        if(min.compareTo(max) >= 0) return null; // max <= min? => ungültig
        if(min.add(BigInteger.ONE).compareTo(max) == 0 && !doSimplePrimeCheck(min)) return BigInteger.ZERO; // ranges mit einer geraden oder sicher nicht primen zahl rausfiltern
        BigInteger p;
        int i = 1;
        do {
            p = RandomnessManager.getRandomNumber(min, max);
            i++;
        } while (i <= MAX_TRIES && (!doSimplePrimeCheck(p) || !MillerRabinTest.executeMillerRabin(p, rounds)));
        if(i == (MAX_TRIES + 1)) return BigInteger.ONE;
        return p;
    }

    /**
     * Generates a pseudo random pseudo prime BigInteger, does never return 2!
     * @param seed the seed used for generating pseudo prime numbers
     * @param bits >= 2 the number of bits the prime number will have
     * @param rounds the number of miller-rabin rounds
     * @return null if the given range is invalid,
     * a probable prime number otherwise
     * @throws IllegalArgumentException if bits < 2
     */
    public static BigInteger getPseudoRandomPseudoPrimeNumber(BigInteger seed, int bits, int rounds) {
        if(bits < 2) throw new IllegalArgumentException("bits must be at least 2");
        BigInteger p;
        do {
            p = RandomnessManager.getRandomNumber(seed, bits);
        } while (!doSimplePrimeCheck(p) || !MillerRabinTest.executeMillerRabin(p, rounds));
        return p;
    }

    /**
     * Generates a pseudo random pseudo prime BigInteger, does never return 2!
     * @param bits >= 2 the number of bits the prime number will have
     * @param rounds the number of miller-rabin rounds
     * @return a probable prime number
     * @throws IllegalArgumentException if bits < 2
     */
    public static BigInteger getPseudoRandomPseudoPrimeNumber(int bits, int rounds) {
        if(bits < 2) throw new IllegalArgumentException("bits must be at least 2");
        BigInteger p;
        do {
            p = RandomnessManager.getRandomNumber(bits);
        } while (!doSimplePrimeCheck(p) || !MillerRabinTest.executeMillerRabin(p, rounds));
        return p;
    }

    /**
     * Does a simple prime check whether p is a prime or could be a prime
     * @param p a number to check if it is prime
     * @return false if it is an even number, one, or has a low prime number as a divisor
     * true, if it is a definite prime number up to the highest prime number in the lowPrimes array
     * or if none of the lowPrimes divides into p if it is larger than the highest prime in the lowPrimes array
     */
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

    private static boolean checkSmallPrimes(BigInteger p) {
        String[] lowPrimes = ListOfLowPrimes.lowPrimes;
        for(int i = 0; i < lowPrimes.length; i++) {
            if(p.compareTo(new BigInteger(lowPrimes[i])) == 0) return true;
        }
        return false;
    }
}
