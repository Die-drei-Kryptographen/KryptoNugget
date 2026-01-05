package test.math;

import main.math.ExtendedEuclideanAlgorithm;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

public class ExtendedEuclideanAlgorithmTest {
    /*
     * HINWEIS:
     * Beim Testen mit BigInteger immer die Methoden wie multiply(), add(),
     * BigInteger.valueOf(zahl), BigInteger.ONE, etc. verwenden —
     * direkte Operatoren wie *, + funktionieren bei BigInteger nicht!
     */

    @Test
    void testStandardGcdComputation() {
        // Testfall: Berechne ggT(30, 20) und prüfe Bézout-Gleichung
        ExtendedEuclideanAlgorithm.Result result =
                ExtendedEuclideanAlgorithm.compute(BigInteger.valueOf(30), BigInteger.valueOf(20));

        assertEquals(BigInteger.TEN, result.gcd, "Der ggT von 30 und 20 sollte 10 sein");

        BigInteger axPlusBy = BigInteger.valueOf(30).multiply(result.x)
                .add(BigInteger.valueOf(20).multiply(result.y));

        assertEquals(BigInteger.TEN, axPlusBy, "Die Bézout-Gleichung ist nicht erfüllt");
    }

    @Test
    void testGcdOfZeroAndNonZero() {
        // Testfall: ggT(0, 42) => 42
        ExtendedEuclideanAlgorithm.Result result =
                ExtendedEuclideanAlgorithm.compute(BigInteger.ZERO, BigInteger.valueOf(42));

        assertEquals(BigInteger.valueOf(42), result.gcd, "ggT(0, 42) sollte 42 sein");
        assertEquals(BigInteger.ZERO, result.x);
        assertEquals(BigInteger.ONE, result.y);
    }

    @Test
    void testGcdOfNonZeroAndZero() {
        // Testfall: ggT(42, 0) => 42
        ExtendedEuclideanAlgorithm.Result result =
                ExtendedEuclideanAlgorithm.compute(BigInteger.valueOf(42), BigInteger.ZERO);

        assertEquals(BigInteger.valueOf(42), result.gcd, "ggT(42, 0) sollte 42 sein");
        assertEquals(BigInteger.ONE, result.x);
        assertEquals(BigInteger.ZERO, result.y);
    }

    @Test
    void testGcdOfEqualNumbers() {
        // Testfall: ggT(99, 99) => 99
        ExtendedEuclideanAlgorithm.Result result =
                ExtendedEuclideanAlgorithm.compute(BigInteger.valueOf(99), BigInteger.valueOf(99));

        assertEquals(BigInteger.valueOf(99), result.gcd);
    }

    @Test
    void testGcdOfOneAndPrime() {
        // Testfall: ggT(1, 97) => 1
        ExtendedEuclideanAlgorithm.Result result =
                ExtendedEuclideanAlgorithm.compute(BigInteger.ONE, BigInteger.valueOf(97));

        assertEquals(BigInteger.ONE, result.gcd);
        BigInteger axPlusBy = BigInteger.ONE.multiply(result.x)
                .add(BigInteger.valueOf(97).multiply(result.y));

        assertEquals(BigInteger.ONE, axPlusBy, "Die Bézout-Gleichung ist nicht erfüllt");
    }

    /*
    * Die Bézout-Gleichung ist NICHT eindeutig (auch -x, -y erfüllt sie) -> .abs() beim Vergleichen, für den absoluten Wert, bei diesem Ausnahmefall.
    */
    @Test
    void testNegativeInput() {
        // Testfall: ggT(-30, 20) => 10 (ggT immer positiv)
        ExtendedEuclideanAlgorithm.Result result =
                ExtendedEuclideanAlgorithm.compute(BigInteger.valueOf(-30), BigInteger.valueOf(20));

        assertEquals(BigInteger.TEN, result.gcd);

        BigInteger axPlusBy = BigInteger.valueOf(-30).multiply(result.x)
                .add(BigInteger.valueOf(20).multiply(result.y));

        assertEquals(BigInteger.TEN, axPlusBy.abs(), "Die Bézout-Gleichung ist nicht erfüllt bei negativen Zahlen");
    }

    @Test
    void testGcdWithLargeNumbers() {
        // Testfall: sehr große Zahlen
        BigInteger a = new BigInteger("123456789012345678901234567890");
        BigInteger b = new BigInteger("987654321098765432109876543210");

        ExtendedEuclideanAlgorithm.Result result = ExtendedEuclideanAlgorithm.compute(a, b);

        // Ergebnis muss ggT sein
        BigInteger axPlusBy = a.multiply(result.x).add(b.multiply(result.y));
        assertEquals(result.gcd, axPlusBy, "Bézout-Gleichung ist nicht erfüllt bei großen Zahlen");
    }

    @Test
    void testGcdOfZeroAndZeroShouldThrow() {
        // Optional: wenn du diese Eingabe nicht erlauben willst
        assertThrows(ArithmeticException.class, () -> {
            ExtendedEuclideanAlgorithm.compute(BigInteger.ZERO, BigInteger.ZERO);
        }, "ggT(0, 0) ist undefiniert und sollte eine Exception werfen");
    }

    @Test
    void testModInverseWhenGcdIsOne() {
        // Beispiel: 3^-1 mod 11 = 4, weil 3 * 4 = 12 ≡ 1 (mod 11)
        BigInteger a = BigInteger.valueOf(3);
        BigInteger m = BigInteger.valueOf(11);

        BigInteger inv = ExtendedEuclideanAlgorithm.modInverse(a, m);

        assertNotNull(inv, "Inverse sollte existieren, da ggT(3,11)=1");
        assertEquals(BigInteger.valueOf(4), inv, "3^-1 mod 11 sollte 4 sein");

        // Zusätzlich: Korrektheitseigenschaft prüfen
        assertEquals(BigInteger.ONE, a.multiply(inv).mod(m), "(a * inv) mod m muss 1 sein");
    }

    @Test
    void testModInverseWhenGcdIsNotOne() {
        // Beispiel: ggT(6, 9) = 3 ≠ 1 → kein Inverses
        BigInteger a = BigInteger.valueOf(6);
        BigInteger m = BigInteger.valueOf(9);

        BigInteger inv = ExtendedEuclideanAlgorithm.modInverse(a, m);

        assertNull(inv, "Inverse darf nicht existieren, da ggT(6,9) ≠ 1");
    }

}
