package main.math;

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
        return (int) Math.floor((index * Math.sqrt(seed) % 1)*(max - min + 1)) + min;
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
        BigDecimal scale = new BigDecimal(max.subtract(min).add(BigInteger.ONE));
        System.out.println("Scale = " + scale);
        MathContext mathContext = new MathContext(100);
        BigDecimal factor = new BigDecimal(index).multiply(new BigDecimal(seed).sqrt(mathContext));
        factor = factor.subtract(new BigDecimal(factor.toBigInteger()));
        System.out.println("Factor = " + factor);
        BigInteger result = factor.multiply(scale).toBigInteger().add(min);
        System.out.println("Factor * Scale -toFloor-> + min");
        System.out.println("Result = " + result);
        return result;
    }
}
