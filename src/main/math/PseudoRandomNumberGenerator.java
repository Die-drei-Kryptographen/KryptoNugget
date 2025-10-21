package main.math;

import main.Constants;
import org.junit.jupiter.api.Disabled;

import javax.annotation.processing.SupportedAnnotationTypes;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

public class PseudoRandomNumberGenerator {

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
        System.out.println("Scale = " + scale);
        MathContext mathContext = new MathContext(Constants.NUMBER_GENERATION_PRECISION);
        BigDecimal factor = new BigDecimal(index).multiply(new BigDecimal(seed).sqrt(mathContext));
        factor = factor.subtract(new BigDecimal(factor.toBigInteger()));
        System.out.println("Factor = " + factor);
        BigInteger result = factor.multiply(scale).toBigInteger().add(min);
        System.out.println("Factor * Scale -toFloor-> + min");
        System.out.println("Result = " + result);
        return result;
    }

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
        MathContext mathContext = new MathContext(precision);
        BigDecimal factor = new BigDecimal(index).multiply(new BigDecimal(seed).sqrt(mathContext));
        factor = factor.subtract(new BigDecimal(factor.toBigInteger()));
        BigInteger result = factor.multiply(scale).toBigInteger().add(min);
        return result;
    }
}
