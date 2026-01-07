package test.krypto;

import main.krypto.MillerRabinTest;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class MillerRabinTestTest {

    @Test
    public void testMillerRabinForLowValues() {
        Assertions.assertEquals(true, MillerRabinTest.executeMillerRabin(new BigInteger("3"), 40));
        Assertions.assertEquals(true, MillerRabinTest.executeMillerRabin(new BigInteger("5"), 40));
        Assertions.assertEquals(true, MillerRabinTest.executeMillerRabin(new BigInteger("7"), 40));
        Assertions.assertEquals(false, MillerRabinTest.executeMillerRabin(new BigInteger("9"), 40));
        Assertions.assertEquals(true, MillerRabinTest.executeMillerRabin(new BigInteger("11"), 40));
        Assertions.assertEquals(true, MillerRabinTest.executeMillerRabin(new BigInteger("13"), 40));
        Assertions.assertEquals(false, MillerRabinTest.executeMillerRabin(new BigInteger("15"), 40));
        Assertions.assertEquals(true, MillerRabinTest.executeMillerRabin(new BigInteger("17"), 40));
        Assertions.assertEquals(true, MillerRabinTest.executeMillerRabin(new BigInteger("19"), 40));
        Assertions.assertEquals(false, MillerRabinTest.executeMillerRabin(new BigInteger("21"), 40));
        Assertions.assertEquals(true, MillerRabinTest.executeMillerRabin(new BigInteger("23"), 40));
        Assertions.assertEquals(false, MillerRabinTest.executeMillerRabin(new BigInteger("25"), 40));
        Assertions.assertEquals(false, MillerRabinTest.executeMillerRabin(new BigInteger("27"), 40));
        Assertions.assertEquals(true, MillerRabinTest.executeMillerRabin(new BigInteger("29"), 40));
    }

    @Test
    public void testMillerRabinForHighValues() {
        Assertions.assertEquals(false, MillerRabinTest.executeMillerRabin(new BigInteger("77"), 40));
        Assertions.assertEquals(false, MillerRabinTest.executeMillerRabin(new BigInteger("42069"), 40));
        Assertions.assertEquals(false, MillerRabinTest.executeMillerRabin(new BigInteger("65535"), 40));
        Assertions.assertEquals(false, MillerRabinTest.executeMillerRabin(new BigInteger("3333"), 40));
        Assertions.assertEquals(true, MillerRabinTest.executeMillerRabin(
                new BigInteger("2").pow(148).add(BigInteger.ONE).divide(new BigInteger("17")),
                40
        ));
    }

    @Test
    public void ensureLargestPowerOfTwoReturnsZeroIfOneOrZero() {
        Assertions.assertEquals(BigInteger.ZERO, MillerRabinTest.getLargestPowerOfTwo(BigInteger.ZERO));
        Assertions.assertEquals(BigInteger.ZERO, MillerRabinTest.getLargestPowerOfTwo(BigInteger.ONE));
    }
}
