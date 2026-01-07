package test.math;

import main.math.BigDecimalMatrix;
import main.math.BigIntegerMatrix;
import main.math.BigIntegerVector;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class BigIntegerMatrixTest {

    @Test
    public void ensureEqualsWorksAsExpected() {
        BigIntegerMatrix m0 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.TWO}, {BigInteger.ZERO, BigInteger.TWO}});
        BigIntegerMatrix m1 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.TWO, BigInteger.ZERO},
                {BigInteger.ZERO, BigInteger.TWO, BigInteger.ONE},
                {BigInteger.TWO, BigInteger.TWO, BigInteger.TWO}});
        BigIntegerMatrix m2 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.TWO}, {BigInteger.ZERO, BigInteger.TWO}});
        BigIntegerMatrix m3 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.TWO}, {BigInteger.ONE, BigInteger.TWO}});
        BigIntegerMatrix m4 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE}, {BigInteger.TWO}});

        // Datentypen ungleich: BigIntegerVector vs BigInteger[][] -> false
        Assertions.assertFalse(m0.equals(new BigInteger[][]{{BigInteger.ZERO, BigInteger.ONE, BigInteger.TWO}}));
        Assertions.assertFalse(m0.equals(m1)); // Dimension mismatch
        Assertions.assertTrue(m0.equals(m2)); // gleicher inhalt
        BigInteger[][] contentM0 = m0.getContent();
        BigInteger[][] contentM2 = m2.getContent();
        for(int i = 0; i < 2; i++) {
            for(int j = 0; j < 2; j++) {
                Assertions.assertEquals(contentM0[i][j], contentM2[i][j]);
            }
        }
        Assertions.assertFalse(m0.equals(m3)); // gleich groß aber minimal unterschiedlicher inhalt
        Assertions.assertFalse(m0.equals(m4)); // Dimension mismatch mit columns
    }

    @Test
    public void ensureUnitMatricesAreCorrect() {
        BigIntegerMatrix m0 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.TWO}, {BigInteger.ZERO, BigInteger.TWO}});
        BigIntegerMatrix m1 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.TWO, BigInteger.ZERO},
                {BigInteger.ZERO, BigInteger.TWO, BigInteger.ONE},
                {BigInteger.TWO, BigInteger.TWO, BigInteger.TWO}});
        BigIntegerMatrix u0 = BigIntegerMatrix.getUnitMatrix(2);
        BigIntegerMatrix u1 = BigIntegerMatrix.getUnitMatrix(3);

        Assertions.assertEquals(m0, m0.multiply(u0));
        Assertions.assertEquals(u0, u0.multiply(u0));
        Assertions.assertEquals(m1, m1.multiply(u1));
        Assertions.assertEquals(u1, u1.multiply(u1));
    }

    @Test
    public void ensureConversionToBigDecimalMatrixIsCorrect() {
        BigIntegerMatrix m0 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.TWO}, {BigInteger.ZERO, BigInteger.TWO}});
        BigIntegerMatrix m1 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.TWO, BigInteger.ZERO},
                {BigInteger.ZERO, BigInteger.TWO, BigInteger.ONE},
                {BigInteger.TWO, BigInteger.TWO, BigInteger.TWO}});
        BigDecimalMatrix d0 = m0.toBigDecimalMatrix();
        BigDecimalMatrix d1 = m1.toBigDecimalMatrix();

        Assertions.assertEquals("{{1, 2},\n{0, 2}}", m0.toString());
        Assertions.assertEquals("{{1, 2, 0},\n{0, 2, 1},\n{2, 2, 2}}", m1.toString());
        Assertions.assertEquals(m0.toString(), d0.toString());
        Assertions.assertEquals(m1.toString(), d1.toString());
    }

    @Test
    public void ensureGetRowVectorIsCorrect() {
        BigIntegerMatrix m0 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.TWO, BigInteger.ZERO},
                {BigInteger.ZERO, BigInteger.TWO, BigInteger.ONE},
                {BigInteger.TWO, BigInteger.TWO, BigInteger.TWO}});
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{BigInteger.ONE, BigInteger.TWO, BigInteger.ZERO});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{BigInteger.ZERO, BigInteger.TWO, BigInteger.ONE});
        BigIntegerVector v2 = new BigIntegerVector(new BigInteger[]{BigInteger.TWO, BigInteger.TWO, BigInteger.TWO});

        Assertions.assertEquals(v0, m0.getRowVector(0));
        Assertions.assertEquals(v1, m0.getRowVector(1));
        Assertions.assertEquals(v2, m0.getRowVector(2));
    }

    @Test
    public void ensureGetColumnVectorIsCorrect() {
        BigIntegerMatrix m0 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.TWO, BigInteger.ZERO},
                {BigInteger.ZERO, BigInteger.TWO, BigInteger.ONE},
                {BigInteger.TWO, BigInteger.TWO, BigInteger.TWO}});
        BigIntegerVector v0 = new BigIntegerVector(new BigInteger[]{BigInteger.ONE, BigInteger.ZERO, BigInteger.TWO});
        BigIntegerVector v1 = new BigIntegerVector(new BigInteger[]{BigInteger.TWO, BigInteger.TWO, BigInteger.TWO});
        BigIntegerVector v2 = new BigIntegerVector(new BigInteger[]{BigInteger.ZERO, BigInteger.ONE, BigInteger.TWO});

        Assertions.assertEquals(v0, m0.getColumnVector(0));
        Assertions.assertEquals(v1, m0.getColumnVector(1));
        Assertions.assertEquals(v2, m0.getColumnVector(2));
    }

    @Test
    public void ensureTransposeMatrixIsCorrect() {
        BigIntegerMatrix m0 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.TWO}, {BigInteger.ZERO, BigInteger.TWO}});
        BigIntegerMatrix m1 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.ZERO}, {BigInteger.TWO, BigInteger.TWO}});
        BigIntegerMatrix m2 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.TWO, BigInteger.ZERO},
                {BigInteger.ZERO, BigInteger.TWO, BigInteger.ONE},
                {BigInteger.TWO, BigInteger.TWO, BigInteger.TWO}});
        BigIntegerMatrix m3 = new BigIntegerMatrix(new BigInteger[][]{{BigInteger.ONE, BigInteger.ZERO, BigInteger.TWO},
                {BigInteger.TWO, BigInteger.TWO, BigInteger.TWO},
                {BigInteger.ZERO, BigInteger.ONE, BigInteger.TWO}});

        Assertions.assertEquals(m1, m0.transpose());
        Assertions.assertEquals(m0, m1.transpose());
        Assertions.assertEquals(m0, m0.transpose().transpose());
        Assertions.assertEquals(m3, m2.transpose());
        Assertions.assertEquals(m2, m3.transpose());
        Assertions.assertEquals(m2, m2.transpose().transpose());
    }

    @Test
    public void ensureMatrixAdditionWithEqualDimensionsWorks() {
        BigIntegerMatrix m0 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("1"), new BigInteger("2"), new BigInteger("3")},
                {new BigInteger("4"), new BigInteger("5"), new BigInteger("6")},
                {new BigInteger("7"), new BigInteger("8"), new BigInteger("9")}
        });
        BigIntegerMatrix m1 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("-1"), new BigInteger("-2"), new BigInteger("-3")},
                {new BigInteger("-4"), new BigInteger("-5"), new BigInteger("-6")},
                {new BigInteger("-7"), new BigInteger("-8"), new BigInteger("-9")}
        });
        BigIntegerMatrix m2 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("2"), new BigInteger("4"), new BigInteger("6")},
                {new BigInteger("8"), new BigInteger("10"), new BigInteger("12")},
                {new BigInteger("14"), new BigInteger("16"), new BigInteger("18")}
        });

        Assertions.assertEquals(new BigIntegerMatrix(3), m0.add(m1));
        Assertions.assertEquals(new BigIntegerMatrix(3), m1.add(m0));
        Assertions.assertEquals(m0, m0.add(new BigIntegerMatrix(3)));
        Assertions.assertEquals(m2, m0.add(m0));
    }

    @Test
    public void ensureMatrixAdditionWithDifferentDimensionsThrowsException() {
        BigIntegerMatrix m0 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("1"), new BigInteger("2"), new BigInteger("3")},
                {new BigInteger("4"), new BigInteger("5"), new BigInteger("6")},
                {new BigInteger("7"), new BigInteger("8"), new BigInteger("9")}
        });
        BigIntegerMatrix m1 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("2"), new BigInteger("4")},
                {new BigInteger("8"), new BigInteger("10")},
        });
        BigIntegerMatrix m2 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("2"), new BigInteger("4")},
                {new BigInteger("8"), new BigInteger("10")},
                {new BigInteger("14"), new BigInteger("16")}
        });

        Assertions.assertThrows(ArithmeticException.class, () -> m0.add(m1));
        Assertions.assertThrows(ArithmeticException.class, () -> m0.add(m2));
        try {
            m0.add(m1);
            Assertions.fail();
        } catch(ArithmeticException e) {
            Assertions.assertEquals("Matrix dimension mismatch: 3x3 != 2x2", e.getMessage());
        }
        try {
            m0.add(m2);
            Assertions.fail();
        } catch(ArithmeticException e) {
            Assertions.assertEquals("Matrix dimension mismatch: 3x3 != 3x2", e.getMessage());
        }
    }

    @Test
    public void ensureMatrixSubtractionWithEqualDimensionsWorks() {
        BigIntegerMatrix m0 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("1"), new BigInteger("2"), new BigInteger("3")},
                {new BigInteger("4"), new BigInteger("5"), new BigInteger("6")},
                {new BigInteger("7"), new BigInteger("8"), new BigInteger("9")}
        });
        BigIntegerMatrix m1 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("-1"), new BigInteger("-2"), new BigInteger("-3")},
                {new BigInteger("-4"), new BigInteger("-5"), new BigInteger("-6")},
                {new BigInteger("-7"), new BigInteger("-8"), new BigInteger("-9")}
        });
        BigIntegerMatrix m2 = new BigIntegerMatrix(3);

        Assertions.assertEquals(m1, m2.subtract(m0));
        Assertions.assertEquals(m0, m2.subtract(m1));
        Assertions.assertEquals(m2, m0.subtract(m0));
    }

    @Test
    public void ensureMatrixScalingWorks() {
        BigIntegerMatrix m0 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("1"), new BigInteger("2"), new BigInteger("3")},
                {new BigInteger("4"), new BigInteger("5"), new BigInteger("6")},
                {new BigInteger("7"), new BigInteger("8"), new BigInteger("9")}
        });
        BigIntegerMatrix m1 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("-1"), new BigInteger("-2"), new BigInteger("-3")},
                {new BigInteger("-4"), new BigInteger("-5"), new BigInteger("-6")},
                {new BigInteger("-7"), new BigInteger("-8"), new BigInteger("-9")}
        });
        BigIntegerMatrix m2 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("3"), new BigInteger("6"), new BigInteger("9")},
                {new BigInteger("12"), new BigInteger("15"), new BigInteger("18")},
                {new BigInteger("21"), new BigInteger("24"), new BigInteger("27")}
        });
        BigIntegerMatrix m3 = new BigIntegerMatrix(3);

        Assertions.assertEquals(m1, m0.scale(new BigInteger("-1")));
        Assertions.assertEquals(m2, m0.scale(new BigInteger("3")));
        Assertions.assertEquals(m3, m0.scale(new BigInteger("0")));
    }

    @Test
    public void ensureMatrixMultiplicationThrowsExceptionOnlyIfMatrixDimensionsIncorrect() {
        BigIntegerMatrix m0 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("1"), new BigInteger("2"), new BigInteger("3")},
                {new BigInteger("4"), new BigInteger("5"), new BigInteger("6")},
                {new BigInteger("7"), new BigInteger("8"), new BigInteger("9")}
        });
        BigIntegerMatrix m1 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("2"), new BigInteger("4")},
                {new BigInteger("8"), new BigInteger("10")},
        });
        BigIntegerMatrix m2 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("2"), new BigInteger("4")},
                {new BigInteger("8"), new BigInteger("10")},
                {new BigInteger("14"), new BigInteger("16")}
        });
        BigIntegerMatrix m3 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("3"), new BigInteger("6"), new BigInteger("9")},
                {new BigInteger("12"), new BigInteger("15"), new BigInteger("18")},
        });

        Assertions.assertDoesNotThrow(() -> m0.multiply(m0));
        Assertions.assertThrows(ArithmeticException.class, () -> m0.multiply(m1));
        Assertions.assertDoesNotThrow(() -> m0.multiply(m2));
        Assertions.assertThrows(ArithmeticException.class, () -> m0.multiply(m3));

        Assertions.assertThrows(ArithmeticException.class, () -> m1.multiply(m0));
        Assertions.assertDoesNotThrow(() -> m1.multiply(m1));
        Assertions.assertThrows(ArithmeticException.class, () -> m1.multiply(m2));
        Assertions.assertDoesNotThrow(() -> m1.multiply(m3));

        Assertions.assertThrows(ArithmeticException.class, () -> m2.multiply(m0));
        Assertions.assertDoesNotThrow(() -> m2.multiply(m1));
        Assertions.assertThrows(ArithmeticException.class, () -> m2.multiply(m2));
        Assertions.assertDoesNotThrow(() -> m2.multiply(m3));

        Assertions.assertDoesNotThrow(() -> m3.multiply(m0));
        Assertions.assertThrows(ArithmeticException.class, () -> m3.multiply(m1));
        Assertions.assertDoesNotThrow(() -> m3.multiply(m2));
        Assertions.assertThrows(ArithmeticException.class, () -> m3.multiply(m3));
    }

    @Test
    public void ensureMatrixMultiplicationWithCorrectDimensionsWorks() {
        BigIntegerMatrix m0 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("1"), new BigInteger("2")},
                {new BigInteger("3"), new BigInteger("4")}
        });
        BigIntegerMatrix m1 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("2"), new BigInteger("4")},
                {new BigInteger("1"), new BigInteger("3")}
        });
        BigIntegerMatrix m2 = new BigIntegerMatrix(new BigInteger[][]{
                {new BigInteger("4"), new BigInteger("10")},
                {new BigInteger("10"), new BigInteger("24")}
        });

        Assertions.assertEquals(m2, m0.multiply(m1));
    }

    @Test
    public void ensureRandomMatrixFillsMatrixWithValues() {
        BigIntegerMatrix z0 = new BigIntegerMatrix(3);
        BigIntegerMatrix r0 = BigIntegerMatrix.createRandom(3, 3, BigInteger.ONE, BigInteger.TEN);

        for(int i = 0; i < z0.rows(); i++) {
            for(int j = 0; j < z0.columns(); j++) {
                Assertions.assertNotEquals(r0.get(i, j), z0.get(i, j));
            }
        }
    }
}
