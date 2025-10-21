package main.math;

import java.math.BigInteger;

/**
 * Implementiert den erweiterten euklidischen Algorithmus.
 * Berechnet den größten gemeinsamen Teiler (ggT) zweier Zahlen a und b
 * sowie die Koeffizienten x und y mit a*x + b*y = ggT(a, b)
 */
public class ExtendedEuclideanAlgorithm {

    /**
     * Enthält das Ergebnis des erweiterten euklidischen Algorithmus:
     * - der größte gemeinsame Teiler (gcd)
     * - die Bézout-Koeffizienten x und y
     */
    public static class Result {
        public final BigInteger gcd;
        public final BigInteger x;
        public final BigInteger y;

        public Result(BigInteger gcd, BigInteger x, BigInteger y) {
            this.gcd = gcd;
            this.x = x;
            this.y = y;
        }
    }

    /**
     * Berechnet den erweiterten euklidischen Algorithmus.
     * Liefert ggT(a, b) sowie x und y, sodass a*x + b*y = ggT(a, b)
     *
     * @param a Erste Zahl
     * @param b Zweite Zahl
     * @return Ergebnis mit ggT, x und y
     * @throws ArithmeticException falls a = 0 und b = 0 (ggT undefiniert)
     */
    public static Result compute(BigInteger a, BigInteger b) {
        // Sonderfall: ggT(0, 0) ist undefiniert
        if (a.equals(BigInteger.ZERO) && b.equals(BigInteger.ZERO)) {
            throw new ArithmeticException("ggT(0, 0) ist undefiniert.");
        }

        // Initialwerte setzen (x0, y0) = (1, 0), (x1, y1) = (0, 1)
        BigInteger x0 = BigInteger.ONE;
        BigInteger y0 = BigInteger.ZERO;
        BigInteger x1 = BigInteger.ZERO;
        BigInteger y1 = BigInteger.ONE;

        // Iterativer Algorithmus: solange b ≠ 0
        while (!b.equals(BigInteger.ZERO)) {
            // Division: a = q * b + r
            BigInteger[] divMod = a.divideAndRemainder(b);
            BigInteger q = divMod[0]; // Quotient
            BigInteger r = divMod[1]; // Rest

            // Vorbereitung für nächste Iteration
            a = b;
            b = r;

            BigInteger tempX = x1;
            BigInteger tempY = y1;

            // Update der Koeffizienten nach dem Schema
            x1 = x0.subtract(q.multiply(x1));
            y1 = y0.subtract(q.multiply(y1));

            x0 = tempX;
            y0 = tempY;
        }

        BigInteger gcd = a.abs(); // Ergebnis immer positiv zurückgeben

        return new Result(gcd, x0, y0);
    }

    /**
     * Berechnet das multiplikative Inverse von a modulo m.
     * Voraussetzung: ggT(a, m) = 1
     *
     * @param a Die Zahl, deren Inverses berechnet werden soll
     * @param m Das Modulo
     * @return Inverses von a modulo m, oder null wenn kein Inverses existiert
     */
    public static BigInteger modInverse(BigInteger a, BigInteger m) {
        Result result = compute(a, m);

        if (!result.gcd.equals(BigInteger.ONE)) {
            // Kein Inverses existiert, wenn ggT(a, m) ≠ 1
            return null;
        }

        // Das Inverse ist x mod m (positiv normiert)
        return result.x.mod(m);
    }

    /**
     * Beispielhafte Anwendung in der Konsole.
     * Kann zum Testen der Methode verwendet werden.
     */
    public static void main(String[] args) {
        BigInteger a = new BigInteger("17");
        BigInteger m = new BigInteger("43");

        Result result = compute(a, m);

        System.out.println("ggT: " + result.gcd);
        System.out.println("x: " + result.x + ", y: " + result.y);
        System.out.println("Inverse von " + a + " mod " + m + ": " + modInverse(a, m));
    }
}
