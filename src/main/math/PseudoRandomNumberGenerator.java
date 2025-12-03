package main.math;

import main.Constants;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

public class PseudoRandomNumberGenerator {

    private static BigDecimal sqrtSeed = null;
    public static int currentprecision = 0;

    /**
     * Produziert eine Pseudozufallszahl mithilfe des reellen Teils einer Zahl
     * @param seed darf keine Quadratzahl sein
     * @param index zentral inkrementierter Index der Zufallszahl
     * @param min Untergrenze (inklusiv)
     * @param max Obergrenze (exklusiv)
     * @return a pseudo random number
     */ // TODO: Deutsche Beschreibungen ersetzen
    public static int getRandomNumber(int seed, int index, int min, int max) {
        return (int) Math.floor((index * Math.sqrt(seed) % 1)*(max - min)) + min;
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
     * Produziert eine Pseudozufallszahl mithilfe des reellen Teils einer Zahl
     * @param seed darf keine Quadratzahl sein
     * @param index zentral inkrementierter Index der Zufallszahl
     * @param min Untergrenze (inklusiv)
     * @param max Obergrenze (exklusiv)
     * @return a pseudo random number
     */
    public static BigInteger getRandomBigInteger(BigInteger seed, BigInteger index, BigInteger min, BigInteger max) {
        BigDecimal scale = new BigDecimal(max.subtract(min));
        adjustPrecisionIfCurrentIsSmaller(seed, Constants.NUMBER_GENERATION_PRECISION);
        BigDecimal factor = new BigDecimal(index).multiply(sqrtSeed);
        factor = factor.subtract(new BigDecimal(factor.toBigInteger()));
        return factor.multiply(scale).toBigInteger().add(min);
    }

    /**
     * Diese Methode ist rein zum Testen der Präzision erschaffen worden, Benutzung im Rest der Applikation vorher absprechen
     * @param seed darf keine Quadratzahl sein
     * @param index zentral inkrementierter Index der Zufallszahl
     * @param min Untergrenze (inklusiv)
     * @param max Obergrenze (exklusiv)
     * @param precision Einstellwert für die Präzision der Quadratwurzeloperation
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
     * Generiert eine Pseudozufallszahl mit
     * @param seed darf keine Quadratzahl sein
     * @param index zentral inkrementierter Index der Zufallszahl
     * @param bits Anzahl der bits der Pseudozufallszahl
     * @return a pseudo random number with the given precision
     */
    public static BigInteger getRandomBigIntegerPrecision(BigInteger seed, BigInteger index, int bits) {
        BigInteger max = FastExponentiation.squareAndMultiply(BigInteger.TWO, new BigInteger(bits + ""));
        BigInteger min = FastExponentiation.squareAndMultiply(BigInteger.TWO, new BigInteger((bits - 1) + ""));
        BigDecimal scale = new BigDecimal(max.subtract(min));
        adjustPrecisionIfCurrentNotEquals(seed, bits);
        BigDecimal factor = new BigDecimal(index).multiply(sqrtSeed);
        factor = factor.subtract(new BigDecimal(factor.toBigInteger()));
        return factor.multiply(scale).toBigInteger().add(min);
    }

    private static void adjustPrecisionIfCurrentIsSmaller(BigInteger seed, int wantedPrecision) {
        if(currentprecision < wantedPrecision) {
            MathContext mathContext = new MathContext(wantedPrecision);
            currentprecision = wantedPrecision;
            sqrtSeed = new BigDecimal(seed).sqrt(mathContext);
        }
    }

    private static void adjustPrecisionIfCurrentNotEquals(BigInteger seed, int wantedPrecision) {
        if(currentprecision != wantedPrecision) {
            MathContext mathContext = new MathContext(wantedPrecision);
            currentprecision = wantedPrecision;
            sqrtSeed = new BigDecimal(seed).sqrt(mathContext);
        }
    }
}
