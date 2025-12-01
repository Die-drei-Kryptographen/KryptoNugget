package test.math;

import main.math.BigDecimalVector;
import main.math.BigIntegerVector;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

public class BigDecimalVectorTest {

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
            v0.add(v1);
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

    
}
