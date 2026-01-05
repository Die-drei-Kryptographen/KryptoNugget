package test.krypto;

import main.RandomnessManager;
import main.krypto.GGH;
import main.krypto.GGHKeyGenerator;
import main.krypto.GGHKeySet;
import main.math.BigDecimalVector;
import main.math.BigIntegerVector;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.BigInteger;

public class GGHTest {

    @Test
    public void ensureGGHWorksForKnownValues() {
        final int defaultDimensions = 3, defaultT = 1000, defaultX = 20;
        final BigInteger defaultB = new BigInteger("3");
        final int[] defaultK = new int[]{-3, -2, -1, 1, 2, 3};

        BigIntegerVector v = new BigIntegerVector(new BigInteger[]{new BigInteger("1"), new BigInteger("2"), new BigInteger("3")});
        GGHKeySet keySet = GGHKeyGenerator.generate(v.size(), defaultB, defaultT, defaultX, defaultK);
        BigIntegerVector e = GGH.encrypt(v, keySet);
        BigIntegerVector d = GGH.decrypt(e, keySet);

        Assertions.assertNotEquals(v, e);
        Assertions.assertEquals(v, d);
    }

    @Test
    public void ensureGGHWorksForRandomValues() {
        for(int i = 0; i < 10; i++) {
            int n = RandomnessManager.getRandomInt(2, 10); // Dimensionen
            int t = RandomnessManager.getRandomInt(2, 100); // Anzahl unimodularer Matrizen
            int x = RandomnessManager.getRandomInt(n, n * n + 10); // Anzahl Durchläufe für eine unimodulare Matrix
            BigInteger b = RandomnessManager.getRandomNumber(BigInteger.ONE, new BigInteger("10"));
            int maxK = RandomnessManager.getRandomInt(2, 10);
            int[] k = new int[2 * maxK];
            for(int j = maxK - 1; j >= 0; j--) {
                k[maxK + maxK - j - 1] = maxK - j;
                k[j] = -(maxK - j);
            }

            BigIntegerVector v = BigDecimalVector.createRandom(n, BigDecimal.ONE, BigDecimal.TEN).toBigIntegerVector();
            GGHKeySet keySet = GGHKeyGenerator.generate(n, b, t, x, k);
            BigIntegerVector e = GGH.encrypt(v, keySet);
            BigIntegerVector d = GGH.decrypt(e, keySet);

            Assertions.assertNotEquals(v, e);
            Assertions.assertEquals(v, d);
        }
    }

    @Test
    public void encrypt_dimensionMismatch_throwsArithmeticException() {
        final int defaultT = 10, defaultX = 5;
        final BigInteger defaultB = new BigInteger("3");
        final int[] defaultK = new int[]{-1, 1};

        // KeySet für Dimension 3
        GGHKeySet keySet = GGHKeyGenerator.generate(3, defaultB, defaultT, defaultX, defaultK);

        // Vektor hat falsche Dimension (2 statt 3)
        BigIntegerVector wrongVector = new BigIntegerVector(new BigInteger[]{
                BigInteger.ONE, BigInteger.TWO
        });

        Assertions.assertThrows(ArithmeticException.class, () -> GGH.encrypt(wrongVector, keySet));
    }

    @Test
    public void decrypt_dimensionMismatch_throwsArithmeticException() {
        final int defaultT = 10, defaultX = 5;
        final BigInteger defaultB = new BigInteger("3");
        final int[] defaultK = new int[]{-1, 1};

        // KeySet für Dimension 3
        GGHKeySet keySet = GGHKeyGenerator.generate(3, defaultB, defaultT, defaultX, defaultK);

        // "Cipher"-Vektor hat falsche Dimension (4 statt 3)
        BigIntegerVector wrongCipherVector = new BigIntegerVector(new BigInteger[]{
                BigInteger.ONE, BigInteger.TWO, BigInteger.TEN, BigInteger.ZERO
        });

        Assertions.assertThrows(ArithmeticException.class, () -> GGH.decrypt(wrongCipherVector, keySet));
    }

}
