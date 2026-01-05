package test.math;

import main.math.FastExponentiation;
import main.math.PseudoRandomNumberGenerator;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class FastExponentiationTest {

    @Test
    void testSquareAndMultiply() {
        FastExponentiation fastExponentiation = new FastExponentiation();
        BigInteger base = new BigInteger("2");
        BigInteger exponent = new BigInteger("65");

        assertEquals(
                base.pow(exponent.intValue()),
                fastExponentiation.squareAndMultiply(base, exponent)
        );
    }

    @Test
    void testSquareAndMultiplyWithRandomValues() {
        FastExponentiation fastExponentiation = new FastExponentiation();
        PseudoRandomNumberGenerator generator = new PseudoRandomNumberGenerator();
        BigInteger seed = new BigInteger("7");
        BigInteger min = new BigInteger("0");
        BigInteger max = new BigInteger("2").pow(16);

        for (int i = 0; i < 100; i++) {
            BigInteger base = generator.getRandomBigInteger(seed, new BigInteger(i + ""), min, max);
            BigInteger exponent = generator.getRandomBigInteger(seed, new BigInteger(i + ""), min, max);

            assertEquals(
                    base.pow(exponent.intValue()),
                    fastExponentiation.squareAndMultiply(base, exponent)
            );
        }
    }

    @Test
    void tesSquareAndMultiplyAndMod() {
        FastExponentiation fastExponentiation = new FastExponentiation();
        BigInteger base = new BigInteger("2");
        BigInteger exponent = new BigInteger("65");
        BigInteger modulus = new BigInteger("42069");

        assertEquals(
                base.modPow(exponent, modulus),
                fastExponentiation.squareAndMultiplyAndMod(base, exponent, modulus)
        );
    }

    @Test
    void testSquareAndMultiplyAndModWithRandomValues() {
        FastExponentiation fastExponentiation = new FastExponentiation();
        PseudoRandomNumberGenerator generator = new PseudoRandomNumberGenerator();
        BigInteger seed = new BigInteger("7");
        BigInteger min = new BigInteger("0");
        BigInteger max = new BigInteger("2").pow(16);
        BigInteger modulus = new BigInteger("42069");

        for (int i = 0; i < 100; i++) {
            BigInteger base = generator.getRandomBigInteger(seed, new BigInteger(i + ""), min, max);
            BigInteger exponent = generator.getRandomBigInteger(seed, new BigInteger(i + ""), min, max);

            assertEquals(
                    base.modPow(exponent, modulus),
                    fastExponentiation.squareAndMultiplyAndMod(base, exponent, modulus)
            );
        }
    }
}
