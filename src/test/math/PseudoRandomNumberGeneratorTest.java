package test.math;

import main.RandomnessManager;
import main.math.PseudoRandomNumberGenerator;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;

public class PseudoRandomNumberGeneratorTest {

    @Test
    void GenerateRandomNumbersWithDifferentRanges() {
        //Range 0..10
        Assertions.assertEquals(0, PseudoRandomNumberGenerator.getRandomNumber(7, 0, 0, 10));
        Assertions.assertEquals(6, PseudoRandomNumberGenerator.getRandomNumber(7, 1, 0, 10));
        Assertions.assertEquals(2, PseudoRandomNumberGenerator.getRandomNumber(7, 2, 0, 10));
        //Range 0..100
        Assertions.assertEquals(0, PseudoRandomNumberGenerator.getRandomNumber(7, 0, 0, 100));
        Assertions.assertEquals(64, PseudoRandomNumberGenerator.getRandomNumber(7, 1, 0, 100));
        Assertions.assertEquals(29, PseudoRandomNumberGenerator.getRandomNumber(7, 2, 0, 100));
        //Range 10..20
        Assertions.assertEquals(10, PseudoRandomNumberGenerator.getRandomNumber(7, 0, 10, 20));
        Assertions.assertEquals(16, PseudoRandomNumberGenerator.getRandomNumber(7, 1, 10, 20));
        Assertions.assertEquals(12, PseudoRandomNumberGenerator.getRandomNumber(7, 2, 10, 20));
        // Testen ob Obergrenze exklusiv
        for(int i = 0; i < 1000000; i++) {
            Assertions.assertNotEquals(10, PseudoRandomNumberGenerator.getRandomNumber(7, i, 0, 10));
        }
    }

