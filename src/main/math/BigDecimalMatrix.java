package main.math;

import main.Constants;
import main.RandomnessManager;

import javax.annotation.processing.Generated;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;

public class BigDecimalMatrix {

    // matrix.length = Anzahl Zeilen
    // matrix[i].length = Anzahl Spalten
    private final BigDecimal[][] matrix;

    public BigDecimalMatrix(BigDecimal[][] matrix) {
        this.matrix = matrix;
    }

    public BigDecimalMatrix(int rows, int columns) {
        matrix = new BigDecimal[rows][columns];
        initializeWithZero(rows, columns);
    }

    public BigDecimalMatrix(int dimensions) {
        matrix = new BigDecimal[dimensions][dimensions];
        initializeWithZero(dimensions, dimensions);
    }

    private void initializeWithZero(int rows, int columns) {
        for(int i = 0; i < rows; i++) {
            for(int j = 0; j < columns; j++) {
                matrix[i][j] = BigDecimal.ZERO;
            }
        }
    }

    /**
     * Creates a unit matrix of size dimensions x dimensions
     * @param dimensions the number of rows and columns the result should have
     * @return a new {@code BigDecimalMatrix} filled with BigDecimal.ONE at id[i][i] and BigDecimal.ZERO otherwise
     */
    public static BigDecimalMatrix getUnitMatrix(int dimensions) {
        BigDecimal[][] id = new BigDecimal[dimensions][dimensions];
        for (int i = 0; i < dimensions; i++) {
            for (int j = 0; j < dimensions; j++) {
                id[i][j] = (i == j) ? BigDecimal.ONE : BigDecimal.ZERO;
            }
        }
        return new BigDecimalMatrix(id);
    }

    /**
     *
     * @param dimensions the dimensions of the new matrix
     * @param rounds the number of rounds
     * @param factors an int[] containing all wanted factors
     * @return a new unimodular {@code BigDecimalMatrix}
     */
    public static BigDecimalMatrix getUnimodularMatrix(int dimensions, int rounds, int[] factors) {
        if(dimensions < 2) return getUnitMatrix(dimensions);
        BigDecimalMatrix u = getUnitMatrix(dimensions);
        for(int i = 0; i < rounds; i++) {
            int row1 = RandomnessManager.getRandomInt(0, dimensions);
            int row2;
            //int tries = 0;
            //final int MAX_TRIES = 1000; // nur benötigt, weil test sonst mist baut
            do {
                row2 = RandomnessManager.getRandomInt(0, dimensions);
                //tries++;
            } while(row1 == row2);// && tries < MAX_TRIES);
            //if(tries == MAX_TRIES) continue;
            BigDecimal k = BigDecimal.valueOf(factors[RandomnessManager.getRandomInt(0, factors.length)]);
            u.setRowVector(row1, u.getRowVector(row1).add(u.getRowVector(row2).scale(k)));
        }
        return u;
    }

    /**
     * Calculates the determinant of this matrix. Currently just supports 2x2 and 3x3 matrices
     * @return the determinant of this
     * @throws ArithmeticException if rows() != columns() or rows() not in [2, 3] or columns not in [2, 3]
     */
    public BigDecimal getDeterminant() {
        if(rows() != columns()) throw new ArithmeticException("not yet supported");
        if(rows() == 2) {
            return matrix[0][0].multiply(matrix[1][1]).subtract(matrix[0][1].multiply(matrix[1][0]));
        }
        else if(rows() == 3) {
            BigDecimal aei, bfg, cdh, ceg, bdi, afh;
            aei = matrix[0][0].multiply(matrix[1][1]).multiply(matrix[2][2]);
            bfg = matrix[0][1].multiply(matrix[1][2]).multiply(matrix[2][0]);
            cdh = matrix[0][2].multiply(matrix[1][0]).multiply(matrix[2][1]);
            ceg = matrix[0][2].multiply(matrix[1][1]).multiply(matrix[2][0]);
            bdi = matrix[0][1].multiply(matrix[1][0]).multiply(matrix[2][2]);
            afh = matrix[0][0].multiply(matrix[1][2]).multiply(matrix[2][1]);
            return aei.add(bfg).add(cdh).subtract(ceg).subtract(bdi).subtract(afh);
        }
        else throw new ArithmeticException("not yet supported");
    }

