package test.math;

import main.math.PseudoRandomNumberGenerator;
import org.junit.Assert;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class PseudoRandomNumberGeneratorTest {

    @Test
    void GenerateRandomNumbersWithDifferentRanges() {
        PseudoRandomNumberGenerator rng = new PseudoRandomNumberGenerator();
        //Range 0..10
        Assert.assertEquals(0, rng.getRandomNumber(7, 0, 0, 10));
        Assert.assertEquals(6, rng.getRandomNumber(7, 1, 0, 10));
        Assert.assertEquals(2, rng.getRandomNumber(7, 2, 0, 10));
        //Range 0..100
        Assert.assertEquals(0, rng.getRandomNumber(7, 0, 0, 100));
        Assert.assertEquals(64, rng.getRandomNumber(7, 1, 0, 100));
        Assert.assertEquals(29, rng.getRandomNumber(7, 2, 0, 100));
        //Range 10..20
        Assert.assertEquals(10, rng.getRandomNumber(7, 0, 10, 20));
        Assert.assertEquals(16, rng.getRandomNumber(7, 1, 10, 20));
        Assert.assertEquals(12, rng.getRandomNumber(7, 2, 10, 20));
        // Testen ob Obergrenze exklusiv
        for(int i = 0; i < 1000000; i++) {
            Assert.assertNotEquals(10, rng.getRandomNumber(7, i, 0, 10));
        }
    }

    @Test
    void GenerateRandomBigIntegersWithKnownValuesInDifferentRanges() {
        PseudoRandomNumberGenerator rng = new PseudoRandomNumberGenerator();
        rng.currentprecision = 10;
        BigInteger seed = new BigInteger("7");
        BigInteger TWENTY = new BigInteger("20");
        BigInteger HUNDRED = new BigInteger("100");
        //Range 0..10
        Assert.assertEquals(BigInteger.ZERO, rng.getRandomBigInteger(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN));
        Assert.assertEquals(new BigInteger("6"), rng.getRandomBigInteger(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN));
        Assert.assertEquals(new BigInteger("2"), rng.getRandomBigInteger(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN));
        //Range 0..100
        Assert.assertEquals(BigInteger.ZERO, rng.getRandomBigInteger(seed, BigInteger.ZERO, BigInteger.ZERO, HUNDRED));
        Assert.assertEquals(new BigInteger("64"), rng.getRandomBigInteger(seed, BigInteger.ONE, BigInteger.ZERO, HUNDRED));
        Assert.assertEquals(new BigInteger("29"), rng.getRandomBigInteger(seed, BigInteger.TWO, BigInteger.ZERO, HUNDRED));
        //Range 10..20
        Assert.assertEquals(BigInteger.TEN, rng.getRandomBigInteger(seed, BigInteger.ZERO, BigInteger.TEN, TWENTY));
        Assert.assertEquals(new BigInteger("16"), rng.getRandomBigInteger(seed, BigInteger.ONE, BigInteger.TEN, TWENTY));
        Assert.assertEquals(new BigInteger("12"), rng.getRandomBigInteger(seed, BigInteger.TWO, BigInteger.TEN, TWENTY));
        // Testen ob Obergrenze exklusiv
        for(int i = 0; i < 1000; i++) {
            Assert.assertNotEquals(BigInteger.ONE, rng.getRandomBigInteger(seed, new BigInteger(i + ""), BigInteger.ZERO, BigInteger.ONE));
        }
    }

    @Test
    void GenerateRandomBigIntegersWithDifferentPrecision() {
        PseudoRandomNumberGenerator rng = new PseudoRandomNumberGenerator();
        BigInteger seed = new BigInteger("7");
        //Precision 1
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN, 1));
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN, 1));
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN, 1));
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, new BigInteger("100"), 1));
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, new BigInteger("100"), 1));
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, new BigInteger("100"), 1));
        //Precision 2
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN, 2));
        Assert.assertEquals(new BigInteger("6"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN, 2));
        Assert.assertEquals(new BigInteger("2"), rng.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN, 2));
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, new BigInteger("100"), 2));
        Assert.assertEquals(new BigInteger("60"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, new BigInteger("100"), 2));
        Assert.assertEquals(new BigInteger("20"), rng.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, new BigInteger("100"), 2));
        //Precision 3
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN, 3));
        Assert.assertEquals(new BigInteger("6"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN, 3));
        Assert.assertEquals(new BigInteger("3"), rng.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN, 3));
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, new BigInteger("100"), 3));
        Assert.assertEquals(new BigInteger("65"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, new BigInteger("100"), 3));
        Assert.assertEquals(new BigInteger("30"), rng.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, new BigInteger("100"), 3));
        //Precision 4
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN, 4));
        Assert.assertEquals(new BigInteger("6"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN, 4));
        Assert.assertEquals(new BigInteger("2"), rng.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN, 4));
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, new BigInteger("100"), 4));
        Assert.assertEquals(new BigInteger("64"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, new BigInteger("100"), 4));
        Assert.assertEquals(new BigInteger("29"), rng.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, new BigInteger("100"), 4));
        //Precision 5 (Ab hier bei den Beispielen keine Veränderungen mehr durch Präzision)
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN, 5));
        Assert.assertEquals(new BigInteger("6"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN, 5));
        Assert.assertEquals(new BigInteger("2"), rng.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN, 5));
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, new BigInteger("100"), 5));
        Assert.assertEquals(new BigInteger("64"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, new BigInteger("100"), 5));
        Assert.assertEquals(new BigInteger("29"), rng.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, new BigInteger("100"), 5));
        //Precision 6
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN, 6));
        Assert.assertEquals(new BigInteger("6"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN, 6));
        Assert.assertEquals(new BigInteger("2"), rng.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN, 6));
        Assert.assertEquals(new BigInteger("0"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, new BigInteger("100"), 6));
        Assert.assertEquals(new BigInteger("64"), rng.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, new BigInteger("100"), 6));
        Assert.assertEquals(new BigInteger("29"), rng.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, new BigInteger("100"), 6));
    }
}
