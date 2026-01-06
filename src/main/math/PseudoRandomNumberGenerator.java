package main.math;

import main.Constants;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

public class PseudoRandomNumberGenerator {

    private static BigDecimal sqrtSeed = null;
    public static int currentprecision = 0;

    /**
     * Produces a pseudo random number using the real part of a number
     * @param seed must not be a square number
     * @param index the central incremented index
     * @param min the lower bound (inclusive)
     * @param max the upper bound (exclusive)
     * @return a pseudo random number
     */
    public static int getRandomNumber(int seed, int index, int min, int max) {
        int scale = max - min;
        double sqrt = Math.sqrt(seed);
        double factor = index * sqrt;
        factor = factor - Math.floor(factor);
        return (int) (factor * scale + min);
        //return (int) Math.floor((index * Math.sqrt(seed) % 1)*(max - min)) + min;
    }

    /**
     * Produces a pseudo random {@code BigDecimal} using the real part of a number
     * @param seed must not be a square number
     * @param index the central incremented index
     * @param min the lower bound (inclusive)
     * @param max the upper bound (exclusive)
     * @return a pseudo random {@code BigDecimal}
     */
    public static BigDecimal getRandomBigDecimal(BigInteger seed, BigInteger index, BigDecimal min, BigDecimal max) {
        BigDecimal scale = max.subtract(min);
        adjustPrecisionIfCurrentIsSmaller(seed, Constants.NUMBER_GENERATION_PRECISION);
        BigDecimal factor = new BigDecimal(index).multiply(sqrtSeed);
        factor = factor.subtract(new BigDecimal(factor.toBigInteger()));
        return factor.multiply(scale).add(min);
    }

    /**
     * Produces a pseudo random {@code BigInteger} using the real part of a number
     * @param seed must not be a square number
     * @param index the central incremented index
     * @param min the lower bound (inclusive)
     * @param max the upper bound (exclusive)
     * @return a pseudo random {@code BigInteger}
     */
    public static BigInteger getRandomBigInteger(BigInteger seed, BigInteger index, BigInteger min, BigInteger max) {
        BigDecimal scale = new BigDecimal(max.subtract(min));
        adjustPrecisionIfCurrentIsSmaller(seed, Constants.NUMBER_GENERATION_PRECISION);
        BigDecimal factor = new BigDecimal(index).multiply(sqrtSeed);
        factor = factor.subtract(new BigDecimal(factor.toBigInteger()));
        return factor.multiply(scale).toBigInteger().add(min);
    }

    /**
     * This methode purely exists to test the precision, do not use in the rest of the programm
     * @param seed must not be a square number
     * @param index the central incremented index
     * @param min the lower bound (inclusive)
     * @param max the upper bound (exclusive)
     * @param precision setting for the precision used in the sqrt() method
     * @return a pseudo random number
     */ // Wird nur im Test verwendet
    @Deprecated
    public static BigInteger getRandomBigIntegerPrecision(BigInteger seed, BigInteger index, BigInteger min, BigInteger max, int precision) {
        BigDecimal scale = new BigDecimal(max.subtract(min));
        adjustPrecisionIfCurrentNotEquals(seed, precision);
        BigDecimal factor = new BigDecimal(index).multiply(sqrtSeed);
        factor = factor.subtract(new BigDecimal(factor.toBigInteger()));
        return factor.multiply(scale).toBigInteger().add(min);
    }

    /**
     * Generates a random number with the given amount of bits
     * @param seed must not be a square number
     * @param index the central incremented index
     * @param bits the number of bits of the random number
     * @return a pseudo random number with the given number of bits
     */
    public static BigInteger getRandomBigIntegerPrecision(BigInteger seed, BigInteger index, int bits) {
        BigInteger max = FastExponentiation.squareAndMultiply(BigInteger.TWO, new BigInteger(bits + ""));
        BigInteger min = FastExponentiation.squareAndMultiply(BigInteger.TWO, new BigInteger((bits - 1) + ""));
        BigDecimal scale = new BigDecimal(max.subtract(min));
        adjustPrecisionIfCurrentIsSmaller(seed, bits); // adjustPrecisionIfCurrentNotEquals(seed, bits); wäre hier falsch
        BigDecimal factor = new BigDecimal(index).multiply(sqrtSeed);
        factor = factor.subtract(new BigDecimal(factor.toBigInteger()));
        return factor.multiply(scale).toBigInteger().add(min);
    }

    /**
     * adjusts the precision if the current precision is smaller than the wanted precision
     * @param seed the seed
     * @param wantedPrecision the minimum wanted precision
     */
    private static void adjustPrecisionIfCurrentIsSmaller(BigInteger seed, int wantedPrecision) {
        if(currentprecision < wantedPrecision) {
            MathContext mathContext = new MathContext(wantedPrecision);
            currentprecision = wantedPrecision;
            sqrtSeed = new BigDecimal(seed).sqrt(mathContext);
        }
    }

    /**
     * adjusts the precision if the current precision does not equal the wanted precision.
     * only used for precision testing for now
     * @param seed the seed
     * @param wantedPrecision the wanted precision
     */
    private static void adjustPrecisionIfCurrentNotEquals(BigInteger seed, int wantedPrecision) {
        if(currentprecision != wantedPrecision) {
            MathContext mathContext = new MathContext(wantedPrecision);
            currentprecision = wantedPrecision;
            sqrtSeed = new BigDecimal(seed).sqrt(mathContext);
        }
    }
}
