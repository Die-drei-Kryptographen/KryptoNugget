package test.math;

import main.math.BigDecimalVector;
import main.math.BigIntegerVector;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BigDecimalVectorTest {

    @Test
    public void ensureEqualsWorksAsExpected() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.TWO});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.TWO});
        BigDecimalVector v2 = new BigDecimalVector(new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ONE});
        BigDecimalVector v3 = new BigDecimalVector(new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.ONE});

        // Datentypen ungleich: BigDecimalVector vs BigDecimal[] -> false
        Assertions.assertFalse(v0.equals(new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.TWO}));
        Assertions.assertFalse(v0.equals(v2));
        Assertions.assertTrue(v0.equals(v1));
        Assertions.assertFalse(v0.equals(v3));
    }

    @Test
    public void ensureAllConstructorsWork() {
        List<BigDecimal> vecList = new ArrayList<>();
        vecList.add(BigDecimal.ONE);
        vecList.add(BigDecimal.ZERO);
        vecList.add(BigDecimal.ONE);
        BigDecimal[] vecArray = new BigDecimal[]{BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ONE};
        BigDecimalVector v0 = new BigDecimalVector(vecList);
        BigDecimalVector v1 = new BigDecimalVector(vecArray);
        BigDecimalVector v2 = new BigDecimalVector(3);

        Assertions.assertEquals(v0, v1);
        Assertions.assertEquals(Arrays.toString(v0.getContent()), Arrays.toString(v1.getContent()));
        Assertions.assertEquals("{0, 0, 0}", v2.toString());
    }

    @Test
    public void ensureConversionToBigIntegerVectorWorks() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("0"), new BigDecimal("1"), new BigDecimal("1")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1.2"), new BigDecimal("3.4"), new BigDecimal("5.6")});

        Assertions.assertEquals("{0, 1, 1}", v0.toString());
        BigIntegerVector intVector = v0.toBigIntegerVector();
        Assertions.assertEquals(v0.toString(), intVector.toString());

        Assertions.assertEquals("{1.2, 3.4, 5.6}", v1.toString());
        intVector = v1.toBigIntegerVector();
        Assertions.assertNotEquals(v1.toString(), intVector.toString());
        Assertions.assertEquals("{1, 3, 5}", intVector.toString());
    }

    @Test
    public void ensureNormIsCorrect() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("0"), new BigDecimal("3"), new BigDecimal("4")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("0"), new BigDecimal("0"), new BigDecimal("1")});

        Assertions.assertEquals(new BigDecimal("5"), v0.norm());
        Assertions.assertEquals(new BigDecimal("1"), v1.norm());
    }

    @Test
    public void ensureCounterVectorIsCorrect() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("0"), new BigDecimal("3"), new BigDecimal("4")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("0"), new BigDecimal("-3"), new BigDecimal("-4")});

        Assertions.assertEquals(v1, v0.getCounter());
        Assertions.assertEquals(v0, v1.getCounter());
        Assertions.assertEquals(v0, v0.getCounter().getCounter());
    }

    @Test
    public void testAddition() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("2"), new BigDecimal("4"), new BigDecimal("6")});
        BigDecimalVector v2 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("3"), new BigDecimal("6"), new BigDecimal("9")});
        BigDecimalVector v3 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("4"), new BigDecimal("6")});

        Assertions.assertEquals(new BigDecimalVector(3), v0.add(v0.getCounter()));
        Assertions.assertEquals(v1, v0.add(v0));
        Assertions.assertEquals(v2, v0.add(v1));
        Assertions.assertEquals(v2, v1.add(v0));
        Assertions.assertThrows(ArithmeticException.class, () -> v0.add(v3));
        try {
            v0.add(v3);
        } catch(ArithmeticException e) {
            Assertions.assertEquals("Vector size mismatch: 3 != 2", e.getMessage());
        }
    }

    @Test
    public void testSubtraction() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")});

        Assertions.assertEquals(new BigDecimalVector(3), v0.subtract(v0));
        Assertions.assertEquals(v0.getCounter(), (new BigDecimalVector(3)).subtract(v0));
    }

    @Test
    public void testMultiplication() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("3"), new BigDecimal("6"), new BigDecimal("9")});

        Assertions.assertEquals(new BigDecimalVector(3), v0.scale(BigDecimal.ZERO));
        Assertions.assertEquals(v1, v0.scale(new BigDecimal("3")));
    }

    @Test
    public void ensureDotProductIsCommutative() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("3"), new BigDecimal("4"), new BigDecimal("5")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("0"), new BigDecimal("1"), new BigDecimal("1")});

        Assertions.assertEquals(v0.dotProduct(v1), v1.dotProduct(v0));
    }

    @Test
    public void ensureDotProductOfOrthogonalVectorsIsZero() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("0"), new BigDecimal("0"), new BigDecimal("1")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("0"), new BigDecimal("1"), new BigDecimal("0")});
        BigDecimalVector v2 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1"), new BigDecimal("0"), new BigDecimal("0")});

        Assertions.assertEquals(BigDecimal.ZERO, v0.dotProduct(v1));
        Assertions.assertEquals(BigDecimal.ZERO, v0.dotProduct(v2));
        Assertions.assertEquals(BigDecimal.ZERO, v1.dotProduct(v2));
    }

    @Test
    public void ensureDotProductOfVectorsWithMismatchingSizeThrowsException() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("4"), new BigDecimal("6")});

        Assertions.assertThrows(ArithmeticException.class, () -> v0.add(v1));
        try {
            v0.dotProduct(v1);
        } catch(ArithmeticException e) {
            Assertions.assertEquals("Vector size mismatch: 3 != 2", e.getMessage());
        }
    }

    @Test
    public void ensureCrossProductIsNotCommutative() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("2"), new BigDecimal("1"), new BigDecimal("3")});
        BigDecimalVector v2 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("3"), new BigDecimal("1"), new BigDecimal("2")});

        Assertions.assertNotEquals(v0.crossProduct(v1), v1.crossProduct(v0));
        Assertions.assertNotEquals(v0.crossProduct(v2), v2.crossProduct(v0));
        Assertions.assertNotEquals(v1.crossProduct(v2), v2.crossProduct(v1));
    }

    @Test
    public void ensureCrossProductThrowsException() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("4"), new BigDecimal("6")});
        BigDecimalVector v2 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("5"), new BigDecimal("6")});

        Assertions.assertThrows(ArithmeticException.class, () -> v0.crossProduct(v1));
        Assertions.assertThrows(ArithmeticException.class, () -> v1.crossProduct(v2));
        try {
            v0.crossProduct(v1);
        } catch(ArithmeticException e) {
            Assertions.assertEquals("At least one of the vectors has a size != 3", e.getMessage());
        }
        try {
            v1.crossProduct(v2);
        } catch(ArithmeticException e) {
            Assertions.assertEquals("At least one of the vectors has a size != 3", e.getMessage());
        }
    }

    @Test
    public void ensureCrossProductWorks() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("0"), new BigDecimal("0"), new BigDecimal("1")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("0"), new BigDecimal("1"), new BigDecimal("0")});
        BigDecimalVector v2 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1"), new BigDecimal("0"), new BigDecimal("0")});
        BigDecimalVector v3 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("-1"), new BigDecimal("0"), new BigDecimal("0")});

        Assertions.assertEquals(v2, v1.crossProduct(v0));
        Assertions.assertEquals(v3, v0.crossProduct(v1));
    }

    /**
     * Semi commutative (self invented) means that the two results are opposite vectors
     * i.e. (1, 2, 3) x (3, 2, 1) = -[(3, 2, 1) x (1, 2, 3)]
     */
    @Test
    public void ensureCrossProductIsSemiCommutative() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("2"), new BigDecimal("1"), new BigDecimal("3")});
        BigDecimalVector v2 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("3"), new BigDecimal("1"), new BigDecimal("2")});

        Assertions.assertEquals(v0.crossProduct(v1).getCounter(), v1.crossProduct(v0));
        Assertions.assertEquals(v0.crossProduct(v2).getCounter(), v2.crossProduct(v0));
        Assertions.assertEquals(v1.crossProduct(v2).getCounter(), v2.crossProduct(v1));
    }

    @Test
    public void ensureNormalizeWorks() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1.7"), new BigDecimal("2.3")});

        v0 = v0.normalize();
        BigDecimal diff = v0.norm().subtract(BigDecimal.ONE);
        BigDecimal upperBound = new BigDecimal("0.000000001");
        Assertions.assertTrue(diff.compareTo(upperBound) <= 0);
    }

    @Test
    public void ensureRoundWorksAsIntended() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1.718953681"), new BigDecimal("2.3187256185")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1.7"), new BigDecimal("2.3")});
        BigDecimalVector v2 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("12.49"), new BigDecimal("12.50")});
        BigDecimalVector v3 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("12"), new BigDecimal("13")});

        v0.round(2); // Zwei stellen: einer und zehntel
        v2.round(2);

        Assertions.assertEquals(v1, v0);
        Assertions.assertEquals(v3, v2);
    }

    @Test
    public void ensureRoundToIntegersWorksAsIntended() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1.718953681"), new BigDecimal("2.3187256185")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("2"), new BigDecimal("2")});
        BigDecimalVector v2 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("12.49"), new BigDecimal("12.50")});
        BigDecimalVector v3 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("12"), new BigDecimal("13")});
        BigDecimalVector v4 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("0.2"), new BigDecimal("0.9")});
        BigDecimalVector v5 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("0"), new BigDecimal("1")});

        v0.roundToIntegers();
        v2.roundToIntegers();
        v4.roundToIntegers();

        Assertions.assertEquals(v1, v0);
        Assertions.assertEquals(v3, v2);
        Assertions.assertEquals(v5, v4);
    }

    /**
     * Testet direkt beide createRandoms
     */
    @Test
    public void ensureCreateRandomFillsVectorWithValues() {
        BigDecimalVector v0 = BigDecimalVector.createRandom(3, BigInteger.ONE, BigInteger.TEN);
        BigDecimalVector v1 = BigDecimalVector.createRandom(3, BigDecimal.ONE, BigDecimal.TEN);

        for(int i = 0; i < 3; i++) {
            Assertions.assertNotEquals(BigDecimal.ZERO, v0.get(i));
            Assertions.assertNotEquals(BigDecimal.ZERO, v1.get(i));
            int finalI = i;
            Assertions.assertThrows(ArithmeticException.class, () -> v1.get(finalI).toBigIntegerExact());
        }
    }

    @Test
    public void ensureGetContentReturnsClone() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{BigDecimal.ONE, BigDecimal.TWO});

        BigDecimal[] copy = v0.getContent();
        // Mutate the returned array
        copy[0] = BigDecimal.ZERO;

        // Original vector must not change (clone semantics)
        Assertions.assertEquals(BigDecimal.ONE, v0.get(0));
    }

    @Test
    public void ensureSetAndGetWork() {
        BigDecimalVector v0 = new BigDecimalVector(2);
        Assertions.assertEquals(BigDecimal.ZERO, v0.get(0));
        Assertions.assertEquals(BigDecimal.ZERO, v0.get(1));

        v0.set(0, new BigDecimal("1.5"));
        v0.set(1, new BigDecimal("-2.25"));

        Assertions.assertEquals(new BigDecimal("1.5"), v0.get(0));
        Assertions.assertEquals(new BigDecimal("-2.25"), v0.get(1));
    }

    @Test
    public void ensureRoundNoArgDelegatesToDefaultPrecision() {
        // round() should behave like round(Constants.ROUND_PRECISION) and return this
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{
                new BigDecimal("1.718953681"), new BigDecimal("2.3187256185")
        });

        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{
                new BigDecimal("1.718953681"), new BigDecimal("2.3187256185")
        });

        // round() returns this (same instance)
        BigDecimalVector returned = v0.round();
        Assertions.assertSame(v0, returned);

        // Compare with explicit round(n)
        v1.round(main.Constants.ROUND_PRECISION);
        Assertions.assertEquals(v1, v0);
    }

    @Test
    public void ensureRoundToIntegersHandlesNegativeSmallValues() {
        // Covers the abs(x) < 1 branch + negative handling path
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{
                new BigDecimal("-0.2"), new BigDecimal("-0.9")
        });

        BigDecimalVector expected = new BigDecimalVector(new BigDecimal[]{
                BigDecimal.ZERO, new BigDecimal("-1")
        });

        v0.roundToIntegers();
        Assertions.assertEquals(expected, v0);
    }

}
