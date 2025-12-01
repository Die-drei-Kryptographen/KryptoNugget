package main.math;

import main.Constants;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.util.List;

public class BigIntegerVector {

    private final BigInteger[] content;

    /**
     * Creates a vector with the given list of BigIntegers
     * @param list a List containing BigIntegers
     */
    public BigIntegerVector(List<BigInteger> list) {
        content = new BigInteger[list.size()];
        for(int i = 0; i < content.length; i++) {
            content[i] = list.get(i);
        }
    }

    /**
     * Creates a vector with the given array of BigIntegers
     * @param content a BigInteger[]
     */
    public BigIntegerVector(BigInteger[] content) {
        this.content = content;
    }

    /**
     * Creates a vector with a given size and initializes it with BigInteger.ZERO
     * @param size the desired size of the vector
     */
    public BigIntegerVector(int size) {
        content = new BigInteger[size];
        for(int i = 0; i < size; i++) {
            content[i] = BigInteger.ZERO;
        }
    }

    /**
     * @return the content of the vector as an BigInteger[]
     */
    public BigInteger[] getContent() {
        return content.clone();
    }

    /**
     * @return the size of the Vector: content.length
     */
    public int size() {
        return content.length;
    }

    /**
     * Converts this vector into a BigDecimalVector with the same values
     * @return a BigDecimalVector with the same values
     */
    public BigDecimalVector toBigDecimalVector() {
        BigDecimal[] newContent = new BigDecimal[content.length];
        for(int i = 0; i < content.length; i++) {
            newContent[i] = new BigDecimal(content[i]);
        }
        return new BigDecimalVector(newContent);
    }

    /**
     * Calculates the norm of the vector using Constant.NORM_PRECISION as the precision for BigDecimal.sqrt()
     * @return the norm of the vector: sqrt(content[0]^2...content[size()-1]^2)
     */
    public BigDecimal norm() {
        BigInteger sum = BigInteger.ZERO;
        for(int i = 0; i < size(); i++) {
            sum = sum.add(content[i].multiply(content[i]));
        }
        BigDecimal sqrt = new BigDecimal(sum);
        MathContext mc = new MathContext(Constants.NORM_PRECISION);
        return sqrt.sqrt(mc);
    }

    public void set(int index, BigInteger value) {
        content[index] = value;
    }

    public BigInteger get(int index) {
        return content[index];
    }

    /**
     * @return -1 * this
     */
    public BigIntegerVector getCounter() {
        return scale(new BigInteger("-1"));
    }

    /**
     * Creates a new vector with each component equal to the sum of this and other vector
     * @param other another vector with the same size
     * @return a new vector with each component equal to the sum of both vectors
     * @throws ArithmeticException if this.size() != other.size()
     */
    public BigIntegerVector add(BigIntegerVector other) {
        if(size() != other.size()) throw new ArithmeticException("Vector size mismatch: " + size() + " != " + other.size());
        BigIntegerVector sum = new BigIntegerVector(size());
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
    public BigIntegerVector subtract(BigIntegerVector other) {
        return this.add(other.getCounter());
    }

    /**
     * Creates a new vector equal to this scaled by the scalar
     * @param scalar a BigInteger
     * @return a new vector with each component equal to scalar * content[i]
     */
    public BigIntegerVector scale(BigInteger scalar) {
        BigIntegerVector scaled = new BigIntegerVector(size());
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
    public BigInteger dotProduct(BigIntegerVector other) {
        if(size() != other.size()) throw new ArithmeticException("Vector size mismatch: " + size() + " != " + other.size());
        BigInteger result = BigInteger.ZERO;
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
    public BigIntegerVector crossProduct(BigIntegerVector other) {
        if(size() != 3 || other.size() != 3) throw new ArithmeticException("At least one of the vectors has a size != 3");
        BigIntegerVector result = new BigIntegerVector(3);
        for(int i = 0; i < size(); i++) {
            result.set(i, get((i + 1) % 3).multiply(other.get((i + 2) % 3))
                    .subtract(get((i + 2) % 3).multiply(other.get((i + 1) % 3))));
        }
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if(!(o instanceof BigIntegerVector other)) return false;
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
