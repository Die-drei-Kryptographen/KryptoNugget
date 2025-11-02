package main.krypto;

import main.RandomnessManager;
import main.math.ExtendedEuclideanAlgorithm;
import main.math.FastExponentiation;
import main.math.PseudoRandomNumberGenerator;

import java.math.BigInteger;

public class MillerRabinTest {

    /**
     * Executes a propabilistic test whether n is prime or not
     * @param n an uneven number for which to test if it is prime
     * @return whether it is propable that it is a prime
     */
    public static boolean executeMillerRabin(BigInteger n, int rounds) {
        // Vorbereitung
        BigInteger minusone = n.subtract(BigInteger.ONE);
        BigInteger s = getLargestPowerOfTwo(minusone);
        BigInteger d = minusone.divide(FastExponentiation.squareAndMultiply(BigInteger.TWO, s));
        // Runden durchführen
        for(int i = 0; i < rounds; i++) {
            if(!doRound(n, s, d, minusone)) return false;
        }
        return true;
    }

    private static boolean doRound(BigInteger n, BigInteger s, BigInteger d, BigInteger minusone) {
        BigInteger a = RandomnessManager.getRandomNumber(BigInteger.TWO, minusone); // sollte man auch mit drei und n-1 starten können da n ungerade
        ExtendedEuclideanAlgorithm.Result result = ExtendedEuclideanAlgorithm.compute(a, n); // ggf durch normalen ggT ersetzen da sonst unnötige Berechnung
        BigInteger ggT = result.gcd;
        if(result.gcd.compareTo(BigInteger.ONE) != 0) return false;
        //BigInteger b = FastExponentiation.fastExponentiationWithModulo(a, d, n); // Variablenname nichtsaussagend aber egal xD
        BigInteger b = FastExponentiation.squareAndMultiplyAndMod(a, d, n);
        if(b.compareTo(BigInteger.ONE) == 0) return true;
        return existsR(n, a, s, d, minusone);
    }

    private static boolean existsR(BigInteger n, BigInteger a, BigInteger s, BigInteger d, BigInteger minusone) {
        for(BigInteger r = BigInteger.ZERO; r.compareTo(s) < 0; r = r.add(BigInteger.ONE)) {
            //BigInteger leftover = FastExponentiation.fastExponentiationWithModulo(a, d.multiply(FastExponentiation.fastExponentiation(BigInteger.TWO, r)), n);
            BigInteger leftover = FastExponentiation.squareAndMultiplyAndMod(a, d.multiply(FastExponentiation.squareAndMultiply(BigInteger.TWO, r)), n);
            if(leftover.compareTo(minusone) == 0) return true;
        }
        return false;
    }

    /**
     * Returns the largest power of two that devides into n
     * @param n
     * @return
     */
    private static BigInteger getLargestPowerOfTwo(BigInteger n) {
        if(n.compareTo(BigInteger.ONE) == 0) return BigInteger.ZERO;
        if(n.compareTo(BigInteger.ZERO) == 0) return BigInteger.ZERO; // ohne diese zeile läuft das programm nicht gescheit durch, sonst ggf endlosschleife
        BigInteger largest = BigInteger.ZERO;
        BigInteger toTest = BigInteger.ONE;
        do {
            largest = largest.add(BigInteger.ONE);
            toTest = toTest.multiply(BigInteger.TWO);
        }
        while(n.mod(toTest).compareTo(BigInteger.ZERO) == 0);
        return largest.subtract(BigInteger.ONE);
    }
}