    /**
     * Creates a 2x2 {@code BigDecimalMatrix} that can be used to rotate 2D vectors
     * @param angle the angle used for the rotation
     * @return a new 2x2 {@code BigDecimalMatrix} filled with the values needed to rotate a 2D vector
     */
    @SuppressWarnings("unused")
    public static BigDecimalMatrix getRotationMatrix2D(double angle) {
        angle = Math.toRadians(angle);
        BigDecimal[][] matrix = new BigDecimal[2][2];
        matrix[0][0] = BigDecimal.valueOf(Math.cos(angle));
        matrix[0][1] = BigDecimal.valueOf(-Math.sin(angle));
        matrix[1][0] = BigDecimal.valueOf(Math.sin(angle));
        matrix[1][1] = BigDecimal.valueOf(Math.cos(angle));
        return new BigDecimalMatrix(matrix);
    }

    /**
     * Copies the content of this matrix
     * @return a {@code BigDecimal[][]} with the content equal to this.matrix
     */
    @SuppressWarnings("unused")
    public BigDecimal[][] getContent() {
        BigDecimal[][] copy = new BigDecimal[rows()][columns()];
        for (int i = 0; i < rows(); i++) {
            for (int j = 0; j < columns(); j++) {
                copy[i][j] = matrix[i][j];
            }
        }
        return copy;
    }

    /**
     * Creates a new {@code BigIntegerMatrix} containing the same values using BigDecimal.toBigInteger()
     * @return a new {@code BigIntegerMatrix} with the values of this converted to {@code BigInteger}
     */
    public BigIntegerMatrix toBigIntegerMatrix() {
        BigInteger[][] result = new BigInteger[rows()][columns()];
        for(int i = 0; i < rows(); i++) {
            for(int j = 0; j < columns(); j++) {
                result[i][j] = matrix[i][j].toBigInteger();
            }
        }
        return new BigIntegerMatrix(result);
    }

    /**
     * Sets matrix[row][column] to value
     * @param row the row index
     * @param column the column index
     * @param value a {@code BigDecimal} containing the wanted value
     */
    public void set(int row, int column, BigDecimal value) {
        matrix[row][column] = value;
    }