    @Test
    void GenerateRandomBigIntegersWithKnownValuesInDifferentRanges() {
        PseudoRandomNumberGenerator.currentprecision = 10;
        BigInteger seed = new BigInteger("7");
        BigInteger TWENTY = new BigInteger("20");
        BigInteger HUNDRED = new BigInteger("100");
        //Range 0..10
        Assertions.assertEquals(BigInteger.ZERO, PseudoRandomNumberGenerator.getRandomBigInteger(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN));
        Assertions.assertEquals(new BigInteger("6"), PseudoRandomNumberGenerator.getRandomBigInteger(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN));
        Assertions.assertEquals(new BigInteger("2"), PseudoRandomNumberGenerator.getRandomBigInteger(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN));
        //Range 0..100
        Assertions.assertEquals(BigInteger.ZERO, PseudoRandomNumberGenerator.getRandomBigInteger(seed, BigInteger.ZERO, BigInteger.ZERO, HUNDRED));
        Assertions.assertEquals(new BigInteger("64"), PseudoRandomNumberGenerator.getRandomBigInteger(seed, BigInteger.ONE, BigInteger.ZERO, HUNDRED));
        Assertions.assertEquals(new BigInteger("29"), PseudoRandomNumberGenerator.getRandomBigInteger(seed, BigInteger.TWO, BigInteger.ZERO, HUNDRED));
        //Range 10..20
        Assertions.assertEquals(BigInteger.TEN, PseudoRandomNumberGenerator.getRandomBigInteger(seed, BigInteger.ZERO, BigInteger.TEN, TWENTY));
        Assertions.assertEquals(new BigInteger("16"), PseudoRandomNumberGenerator.getRandomBigInteger(seed, BigInteger.ONE, BigInteger.TEN, TWENTY));
        Assertions.assertEquals(new BigInteger("12"), PseudoRandomNumberGenerator.getRandomBigInteger(seed, BigInteger.TWO, BigInteger.TEN, TWENTY));
        // Testen ob Obergrenze exklusiv
        for(int i = 0; i < 1000; i++) {
            Assertions.assertNotEquals(BigInteger.ONE, PseudoRandomNumberGenerator.getRandomBigInteger(seed, new BigInteger(i + ""), BigInteger.ZERO, BigInteger.ONE));
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    void GenerateRandomBigIntegersWithDifferentPrecision() {
        BigInteger seed = new BigInteger("7");
        //Precision 1
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN, 1));
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN, 1));
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN, 1));
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, new BigInteger("100"), 1));
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, new BigInteger("100"), 1));
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, new BigInteger("100"), 1));
        //Precision 2
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN, 2));
        Assertions.assertEquals(new BigInteger("6"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN, 2));
        Assertions.assertEquals(new BigInteger("2"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN, 2));
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, new BigInteger("100"), 2));
        Assertions.assertEquals(new BigInteger("60"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, new BigInteger("100"), 2));
        Assertions.assertEquals(new BigInteger("20"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, new BigInteger("100"), 2));
        //Precision 3
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN, 3));
        Assertions.assertEquals(new BigInteger("6"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN, 3));
        Assertions.assertEquals(new BigInteger("3"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN, 3));
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, new BigInteger("100"), 3));
        Assertions.assertEquals(new BigInteger("65"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, new BigInteger("100"), 3));
        Assertions.assertEquals(new BigInteger("30"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, new BigInteger("100"), 3));
        //Precision 4
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN, 4));
        Assertions.assertEquals(new BigInteger("6"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN, 4));
        Assertions.assertEquals(new BigInteger("2"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN, 4));
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, new BigInteger("100"), 4));
        Assertions.assertEquals(new BigInteger("64"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, new BigInteger("100"), 4));
        Assertions.assertEquals(new BigInteger("29"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, new BigInteger("100"), 4));
        //Precision 5 (Ab hier bei den Beispielen keine Veränderungen mehr durch Präzision)
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN, 5));
        Assertions.assertEquals(new BigInteger("6"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN, 5));
        Assertions.assertEquals(new BigInteger("2"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN, 5));
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, new BigInteger("100"), 5));
        Assertions.assertEquals(new BigInteger("64"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, new BigInteger("100"), 5));
        Assertions.assertEquals(new BigInteger("29"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, new BigInteger("100"), 5));
        //Precision 6
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN, 6));
        Assertions.assertEquals(new BigInteger("6"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, BigInteger.TEN, 6));
        Assertions.assertEquals(new BigInteger("2"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, BigInteger.TEN, 6));
        Assertions.assertEquals(new BigInteger("0"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ZERO, BigInteger.ZERO, new BigInteger("100"), 6));
        Assertions.assertEquals(new BigInteger("64"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.ONE, BigInteger.ZERO, new BigInteger("100"), 6));
        Assertions.assertEquals(new BigInteger("29"), PseudoRandomNumberGenerator.getRandomBigIntegerPrecision(seed, BigInteger.TWO, BigInteger.ZERO, new BigInteger("100"), 6));
    }

    @Test
    public void ensureAllThreeBitNumbersWillOccur() {
        boolean four = false, five = false, six = false, seven = false;
        for(int i = 0; i < 1000; i++) {
            BigInteger random = RandomnessManager.getRandomNumber(new BigInteger("69"), 3);
            if(random.compareTo(new BigInteger("4")) == 0) four = true;
            else if(random.compareTo(new BigInteger("5")) == 0) five = true;
            else if(random.compareTo(new BigInteger("6")) == 0) six = true;
            else if(random.compareTo(new BigInteger("7")) == 0) seven = true;
            if(random.compareTo(new BigInteger("4")) < 0) Assertions.fail();
        }
        Assertions.assertTrue(four);
        Assertions.assertTrue(five);
        Assertions.assertTrue(six);
        Assertions.assertTrue(seven);
    }

    @Test
    public void ensureBigDecimalGenerationWorks() {
        BigDecimal b0 = RandomnessManager.getRandomNumber(BigDecimal.ZERO, new BigDecimal("1000"));

        Assertions.assertThrows(ArithmeticException.class, b0::toBigIntegerExact);
    }

    @Test
    public void ensureResetCentralCounterWorks() {
        RandomnessManager.resetCentralCounter();

        BigInteger r0 = RandomnessManager.getRandomNumber(BigInteger.ZERO, BigInteger.TEN);
        RandomnessManager.resetCentralCounter();
        BigInteger r1 = RandomnessManager.getRandomNumber(BigInteger.ZERO, BigInteger.TEN);

        Assertions.assertEquals(0, r0.compareTo(r1));
    }

    @Test
    public void ensureInvalidSeedsThrowException() {
        try {
            RandomnessManager.getRandomNumber(new BigInteger("4"), BigInteger.ZERO, BigInteger.TEN);
            Assertions.fail();
        } catch(IllegalArgumentException e) {}
        try {
            RandomnessManager.getRandomNumber(new BigInteger("4"), 4);
            Assertions.fail();
        } catch(IllegalArgumentException e) {}
        try {
            RandomnessManager.getRandomNumber(new BigInteger("5"), BigInteger.ZERO, BigInteger.TEN);
            RandomnessManager.getRandomNumber(new BigInteger("5"), 4);
        } catch(IllegalArgumentException e) {
            Assertions.fail();
        }
    }
}
