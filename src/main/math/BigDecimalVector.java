package main.math;

import main.Constants;
import main.RandomnessManager;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.List;

public class BigDecimalVector {

    private final BigDecimal[] content;

    /**
     * Creates a vector with the given list of BigDecimals
     * @param list a List containing BigDecimals
     */
    public BigDecimalVector(List<BigDecimal> list) {
        content = new BigDecimal[list.size()];
        for(int i = 0; i < content.length; i++) {
            content[i] = list.get(i);
        }
    }

    /**
     * Creates a vector with the given array of BigDecimals
     * @param content a BigDecimal[]
     */
    public BigDecimalVector(BigDecimal[] content) {
        this.content = content;
    }

    /**
     * Creates a vector with a given size and initializes it with BigDecimal.ZERO
     * @param size the desired size of the vector
     */
    public BigDecimalVector(int size) {
        content = new BigDecimal[size];
        for(int i = 0; i < size; i++) {
            content[i] = BigDecimal.ZERO;
        }
    }

    /**
     * @return the content of the vector as an BigDecimal[]
     */
    public BigDecimal[] getContent() {
        return content.clone();
    }

    /**
     * @return the size of the Vector: content.length
     */
    public int size() {
        return content.length;
    }

    /**
     * Converts this vector into a BigIntegerVector with the values rounded down
     * @return a BigIntegerVector with the same values but rounded down
     */
    public BigIntegerVector toBigIntegerVector() {
        BigInteger[] newContent = new BigInteger[content.length];
        for(int i = 0; i < content.length; i++) {
            newContent[i] = content[i].toBigInteger();
        }
        return new BigIntegerVector(newContent);
    }

    /**
     * Calculates the norm of the vector using Constant.NORM_PRECISION as the precision for BigDecimal.sqrt()
     * @return the norm of the vector: sqrt(content[0]^2...content[size()-1]^2)
     */
    public BigDecimal norm() {
        BigDecimal sum = BigDecimal.ZERO;
        for(int i = 0; i < size(); i++) {
            sum = sum.add(content[i].multiply(content[i]));
        }
        MathContext mc = new MathContext(Constants.NORM_PRECISION);
        return sum.sqrt(mc);
    }

    public BigDecimalVector normalize() {
        MathContext mc = new MathContext(Constants.NORM_PRECISION);
        return scale(BigDecimal.ONE.divide(norm(), mc));
    }

    public BigDecimalVector round() {
        round(Constants.ROUND_PRECISION);
        return this;
    }

    // TODO: Dokumentieren
    public void round(int n) {
        MathContext mc = new MathContext(n);
        for(int i = 0; i < content.length; i++) {
            BigDecimal tmp = content[i].multiply(BigDecimal.TEN.pow(n));
            tmp = new BigDecimal(tmp.toBigInteger());
            content[i] = tmp.divide(BigDecimal.TEN.pow(n), mc);
        }
    }

    public BigDecimalVector roundToIntegers() {
        for(int i = 0; i < content.length; i++) {
            if(content[i].abs().compareTo(BigDecimal.ONE) < 0) {
                boolean negativ = content[i].compareTo(BigDecimal.ZERO) < 0;
                content[i] = content[i].abs();
                content[i] = (content[i].compareTo(new BigDecimal(0.5)) < 0) ? BigDecimal.ZERO : BigDecimal.ONE;
                content[i] = negativ ? content[i].negate() : content[i];
                continue;
            }
            int n = content[i].toBigInteger().abs().toString().length();
            MathContext mc = new MathContext(n);
            BigDecimal tmp = content[i].multiply(BigDecimal.TEN.pow(n));
            tmp = new BigDecimal(tmp.toBigInteger());
            content[i] = tmp.divide(BigDecimal.TEN.pow(n), mc);
        }
        return this;
    }

    public void set(int index, BigDecimal value) {
        content[index] = value;
    }

    public BigDecimal get(int index) {
        return content[index];
    }

    /**
     * @return -1 * this
     */
    public BigDecimalVector getCounter() {
        return scale(new BigDecimal("-1"));
    }

