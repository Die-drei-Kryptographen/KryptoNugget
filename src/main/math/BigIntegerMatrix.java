package main.math;

import main.RandomnessManager;

import java.math.BigDecimal;
import java.math.BigInteger;

public class BigIntegerMatrix {

    // matrix.length = Anzahl Zeilen
    // matrix[i].length = Anzahl Spalten
    private final BigInteger[][] matrix;

    public BigIntegerMatrix(BigInteger[][] matrix) {
        this.matrix = matrix;
    }

    public BigIntegerMatrix(int rows, int columns) {
        matrix = new BigInteger[rows][columns];
        initializeWithZero(rows, columns);
    }

    public BigIntegerMatrix(int dimensions) {
        matrix = new BigInteger[dimensions][dimensions];
        initializeWithZero(dimensions, dimensions);
    }

    private void initializeWithZero(int rows, int columns) {
        for(int i = 0; i < rows; i++) {
            for(int j = 0; j < columns; j++) {
                matrix[i][j] = BigInteger.ZERO;
            }
        }
    }

    /**
     * Creates a unit matrix of size dimensions x dimensions
     * @param dimensions the number of rows and columns the result should have
     * @return a new {@code BigIntegerMatrix} filled with BigInteger.ONE at id[i][i] and BigInteger.ZERO otherwise
     */
    public static BigIntegerMatrix getUnitMatrix(int dimensions) {
        BigIntegerMatrix matrix = new BigIntegerMatrix(dimensions);
        for(int i = 0; i < dimensions; i++) {
            matrix.set(i, i, BigInteger.ONE);
        }
        return matrix;
    }

    /**
     * Copies the content of this matrix
     * @return a {@code BigInteger[][]} with the content equal to this.matrix
     */
    @SuppressWarnings("unused")
    public BigInteger[][] getContent() {
        return matrix.clone();
    }

    /**
     * Creates a new {@code BigDecimalMatrix} containing the same values using new BigDecimal(matrix[i][j])
     * @return a new {@code BigDecimalMatrix} with the values of this converted to {@code BigDecimal}
     */
    public BigDecimalMatrix toBigDecimalMatrix() {
        BigDecimal[][] result = new BigDecimal[rows()][columns()];
        for(int i = 0; i < rows(); i++) {
            for(int j = 0; j < columns(); j++) {
                result[i][j] = new BigDecimal(matrix[i][j]);
            }
        }
        return new BigDecimalMatrix(result);
    }

    /**
     * Sets matrix[row][column] to value
     * @param row the row index
     * @param column the column index
     * @param value a {@code BigDecimal} containing the wanted value
     */
    public void set(int row, int column, BigInteger value) {
        matrix[row][column] = value;
    }

    /**
     * @param row the row index
     * @param column the column index
     * @return matrix[row][column]
     */
    public BigInteger get(int row, int column) {
        return matrix[row][column];
    }

    /**
     * @return matrix.length
     */
    public int rows() {
        return matrix.length;
    }

    /**
     * @return matrix[0].length
     */
    public int columns() {
        return matrix[0].length;
    }

    /**
     * @param row the row wanted
     * @return a new {@code BigIntegerVector} equal to the row vector with the index {@code row}
     */
    public BigIntegerVector getRowVector(int row) {
        return new BigIntegerVector(matrix[row]);
    }

    /**
     * @param column the column wanted
     * @return a new {@code BigIntegerVector} equal to the column vector with the index {@code column}
     */
    public BigIntegerVector getColumnVector(int column) {
        BigIntegerVector result = new BigIntegerVector(rows());
        for(int i = 0; i < rows(); i++) {
            result.set(i, matrix[i][column]);
        }
        return result;
    }

    /**
     * Creates a transposed version of this matrix where result.matrix[i][j] = this.matrix[j][i]
     * @return a transposed version of this matrix
     */
    public BigIntegerMatrix transpose() {
        BigIntegerMatrix result = new BigIntegerMatrix(columns(), rows());
        for(int i = 0; i < columns(); i++) {
            for(int j = 0; j < rows(); j++) {
                result.set(i, j, matrix[j][i]);
            }
        }
        return result;
    }

    /**
     * Calls this.scale(new BigInteger("-1"))
     * @return a version of this matrix with the sign inverted
     */
    private BigIntegerMatrix getCounter() {
        return scale(new BigInteger("-1"));
    }

