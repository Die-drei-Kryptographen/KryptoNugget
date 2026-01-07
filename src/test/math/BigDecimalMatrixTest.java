package test.math;

import main.math.BigDecimalMatrix;
import main.math.BigDecimalVector;
import main.math.BigIntegerMatrix;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;

public class BigDecimalMatrixTest {

    @Test
    public void ensureEqualsWorksAsExpected() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.TWO}, {BigDecimal.ZERO, BigDecimal.TWO}});
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.TWO, BigDecimal.ZERO},
                {BigDecimal.ZERO, BigDecimal.TWO, BigDecimal.ONE},
                {BigDecimal.TWO, BigDecimal.TWO, BigDecimal.TWO}});
        BigDecimalMatrix m2 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.TWO}, {BigDecimal.ZERO, BigDecimal.TWO}});
        BigDecimalMatrix m3 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.TWO}, {BigDecimal.ONE, BigDecimal.TWO}});
        BigDecimalMatrix m4 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE}, {BigDecimal.TWO}});

        // Datentypen ungleich: BigIntegerVector vs BigInteger[][] -> false
        Assertions.assertFalse(m0.equals(new BigInteger[][]{{BigInteger.ZERO, BigInteger.ONE, BigInteger.TWO}}));
        Assertions.assertFalse(m0.equals(m1)); // Dimension mismatch
        Assertions.assertTrue(m0.equals(m2)); // gleicher inhalt
        BigDecimal[][] contentM0 = m0.getContent();
        BigDecimal[][] contentM2 = m2.getContent();
        for(int i = 0; i < 2; i++) {
            for(int j = 0; j < 2; j++) {
                Assertions.assertEquals(contentM0[i][j], contentM2[i][j]);
            }
        }
        Assertions.assertFalse(m0.equals(m3)); // gleich groß aber minimal unterschiedlicher inhalt
        Assertions.assertFalse(m0.equals(m4)); // Dimension mismatch with columns
    }

    @Test
    public void ensureUnitMatricesAreCorrect() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.TWO}, {BigDecimal.ZERO, BigDecimal.TWO}});
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.TWO, BigDecimal.ZERO},
                {BigDecimal.ZERO, BigDecimal.TWO, BigDecimal.ONE},
                {BigDecimal.TWO, BigDecimal.TWO, BigDecimal.TWO}});
        BigDecimalMatrix u0 = BigDecimalMatrix.getUnitMatrix(2);
        BigDecimalMatrix u1 = BigDecimalMatrix.getUnitMatrix(3);

        Assertions.assertEquals(m0, m0.multiply(u0));
        Assertions.assertEquals(u0, u0.multiply(u0));
        Assertions.assertEquals(m1, m1.multiply(u1));
        Assertions.assertEquals(u1, u1.multiply(u1));
    }

    @Test
    public void ensureGetDeterminantWorks() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(2, 3);
        BigDecimalMatrix m1 = new BigDecimalMatrix(4);
        BigDecimalMatrix m2 = BigDecimalMatrix.getUnitMatrix(3);

        Assertions.assertThrows(ArithmeticException.class, m0::getDeterminant);
        Assertions.assertThrows(ArithmeticException.class, m1::getDeterminant);
        Assertions.assertDoesNotThrow(m2::getDeterminant);
        Assertions.assertEquals(BigDecimal.ONE, m2.getDeterminant());
    }

    @Test
    public void ensureUnimodularMatricesAreCorrect() {
        int[] factors = new int[]{-3, -2, -1, 1, 2, 3};
        BigDecimalMatrix m0 = BigDecimalMatrix.getUnimodularMatrix(2, 15, factors);
        BigDecimalMatrix m1 = BigDecimalMatrix.getUnimodularMatrix(3, 10, factors);
        BigDecimalMatrix m2 = BigDecimalMatrix.getUnimodularMatrix(1, 10, factors);
        BigDecimalMatrix u1 = BigDecimalMatrix.getUnitMatrix(1);

        Assertions.assertEquals(BigInteger.ONE, m0.getDeterminant().abs().toBigInteger());
        Assertions.assertEquals(BigInteger.ONE, m1.getDeterminant().abs().toBigInteger());
        Assertions.assertEquals(u1, m2);
    }

    @Test
    public void ensureRotationMatricesWork() {
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1.23"), new BigDecimal("2.46")});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("2.46"), new BigDecimal("-1.23")});
        BigDecimalMatrix right90 = BigDecimalMatrix.getRotationMatrix2D(90);

        BigDecimalMatrix m0 = BigDecimalMatrix.fromRowVectors(v0).multiply(right90);
        BigDecimalMatrix m1 = BigDecimalMatrix.fromRowVectors(v1);

        Assertions.assertTrue(m0.approximatelyEquals(m1, 6));
    }

    @Test
    public void ensureConversionToBigIntegerMatrixIsCorrect() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.TWO}, {BigDecimal.ZERO, BigDecimal.TWO}});
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.TWO, BigDecimal.ZERO},
                {BigDecimal.ZERO, BigDecimal.TWO, BigDecimal.ONE},
                {BigDecimal.TWO, BigDecimal.TWO, BigDecimal.TWO}});
        BigIntegerMatrix d0 = m0.toBigIntegerMatrix();
        BigIntegerMatrix d1 = m1.toBigIntegerMatrix();

        Assertions.assertEquals("{{1, 2},\n{0, 2}}", m0.toString());
        Assertions.assertEquals("{{1, 2, 0},\n{0, 2, 1},\n{2, 2, 2}}", m1.toString());
        Assertions.assertEquals(m0.toString(), d0.toString());
        Assertions.assertEquals(m1.toString(), d1.toString());
    }

    @Test
    public void ensureMatrixCanBeCreatedFromColumnVectors() {
        BigDecimalVector c0 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("1.23"), new BigDecimal("2.46")});
        BigDecimalVector c1 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("2.46"), new BigDecimal("-1.23")});
        BigDecimalVector c2 = new BigDecimalVector(new BigDecimal[]{new BigDecimal("-1.23"), new BigDecimal("-2.46")});

        BigDecimalMatrix m0 = BigDecimalMatrix.fromColumVectors(c0);
        BigDecimalMatrix m1 = BigDecimalMatrix.fromColumVectors(c0, c1);
        BigDecimalMatrix m2 = BigDecimalMatrix.fromColumVectors(c0, c1, c2);

        Assertions.assertEquals(1, m0.columns());
        Assertions.assertEquals(2, m1.columns());
        Assertions.assertEquals(3, m2.columns());

        Assertions.assertEquals(m0.getColumnVector(0), m1.getColumnVector(0));
        Assertions.assertEquals(m0.getColumnVector(0), m2.getColumnVector(0));
        Assertions.assertEquals(m1.getColumnVector(1), m2.getColumnVector(1));
    }

    @Test
    public void ensureGetRowVectorIsCorrect() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.TWO, BigDecimal.ZERO},
                {BigDecimal.ZERO, BigDecimal.TWO, BigDecimal.ONE},
                {BigDecimal.TWO, BigDecimal.TWO, BigDecimal.TWO}});
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{BigDecimal.ONE, BigDecimal.TWO, BigDecimal.ZERO});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{BigDecimal.ZERO, BigDecimal.TWO, BigDecimal.ONE});
        BigDecimalVector v2 = new BigDecimalVector(new BigDecimal[]{BigDecimal.TWO, BigDecimal.TWO, BigDecimal.TWO});

        Assertions.assertEquals(v0, m0.getRowVector(0));
        Assertions.assertEquals(v1, m0.getRowVector(1));
        Assertions.assertEquals(v2, m0.getRowVector(2));
    }

    @Test
    public void ensureGetColumnVectorIsCorrect() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.TWO, BigDecimal.ZERO},
                {BigDecimal.ZERO, BigDecimal.TWO, BigDecimal.ONE},
                {BigDecimal.TWO, BigDecimal.TWO, BigDecimal.TWO}});
        BigDecimalVector v0 = new BigDecimalVector(new BigDecimal[]{BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.TWO});
        BigDecimalVector v1 = new BigDecimalVector(new BigDecimal[]{BigDecimal.TWO, BigDecimal.TWO, BigDecimal.TWO});
        BigDecimalVector v2 = new BigDecimalVector(new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.TWO});

        Assertions.assertEquals(v0, m0.getColumnVector(0));
        Assertions.assertEquals(v1, m0.getColumnVector(1));
        Assertions.assertEquals(v2, m0.getColumnVector(2));
    }

    @Test
    public void ensureTransposeMatrixIsCorrect() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.TWO}, {BigDecimal.ZERO, BigDecimal.TWO}});
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.ZERO}, {BigDecimal.TWO, BigDecimal.TWO}});
        BigDecimalMatrix m2 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.TWO, BigDecimal.ZERO},
                {BigDecimal.ZERO, BigDecimal.TWO, BigDecimal.ONE},
                {BigDecimal.TWO, BigDecimal.TWO, BigDecimal.TWO}});
        BigDecimalMatrix m3 = new BigDecimalMatrix(new BigDecimal[][]{{BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.TWO},
                {BigDecimal.TWO, BigDecimal.TWO, BigDecimal.TWO},
                {BigDecimal.ZERO, BigDecimal.ONE, BigDecimal.TWO}});

        Assertions.assertEquals(m1, m0.transpose());
        Assertions.assertEquals(m0, m1.transpose());
        Assertions.assertEquals(m0, m0.transpose().transpose());
        Assertions.assertEquals(m3, m2.transpose());
        Assertions.assertEquals(m2, m3.transpose());
        Assertions.assertEquals(m2, m2.transpose().transpose());
    }

    @Test
    public void ensureMatrixAdditionWithEqualDimensionsWorks() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")},
                {new BigDecimal("4"), new BigDecimal("5"), new BigDecimal("6")},
                {new BigDecimal("7"), new BigDecimal("8"), new BigDecimal("9")}
        });
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("-1"), new BigDecimal("-2"), new BigDecimal("-3")},
                {new BigDecimal("-4"), new BigDecimal("-5"), new BigDecimal("-6")},
                {new BigDecimal("-7"), new BigDecimal("-8"), new BigDecimal("-9")}
        });
        BigDecimalMatrix m2 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("2"), new BigDecimal("4"), new BigDecimal("6")},
                {new BigDecimal("8"), new BigDecimal("10"), new BigDecimal("12")},
                {new BigDecimal("14"), new BigDecimal("16"), new BigDecimal("18")}
        });

        Assertions.assertEquals(new BigDecimalMatrix(3), m0.add(m1));
        Assertions.assertEquals(new BigDecimalMatrix(3), m1.add(m0));
        Assertions.assertEquals(m0, m0.add(new BigDecimalMatrix(3)));
        Assertions.assertEquals(m2, m0.add(m0));
    }

    @Test
    public void ensureMatrixAdditionWithDifferentDimensionsThrowsException() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")},
                {new BigDecimal("4"), new BigDecimal("5"), new BigDecimal("6")},
                {new BigDecimal("7"), new BigDecimal("8"), new BigDecimal("9")}
        });
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("2"), new BigDecimal("4")},
                {new BigDecimal("8"), new BigDecimal("10")},
        });
        BigDecimalMatrix m2 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("2"), new BigDecimal("4")},
                {new BigDecimal("8"), new BigDecimal("10")},
                {new BigDecimal("9"), new BigDecimal("12")}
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
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")},
                {new BigDecimal("4"), new BigDecimal("5"), new BigDecimal("6")},
                {new BigDecimal("7"), new BigDecimal("8"), new BigDecimal("9")}
        });
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("-1"), new BigDecimal("-2"), new BigDecimal("-3")},
                {new BigDecimal("-4"), new BigDecimal("-5"), new BigDecimal("-6")},
                {new BigDecimal("-7"), new BigDecimal("-8"), new BigDecimal("-9")}
        });
        BigDecimalMatrix m2 = new BigDecimalMatrix(3);

        Assertions.assertEquals(m1, m2.subtract(m0));
        Assertions.assertEquals(m0, m2.subtract(m1));
        Assertions.assertEquals(m2, m0.subtract(m0));
    }

    @Test
    public void ensureMatrixScalingWorks() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")},
                {new BigDecimal("4"), new BigDecimal("5"), new BigDecimal("6")},
                {new BigDecimal("7"), new BigDecimal("8"), new BigDecimal("9")}
        });
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("-1"), new BigDecimal("-2"), new BigDecimal("-3")},
                {new BigDecimal("-4"), new BigDecimal("-5"), new BigDecimal("-6")},
                {new BigDecimal("-7"), new BigDecimal("-8"), new BigDecimal("-9")}
        });
        BigDecimalMatrix m2 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("3"), new BigDecimal("6"), new BigDecimal("9")},
                {new BigDecimal("12"), new BigDecimal("15"), new BigDecimal("18")},
                {new BigDecimal("21"), new BigDecimal("24"), new BigDecimal("27")}
        });
        BigDecimalMatrix m3 = new BigDecimalMatrix(3);

        Assertions.assertEquals(m1, m0.scale(new BigInteger("-1")));
        Assertions.assertNotEquals(m1, m0.scale(new BigDecimal("-1.1")));
        Assertions.assertEquals(m2, m0.scale(new BigInteger("3")));
        Assertions.assertNotEquals(m2, m0.scale(new BigDecimal("3.1")));
        Assertions.assertEquals(m3, m0.scale(new BigInteger("0")));
        Assertions.assertEquals(m3, m0.scale(new BigDecimal("0.0")));
    }

    @Test
    public void ensureMatrixMultiplicationThrowsExceptionOnlyIfMatrixDimensionsIncorrect() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")},
                {new BigDecimal("4"), new BigDecimal("5"), new BigDecimal("6")},
                {new BigDecimal("7"), new BigDecimal("8"), new BigDecimal("9")}
        });
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("2"), new BigDecimal("4")},
                {new BigDecimal("8"), new BigDecimal("10")},
        });
        BigDecimalMatrix m2 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("2"), new BigDecimal("4")},
                {new BigDecimal("8"), new BigDecimal("10")},
                {new BigDecimal("14"), new BigDecimal("16")}
        });
        BigDecimalMatrix m3 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("3"), new BigDecimal("6"), new BigDecimal("9")},
                {new BigDecimal("12"), new BigDecimal("15"), new BigDecimal("18")},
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
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("1"), new BigDecimal("2")},
                {new BigDecimal("3"), new BigDecimal("4")}
        });
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("2"), new BigDecimal("4")},
                {new BigDecimal("1"), new BigDecimal("3")}
        });
        BigDecimalMatrix m2 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("4"), new BigDecimal("10")},
                {new BigDecimal("10"), new BigDecimal("24")}
        });

        Assertions.assertEquals(m2, m0.multiply(m1));
    }

    @Test
    public void ensureRandomMatrixFillsMatrixWithValues() {
        BigDecimalMatrix z0 = new BigDecimalMatrix(3);
        BigDecimalMatrix r0 = BigDecimalMatrix.createRandom(3, 3, BigInteger.ONE, BigInteger.TEN);

        for(int i = 0; i < z0.rows(); i++) {
            for(int j = 0; j < z0.columns(); j++) {
                Assertions.assertNotEquals(r0.get(i, j), z0.get(i, j));
            }
        }
    }

    @Test
    public void ensureGetInverseThrowsExceptionIfMatrixNotSquareOrSingular() {
        BigDecimalMatrix m0 = BigDecimalMatrix.createRandom(3, 4, BigInteger.ONE, BigInteger.TEN);
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("2"), new BigDecimal("4")},
                {new BigDecimal("1"), new BigDecimal("2")}
        });

        Assertions.assertThrows(ArithmeticException.class, m0::getInverse);
        Assertions.assertThrows(ArithmeticException.class, m1::getInverse);
    }

    @Test
    public void ensureGetInverseWorksForSquareNonSingularMatrices() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("1"), new BigDecimal("2"), new BigDecimal("3")},
                {new BigDecimal("4"), new BigDecimal("5"), new BigDecimal("6")},
                {new BigDecimal("7"), new BigDecimal("8"), new BigDecimal("11")}
        });
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("-125"), new BigDecimal("22"), new BigDecimal("53")},
                {new BigDecimal("4123"), new BigDecimal("-124"), new BigDecimal("12")},
                {new BigDecimal("163"), new BigDecimal("-123"), new BigDecimal("32")}
        });
        try {
            BigDecimalMatrix i0 = m0.getInverse();
            BigDecimalMatrix i1 = m1.getInverse();
            Assertions.assertTrue(BigDecimalMatrix.getUnitMatrix(3).approximatelyEquals(m0.multiply(i0)));
            Assertions.assertTrue(BigDecimalMatrix.getUnitMatrix(3).approximatelyEquals(m1.multiply(i1)));
        } catch(ArithmeticException e) {
            Assertions.fail();
        }
    }

    @Test
    public void ensureSwapRowsDoesNothingIfRowsIdentical() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("1")}, {new BigDecimal("2")},
        });
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("1")}, {new BigDecimal("2")}
        });

        m0.swapRows(m0.getContent(), 0, 0);

        Assertions.assertEquals(m1, m0);
    }

    @Test
    public void ensureApproximatelyEqualsReturnsFalseIfDimensionsMismatch() {
        BigDecimalMatrix m0 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("1"), new BigDecimal("3")},
                {new BigDecimal("2"), new BigDecimal("4")}
        });
        BigDecimalMatrix m1 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("1"), new BigDecimal("3")},
        });
        BigDecimalMatrix m2 = new BigDecimalMatrix(new BigDecimal[][]{
                {new BigDecimal("1")},
                {new BigDecimal("2")}
        });

        Assertions.assertFalse(m0.approximatelyEquals(m1)); // row mismatch
        Assertions.assertFalse(m0.approximatelyEquals(m2)); // column mismatch
    }
}