    /**
     * Creates a new vector with each component equal to the sum of this and other vector
     * @param other another vector with the same size
     * @return a new vector with each component equal to the sum of both vectors
     * @throws ArithmeticException if this.size() != other.size()
     */
    public BigDecimalVector add(BigDecimalVector other) {
        if(size() != other.size()) throw new ArithmeticException("Vector size mismatch: " + size() + " != " + other.size());
        BigDecimalVector sum = new BigDecimalVector(size());
        for(int i = 0; i < size(); i++) {
            sum.set(i, content[i].add(other.get(i)));
        }
        return sum;
    }

    /**
     * Calls this.add(other.getCounter())
     * @param other another vector with the same size
     * @return a new vector with each component equal to this.content[i] - other.content[i]
     * @throws ArithmeticException if this.size() != other.size()
     */
    public BigDecimalVector subtract(BigDecimalVector other) {
        return this.add(other.getCounter());
    }

    /**
     * Creates a new vector equal to this scaled by the scalar
     * @param scalar a BigDecimal
     * @return a new vector with each component equal to scalar * content[i]
     */
    public BigDecimalVector scale(BigDecimal scalar) {
        BigDecimalVector scaled = new BigDecimalVector(size());
        for(int i = 0; i < size(); i++) {
            scaled.set(i, scalar.multiply(content[i]));
        }
        return scaled;
    }

    /**
     * Calculates the dot product of this * other
     * @param other a BigIntegerVector with the same size
     * @return BigInteger containing the value of the dot product
     * @throws ArithmeticException if this.size() != other.size()
     */
    public BigDecimal dotProduct(BigDecimalVector other) {
        if(size() != other.size()) throw new ArithmeticException("Vector size mismatch: " + size() + " != " + other.size());
        BigDecimal result = BigDecimal.ZERO;
        for(int i = 0; i < size(); i++) {
            result = result.add(content[i].multiply(other.get(i)));
        }
        return result;
    }

    /**
     * Calculates the cross product of this x other.
     * Only defined for vectors with size 3!
     * @param other a BigIntegerVector of size 3
     * @return a new BigIntegerVector of size 3 orthogonal to the plane created by both vectors
     * @throws ArithmeticException if one or both vectors have a size != 3
     */
    public BigDecimalVector crossProduct(BigDecimalVector other) {
        if(size() != 3 || other.size() != 3) throw new ArithmeticException("At least one of the vectors has a size != 3");
        BigDecimalVector result = new BigDecimalVector(3);
        for(int i = 0; i < size(); i++) {
            result.set(i, get((i + 1) % 3).multiply(other.get((i + 2) % 3))
                    .subtract(get((i + 2) % 3).multiply(other.get((i + 1) % 3))));
        }
        return result;
    }

    /**
     * Creates a new BigDecimalVector filled with random values
     * @param dimensions the dimensions of the vector
     * @param min the lower bound (inclusive)
     * @param max the upper bound (exclusive)
     * @return
     */
    public static BigDecimalVector createRandom(int dimensions, BigDecimal min, BigDecimal max) {
        BigDecimal[] result = new BigDecimal[dimensions];
        for(int i = 0; i < dimensions; i++) {
            result[i] = RandomnessManager.getRandomNumber(min, max);
        }
        return new BigDecimalVector(result);
    }

    /**
     * Creates a new BigDecimalVector filled with random values
     * @param dimensions the dimensions of the vector
     * @param min the lower bound (inclusive)
     * @param max the upper bound (exclusive)
     * @return
     */
    public static BigDecimalVector createRandom(int dimensions, BigInteger min, BigInteger max) {
        BigDecimal[] result = new BigDecimal[dimensions];
        for(int i = 0; i < dimensions; i++) {
            result[i] = new BigDecimal(RandomnessManager.getRandomNumber(min, max));
        }
        return new BigDecimalVector(result);
    }

    @Override
    public boolean equals(Object o) {
        if(!(o instanceof BigDecimalVector other)) return false;
        if(size() != other.size()) return false;
        for(int i = 0; i < size(); i++) {
            if(content[i].compareTo(other.get(i)) != 0) return false;
        }
        return true;
    }

    @Override
    public String toString() {
        String result = "{";
        for(int i = 0; i < size(); i++) {
            result += content[i].toString();
            if(i != size() - 1) result += ", ";
        }
        return result + "}";
    }
}
