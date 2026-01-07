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

public class BigIntegerVectorTest {

    @Test
    public void ensureEqualsWorksAsExpected() {
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{BigInteger.ZERO, BigInteger.ONE, BigInteger.TWO});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{BigInteger.ZERO, BigInteger.ONE, BigInteger.TWO});
        BigIntegerVector v2 = new BigIntegerVector(new BigInteger[]{BigInteger.ZERO, BigInteger.ONE});
        BigIntegerVector v3 = new BigIntegerVector(new BigInteger[]{BigInteger.ZERO, BigInteger.ONE, BigInteger.ONE});

        // Datentypen ungleich: BigIntegerVector vs BigInteger[] -> false
        Assertions.assertFalse(v0.equals(new BigInteger[]{BigInteger.ZERO, BigInteger.ONE, BigInteger.TWO}));
        Assertions.assertFalse(v0.equals(v2));
        Assertions.assertTrue(v0.equals(v1));
        Assertions.assertFalse(v0.equals(v3));
    }

    @Test
    public void ensureAllConstructorsWork() {
        List<BigInteger> vecList = new ArrayList<>();
        vecList.add(BigInteger.ONE);
        vecList.add(BigInteger.ZERO);
        vecList.add(BigInteger.ONE);
        BigInteger[] vecArray = new BigInteger[]{BigInteger.ONE, BigInteger.ZERO, BigInteger.ONE};
        BigIntegerVector v0 = new BigIntegerVector(vecList);
        BigIntegerVector v1 = new BigIntegerVector(vecArray);
        BigIntegerVector v2 = new BigIntegerVector(3);

        Assertions.assertEquals(v0, v1);
        Assertions.assertEquals(Arrays.toString(v0.getContent()), Arrays.toString(v1.getContent()));
        Assertions.assertEquals("{0, 0, 0}", v2.toString());
    }

    @Test
    public void ensureConversionToBigDecimalVectorWorks() {
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{new BigInteger("0"), new BigInteger("1"), new BigInteger("1")});

        Assertions.assertEquals("{0, 1, 1}", v0.toString());
        BigDecimalVector decimalVector = v0.toBigDecimalVector();
        Assertions.assertEquals(v0.toString(), decimalVector.toString());
    }

    @Test
    public void ensureNormIsCorrect() {
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{new BigInteger("0"), new BigInteger("3"), new BigInteger("4")});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{new BigInteger("0"), new BigInteger("0"), new BigInteger("1")});

        Assertions.assertEquals(new BigDecimal("5"), v0.norm());
        Assertions.assertEquals(new BigDecimal("1"), v1.norm());
    }

    @Test
    public void ensureCounterVectorIsCorrect() {
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{new BigInteger("0"), new BigInteger("3"), new BigInteger("4")});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{new BigInteger("0"), new BigInteger("-3"), new BigInteger("-4")});

        Assertions.assertEquals(v1, v0.getCounter());
        Assertions.assertEquals(v0, v1.getCounter());
        Assertions.assertEquals(v0, v0.getCounter().getCounter());
    }

    @Test
    public void testAddition() {
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{new BigInteger("1"), new BigInteger("2"), new BigInteger("3")});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{new BigInteger("2"), new BigInteger("4"), new BigInteger("6")});
        BigIntegerVector v2 = new BigIntegerVector(new BigInteger[]{new BigInteger("3"), new BigInteger("6"), new BigInteger("9")});
        BigIntegerVector v3 = new BigIntegerVector(new BigInteger[]{new BigInteger("4"), new BigInteger("6")});

        Assertions.assertEquals(new BigIntegerVector(3), v0.add(v0.getCounter()));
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
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{new BigInteger("1"), new BigInteger("2"), new BigInteger("3")});

        Assertions.assertEquals(new BigIntegerVector(3), v0.subtract(v0));
        Assertions.assertEquals(v0.getCounter(), (new BigIntegerVector(3)).subtract(v0));
    }

    @Test
    public void testMultiplication() {
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{new BigInteger("1"), new BigInteger("2"), new BigInteger("3")});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{new BigInteger("3"), new BigInteger("6"), new BigInteger("9")});

        Assertions.assertEquals(new BigIntegerVector(3), v0.scale(BigInteger.ZERO));
        Assertions.assertEquals(v1, v0.scale(new BigInteger("3")));
    }

    @Test
    public void ensureDotProductIsCommutative() {
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{new BigInteger("3"), new BigInteger("4"), new BigInteger("5")});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{new BigInteger("0"), new BigInteger("1"), new BigInteger("1")});

        Assertions.assertEquals(v0.dotProduct(v1), v1.dotProduct(v0));
    }

    @Test
    public void ensureDotProductOfOrthogonalVectorsIsZero() {
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{new BigInteger("0"), new BigInteger("0"), new BigInteger("1")});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{new BigInteger("0"), new BigInteger("1"), new BigInteger("0")});
        BigIntegerVector v2 = new BigIntegerVector(new BigInteger[]{new BigInteger("1"), new BigInteger("0"), new BigInteger("0")});

        Assertions.assertEquals(BigInteger.ZERO, v0.dotProduct(v1));
        Assertions.assertEquals(BigInteger.ZERO, v0.dotProduct(v2));
        Assertions.assertEquals(BigInteger.ZERO, v1.dotProduct(v2));
    }

    @Test
    public void ensureDotProductOfVectorsWithMismatchingSizeThrowsException() {
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{new BigInteger("1"), new BigInteger("2"), new BigInteger("3")});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{new BigInteger("4"), new BigInteger("6")});

        Assertions.assertThrows(ArithmeticException.class, () -> v0.dotProduct(v1));
        try {
            v0.dotProduct(v1);
        } catch(ArithmeticException e) {
            Assertions.assertEquals("Vector size mismatch: 3 != 2", e.getMessage());
        }
    }

    @Test
    public void ensureCrossProductIsNotCommutative() {
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{new BigInteger("1"), new BigInteger("2"), new BigInteger("3")});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{new BigInteger("2"), new BigInteger("1"), new BigInteger("3")});
        BigIntegerVector v2 = new BigIntegerVector(new BigInteger[]{new BigInteger("3"), new BigInteger("1"), new BigInteger("2")});

        Assertions.assertNotEquals(v0.crossProduct(v1), v1.crossProduct(v0));
        Assertions.assertNotEquals(v0.crossProduct(v2), v2.crossProduct(v0));
        Assertions.assertNotEquals(v1.crossProduct(v2), v2.crossProduct(v1));
    }

    @Test
    public void ensureCrossProductThrowsException() {
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{new BigInteger("1"), new BigInteger("2"), new BigInteger("3")});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{new BigInteger("4"), new BigInteger("6")});
        BigIntegerVector v2 = new BigIntegerVector(new BigInteger[]{new BigInteger("5"), new BigInteger("6")});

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
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{new BigInteger("0"), new BigInteger("0"), new BigInteger("1")});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{new BigInteger("0"), new BigInteger("1"), new BigInteger("0")});
        BigIntegerVector v2 = new BigIntegerVector(new BigInteger[]{new BigInteger("1"), new BigInteger("0"), new BigInteger("0")});
        BigIntegerVector v3 = new BigIntegerVector(new BigInteger[]{new BigInteger("-1"), new BigInteger("0"), new BigInteger("0")});

        Assertions.assertEquals(v2, v1.crossProduct(v0));
        Assertions.assertEquals(v3, v0.crossProduct(v1));
    }

    /**
     * Semi commutative (self invented) means that the two results are opposite vectors
     * i.e. (1, 2, 3) x (3, 2, 1) = -[(3, 2, 1) x (1, 2, 3)]
     */
    @Test
    public void ensureCrossProductIsSemiCommutative() {
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{new BigInteger("1"), new BigInteger("2"), new BigInteger("3")});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{new BigInteger("2"), new BigInteger("1"), new BigInteger("3")});
        BigIntegerVector v2 = new BigIntegerVector(new BigInteger[]{new BigInteger("3"), new BigInteger("1"), new BigInteger("2")});

        Assertions.assertEquals(v0.crossProduct(v1).getCounter(), v1.crossProduct(v0));
        Assertions.assertEquals(v0.crossProduct(v2).getCounter(), v2.crossProduct(v0));
        Assertions.assertEquals(v1.crossProduct(v2).getCounter(), v2.crossProduct(v1));
    }
}
