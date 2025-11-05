package main.math;

import main.Constants;
import org.junit.jupiter.api.Disabled;

import javax.annotation.processing.SupportedAnnotationTypes;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

public class PseudoRandomNumberGenerator {

    private static BigDecimal sqrtSeed = null;
    private static int currentprecision = 0;

    /**
     * Produziert eine Pseudozufallszahl mithilfe des reellen Teils einer Zahl
     * @param seed darf keine Quadratzahl sein
     * @param index zentral inkrementierter Index der Zufallszahl
     * @param min Untergrenze (inklusiv)
     * @param max Obergrenze (exklusiv)
     * @return
     */
    public static int getRandomNumber(int seed, int index, int min, int max) {
        return (int) Math.floor((index * Math.sqrt(seed) % 1)*(max - min)) + min;
    }

    /**
     * Produziert eine Pseudozufallszahl mithilfe des reellen Teils einer Zahl
     * @param seed darf keine Quadratzahl sein
     * @param index zentral inkrementierter Index der Zufallszahl
     * @param min Untergrenze (inklusiv)
     * @param max Obergrenze (exklusiv)
     * @return
     */
    public static BigInteger getRandomBigInteger(BigInteger seed, BigInteger index, BigInteger min, BigInteger max) {
        BigDecimal scale = new BigDecimal(max.subtract(min));
        if(currentprecision < Constants.NUMBER_GENERATION_PRECISION) {
            MathContext mathContext = new MathContext(Constants.NUMBER_GENERATION_PRECISION);
            currentprecision = Constants.NUMBER_GENERATION_PRECISION;
            sqrtSeed = new BigDecimal(seed).sqrt(mathContext);
        }
        BigDecimal factor = new BigDecimal(index).multiply(sqrtSeed);
        factor = factor.subtract(new BigDecimal(factor.toBigInteger()));
        BigInteger result = factor.multiply(scale).toBigInteger().add(min);
        return result;
    }

    // TODO?
    /*
    public static BigInteger getRandomUnevenBigInteger(BigInteger seed, BigInteger index, BigInteger min, BigInteger max) {
        BigDecimal scale = new BigDecimal(max.subtract(min));
        MathContext mathContext = new MathContext(Constants.NUMBER_GENERATION_PRECISION);
        if(sqrtSeed == null) sqrtSeed = new BigDecimal(seed).sqrt(mathContext);
        BigDecimal factor = new BigDecimal(index).multiply(sqrtSeed);
        factor = factor.subtract(new BigDecimal(factor.toBigInteger()));
        BigInteger result = factor.multiply(scale).toBigInteger().add(min);
        return result;
    }
    */
    /**
     * Diese Methode ist rein zum Testen der Präzision erschaffen worden, Benutzung im Rest der Applikation vorher absprechen
     * @param seed darf keine Quadratzahl sein
     * @param index zentral inkrementierter Index der Zufallszahl
     * @param min Untergrenze (inklusiv)
     * @param max Obergrenze (exklusiv)
     * @param precision Einstellwert für die Präzision der Quadratwurzeloperation
     * @return
     */
    @Deprecated
    public static BigInteger getRandomBigIntegerPrecision(BigInteger seed, BigInteger index, BigInteger min, BigInteger max, int precision) {
        BigDecimal scale = new BigDecimal(max.subtract(min));
        if(currentprecision < precision) {
            MathContext mathContext = new MathContext(precision);
            currentprecision = precision;
            sqrtSeed = new BigDecimal(seed).sqrt(mathContext);
        }
        BigDecimal factor = new BigDecimal(index).multiply(sqrtSeed);
        factor = factor.subtract(new BigDecimal(factor.toBigInteger()));
        BigInteger result = factor.multiply(scale).toBigInteger().add(min);
        return result;
    }

    /**
     * Generiert eine Pseudozufallszahl mit
     * @param seed darf keine Quadratzahl sein
     * @param index zentral inkrementierter Index der Zufallszahl
     * @param bits Anzahl der bits der Pseudozufallszahl
     * @return
     */
    public static BigInteger getRandomBigIntegerPrecision(BigInteger seed, BigInteger index, int bits) {
        BigInteger max = FastExponentiation.squareAndMultiply(BigInteger.TWO, new BigInteger(bits + "")).subtract(BigInteger.ONE);
        BigInteger min = FastExponentiation.squareAndMultiply(BigInteger.TWO, new BigInteger((bits - 1) + ""));
        BigDecimal scale = new BigDecimal(max.subtract(min));
        if(currentprecision < bits) {
            MathContext mathContext = new MathContext(bits);
            currentprecision = bits;
            sqrtSeed = new BigDecimal(seed).sqrt(mathContext);
        }
        BigDecimal factor = new BigDecimal(index).multiply(sqrtSeed);
        factor = factor.subtract(new BigDecimal(factor.toBigInteger()));
        BigInteger result = factor.multiply(scale).toBigInteger().add(min);
        return result;
    }
}