    /**
     * Creates a new matrix with the result of the addition of this and other
     * @param other a {@code BigIntegerMatrix} with the same dimensions as this one
     * @return a new {@code BigIntegerMatrix} containing this - other
     * @throws ArithmeticException in case of a dimension mismatch
     */
    public BigIntegerMatrix add(BigIntegerMatrix other) {
        if((rows() != other.rows()) || (columns() != other.columns())) throw new ArithmeticException(
                "Matrix dimension mismatch: " + rows() + "x" + columns() + " != " + other.rows() + "x" + other.columns());
        BigInteger[][] result = new BigInteger[rows()][columns()];
        for(int i = 0; i < rows(); i++) {
            for(int j = 0; j < columns(); j++) {
                result[i][j] = matrix[i][j].add(other.get(i, j));
            }
        }
        return new BigIntegerMatrix(result);
    }

    /**
     * Creates a new matrix with the result of the addition of this and other
     * @param other a {@code BigDecimalMatrix} with the same dimensions as this one
     * @return a new {@code BigIntegerMatrix} containing this - other
     * @throws ArithmeticException in case of a dimension mismatch
     */
    public BigIntegerMatrix add(BigDecimalMatrix other) {
        if((rows() != other.rows()) || (columns() != other.columns())) throw new ArithmeticException(
                "Matrix dimension mismatch: " + rows() + "x" + columns() + " != " + other.rows() + "x" + other.columns());
        BigInteger[][] result = new BigInteger[rows()][columns()];
        for(int i = 0; i < rows(); i++) {
            for(int j = 0; j < columns(); j++) {
                result[i][j] = matrix[i][j].add(other.get(i, j).toBigInteger());
            }
        }
        return new BigIntegerMatrix(result);
    }

    /**
     * Calls this.add(other.getCounter())
     * @param other the other matrix with the same dimensions as this one
     * @return a new matrix containing this - other
     * @throws ArithmeticException in case of a dimension mismatch
     */
    public BigIntegerMatrix subtract(BigIntegerMatrix other) {
        return this.add(other.getCounter());
    }

    /**
     * Creates a scaled version of this matrix
     * @param scalar how much this matrix should be scaled
     * @return a scaled version of this matrix
     */
    public BigIntegerMatrix scale(BigInteger scalar) {
        if(scalar.compareTo(BigInteger.ZERO) == 0) return new BigIntegerMatrix(rows(), columns());
        BigInteger[][] result = new BigInteger[rows()][columns()];
        for(int i = 0; i < rows(); i++) {
            for(int j = 0; j < columns(); j++) {
                result[i][j] = matrix[i][j].multiply(scalar);
            }
        }
        return new BigIntegerMatrix(result);
    }

    /**
     * Multiplies this and another matrix and creates a fresh matrix containing the result
     * @param other another matrix where other.rows() == this.columns()
     * @return the matrix product of this and other in a new matrix
     */
    public BigIntegerMatrix multiply(BigIntegerMatrix other) {
        if((columns() != other.rows())) throw new ArithmeticException(
                "Matrix dimension mismatch: a.columns():" + columns() + " != b.rows():" + other.rows());
        BigIntegerMatrix result = new BigIntegerMatrix(rows(), other.columns());
        if(result.get(0, 0) == null) throw new NullPointerException("Knecht!");
        for(int i = 0; i < rows(); i++) {
            for(int j = 0; j < other.columns(); j++) {
                BigInteger sum = BigInteger.ZERO;
                for(int k = 0; k < columns(); k++) {
                    sum = sum.add(get(i, k).multiply(other.get(k, j)));
                }
                result.set(i, j, sum);
            }
        }
        return result;
    }

    /**
     * Creates a {@code BigIntegerMatrix} of size rows x columns filled with random values between min (inclusive) and max (exclusive)
     * @param rows the number of rows the target matrix should have
     * @param columns the number of columns the target matrix should have
     * @param min the min value for the filled matrix
     * @param max the max value for the filled matrix
     * @return a {@code BigIntegerMatrix} filled with random values
     */
    public static BigIntegerMatrix createRandom(int rows, int columns, BigInteger min, BigInteger max) {
        BigInteger[][] result = new BigInteger[rows][columns];
        for(int i = 0; i < rows; i++) {
            for(int j = 0; j < columns; j++) {
                result[i][j] = RandomnessManager.getRandomNumber(min, max);
            }
        }
        return new BigIntegerMatrix(result);
    }

    @Override
    public boolean equals(Object o) {
        if(!(o instanceof BigIntegerMatrix other)) return false;
        if(rows() != other.rows() || columns() != other.columns()) return false;
        for(int i = 0; i < rows(); i++) {
            for(int j = 0; j < columns(); j++) {
                if(matrix[i][j].compareTo(other.get(i, j)) != 0) return false;
            }
        }
        return true;
    }

    @Override
    public String toString() {
        String result = "{";
        for(int i = 0; i < rows(); i++) {
            result += "{";
            for(int j = 0; j < columns(); j++) {
                result += matrix[i][j].toString();
                if(j != columns() - 1) result += ", ";
            }
            result += "}";
            if(i != rows() - 1) result += ",\n";
        }
        return result + "}";
    }
}