    /**
     * @param row the row index
     * @param column the column index
     * @return matrix[row][column]
     */
    public BigDecimal get(int row, int column) {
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
     * Creates a new {@code BigDecimalMatrix} from the given row vectors.
     * The resulting matrix has the dimensions vecs.length x vecs[0].size().
     * Does NOT check if the vectors have equal length!!!
     * @param vecs one or more row vectors with equal size
     * @return a new {@code BigDecimalMatrix} filled with the content of the row vectors
     */
    @SuppressWarnings("unused")
    public static BigDecimalMatrix fromRowVectors(BigDecimalVector... vecs) {
        BigDecimalMatrix matrix = new BigDecimalMatrix(vecs.length, vecs[0].size());
        for(int i = 0; i < vecs.length; i++) {
            for(int j = 0; j < vecs[0].size(); j++) {
                matrix.set(i, j, vecs[i].get(j));
            }
        }
        return matrix;
    }

    /**
     * Creates a new {@code BigDecimalMatrix} from the given column vectors.
     * The resulting matrix has the dimensions vecs[0].size() x vecs.length.
     * Does NOT check if the vectors have equal length!!!
     * @param vecs one or more column vectors with equal size
     * @return a new {@code BigDecimalMatrix} filled with the content of the column vectors
     */
    @SuppressWarnings("unused")
    public static BigDecimalMatrix fromColumVectors(BigDecimalVector... vecs) {
        BigDecimalMatrix matrix = new BigDecimalMatrix(vecs[0].size(), vecs.length);
        for(int i = 0; i < vecs[0].size(); i++) {
            for(int j = 0; j < vecs.length; j++) {
                matrix.set(i, j, vecs[j].get(i));
            }
        }
        return matrix;
    }

    /**
     * @param row the row wanted
     * @return a new {@code BigDecimalVector} equal to the row vector with the index {@code row}
     */
    public BigDecimalVector getRowVector(int row) {
        return new BigDecimalVector(matrix[row]);
    }

    /**
     * Sets matrix[row] to vector.getContent()
     * @param row the row wanted
     * @param vector the row vector to use
     */
    public void setRowVector(int row, BigDecimalVector vector) {
        matrix[row] = vector.getContent();
    }

    /**
     * @param column the column wanted
     * @return a new {@code BigDecimalVector} equal to the column vector with the index {@code column}
     */
    public BigDecimalVector getColumnVector(int column) {
        BigDecimalVector result = new BigDecimalVector(rows());
        for(int i = 0; i < rows(); i++) {
            result.set(i, matrix[i][column]);
        }
        return result;
    }

    /**
     * Creates a rounded version of this matrix with the given precision
     * @param precision an integer expressing to how many decimal places the rounding should be done
     * @return a new {@code BigDecimalMatrix} containing rounded values
     */
    public BigDecimalMatrix round(int precision) {
        BigDecimalMatrix result = new BigDecimalMatrix(rows(), columns());
        MathContext mc = new MathContext(Constants.MATRIX_PRECISION);
        for(int i = 0; i < rows(); i++) {
            for(int j = 0; j < columns(); j++) { // TODO: Anpassen
                result.set(i, j, new BigDecimal(matrix[i][j].multiply(BigDecimal.TEN.pow(precision)).toBigInteger()).divide(BigDecimal.TEN.pow(precision), mc));
            }
        }
        return result;
    }

    /**
     * Creates a transposed version of this matrix where result.matrix[i][j] = this.matrix[j][i]
     * @return a transposed version of this matrix
     */
    public BigDecimalMatrix transpose() {
        BigDecimalMatrix result = new BigDecimalMatrix(columns(), rows());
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
    private BigDecimalMatrix getCounter() {
        return scale(new BigInteger("-1"));
    }

    /**
     * Creates a new matrix with the result of the addition of this and other
     * @param other a {@code BigDecimalMatrix} with the same dimensions as this one
     * @return a new {@code BigDecimalMatrix} containing this - other
     * @throws ArithmeticException in case of a dimension mismatch
     */
    public BigDecimalMatrix add(BigDecimalMatrix other) {
        if((rows() != other.rows()) || (columns() != other.columns())) throw new ArithmeticException(
                "Matrix dimension mismatch: " + rows() + "x" + columns() + " != " + other.rows() + "x" + other.columns());
        BigDecimal[][] result = new BigDecimal[rows()][columns()];
        for(int i = 0; i < rows(); i++) {
            for(int j = 0; j < columns(); j++) {
                result[i][j] = matrix[i][j].add(other.get(i, j));
            }
        }
        return new BigDecimalMatrix(result) ;
    }

    /**
     * Calls this.add(other.getCounter())
     * @param other the other matrix with the same dimensions as this one
     * @return a new matrix containing this - other
     * @throws ArithmeticException in case of a dimension mismatch
     */
    public BigDecimalMatrix subtract(BigDecimalMatrix other) {
        return this.add(other.getCounter());
    }

    /**
     * Creates a scaled version of this matrix
     * @param scalar how much this matrix should be scaled
     * @return a scaled version of this matrix
     */
    public BigDecimalMatrix scale(BigInteger scalar) {
        BigDecimal[][] result = new BigDecimal[rows()][columns()];
        for(int i = 0; i < rows(); i++) {
            for(int j = 0; j < columns(); j++) {
                result[i][j] = matrix[i][j].multiply(new BigDecimal(scalar));
            }
        }
        return new BigDecimalMatrix(result);
    }

    /**
     * Creates a scaled version of this matrix
     * @param scalar how much this matrix should be scaled
     * @return a scaled version of this matrix
     */
    public BigDecimalMatrix scale(BigDecimal scalar) {
        BigDecimal[][] result = new BigDecimal[rows()][columns()];
        for(int i = 0; i < rows(); i++) {
            for(int j = 0; j < columns(); j++) {
                result[i][j] = matrix[i][j].multiply(scalar);
            }
        }
        return new BigDecimalMatrix(result);
    }

    /**
     * Multiplies this and another matrix and creates a fresh matrix containing the result
     * @param other another matrix where other.rows() == this.columns()
     * @return the matrix product of this and other in a new matrix
     */
    public BigDecimalMatrix multiply(BigDecimalMatrix other) {
        if((columns() != other.rows())) throw new ArithmeticException(
                "Matrix dimension mismatch: a.columns():" + columns() + " != b.rows():" + other.rows());
        BigDecimalMatrix result = new BigDecimalMatrix(rows(), other.columns());
        for(int i = 0; i < rows(); i++) {
            for(int j = 0; j < other.columns(); j++) {
                BigDecimal sum = BigDecimal.ZERO;
                for(int k = 0; k < columns(); k++) {
                    sum = sum.add(get(i, k).multiply(other.get(k, j)));
                }
                result.set(i, j, sum);
            }
        }
        return result;
    }

    /**
     * Inverts a n x n matrix using the Gauss-Jordan algorithm.
     * The code was generated by ChatGPT, but corrected by myself
     * @return the inverse of this matrix
     * @throws ArithmeticException if rows() != columns() or if this matrix is singular
     */
    @Generated("ChatGPT")
    public BigDecimalMatrix getInverse() {
        if (rows() != columns()) throw new ArithmeticException("Matrix must be square");
        MathContext mc = new MathContext(Constants.MATRIX_PRECISION);

        // Arbeitskopie A
        BigDecimal[][] aContent = new BigDecimal[rows()][rows()];
        for (int r = 0; r < rows(); r++) {
            for (int c = 0; c < rows(); c++) {
                aContent[r][c] = this.get(r, c);
            }
        }
        // Einheitsmatrix
        BigDecimal[][] invContent = new BigDecimal[rows()][rows()];
        for (int i = 0; i < rows(); i++) {
            for (int j = 0; j < rows(); j++) {
                invContent[i][j] = (i == j) ? BigDecimal.ONE : BigDecimal.ZERO;
            }
        }

        for (int col = 0; col < rows(); col++) {
            // === 1. Pivot bestimmen ===
            int pivotRow = col;
            BigDecimal pivotAbs = aContent[col][col].abs();

            for (int r = col + 1; r < rows(); r++) {
                BigDecimal abs = aContent[r][col].abs();
                if (abs.compareTo(pivotAbs) > 0) {
                    pivotAbs = abs;
                    pivotRow = r;
                }
            }
            if (pivotAbs.compareTo(BigDecimal.ZERO) == 0) {
                throw new ArithmeticException("Matrix is singular");
            }
            // === 2. Pivot-Zeile tauschen ===
            if (pivotRow != col) {
                swapRows(aContent, col, pivotRow);
                swapRows(invContent, col, pivotRow);
            }
            // === 3. Pivotzeile normieren ===
            BigDecimal pivot = aContent[col][col];
            for (int c = 0; c < rows(); c++) {
                aContent[col][c] = aContent[col][c].divide(pivot, mc);
                invContent[col][c] = invContent[col][c].divide(pivot, mc);
            }
            // === 4. Spalte in allen anderen Zeilen eliminieren ===
            for (int r = 0; r < rows(); r++) {
                if (r == col) continue;
                BigDecimal factor = aContent[r][col];
                if (factor.compareTo(BigDecimal.ZERO) == 0) continue;
                for (int c = 0; c < rows(); c++) {
                    aContent[r][c] = aContent[r][c].subtract(
                            factor.multiply(aContent[col][c], mc), mc
                    );
                    invContent[r][c] = invContent[r][c].subtract(
                            factor.multiply(invContent[col][c], mc), mc
                    );
                }
            }
        }
        return new BigDecimalMatrix(invContent);
    }

    /**
     * Swaps two rows of a matrix, only used locally and in test
     * @param m the matrix
     * @param row1 the first row
     * @param row2 the second row
     */
    @Generated("ChatGPT")
    public void swapRows(BigDecimal[][] m, int row1, int row2) {
        if(row1 == row2) return;
        BigDecimal[] temp = m[row1];
        m[row1] = m[row2];
        m[row2] = temp;
    }

    /**
     * Creates a {@code BigDecimalMatrix} of size rows x columns filled with random values between min (inclusive) and max (exclusive)
     * @param rows the number of rows the target matrix should have
     * @param columns the number of columns the target matrix should have
     * @param min the min value for the filled matrix
     * @param max the max value for the filled matrix
     * @return a {@code BigDecimalMatrix} filled with random values
     */
    public static BigDecimalMatrix createRandom(int rows, int columns, BigInteger min, BigInteger max) {
        BigDecimal[][] result = new BigDecimal[rows][columns];
        for(int i = 0; i < rows; i++) {
            for(int j = 0; j < columns; j++) {
                result[i][j] = new BigDecimal(RandomnessManager.getRandomNumber(min, max));
            }
        }
        return new BigDecimalMatrix(result);
    }

    /**
     * Calculates the difference between this and other and rounds it using Constants.MATRIX_EQUALS_PRECISION
     * @param other a BigDecimalMatrix with the same dimensions as this
     * @return true if the content of the matrices is equal after rounding.
     * false if the matrix dimensions differ or if they are not approximately equal
     */
    public boolean approximatelyEquals(BigDecimalMatrix other) {
        return approximatelyEquals(other, Constants.MATRIX_EQUALS_PRECISION);
    }

    /**
     * Calculates the difference between this and other and rounds it using the given precision
     * @param other a BigDecimalMatrix with the same dimensions as this
     * @param precision the precision for which to compare the matrices
     * @return true if the content of the matrices is equal after rounding.
     * false if the matrix dimensions differ or if they are not approximately equal
     */
    public boolean approximatelyEquals(BigDecimalMatrix other, int precision) {
        if(rows() != other.rows() || columns() != other.columns()) return false;
        BigDecimalMatrix difference = subtract(other); // sollte ziemlich klein sein
        difference = difference.round(precision);
        return new BigDecimalMatrix(rows(), columns()).equals(difference);
    }

    @Override
    public boolean equals(Object o) {
        if(!(o instanceof BigDecimalMatrix other)) return false;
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
