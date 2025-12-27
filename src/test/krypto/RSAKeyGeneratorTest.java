package test.krypto;

import main.krypto.RSAKeyGenerator;
import main.krypto.RSAKeySet;
import main.krypto.RSAPrivateKey;
import main.krypto.RSAPublicKey;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class RSAKeyGeneratorTest {

    @Test
    public void ensureKeySetIsFilled() {
        RSAKeySet keySet = RSAKeyGenerator.generate(2048, 40);
        Assertions.assertNotNull(keySet.getPublicKey());
        Assertions.assertNotNull(keySet.getPrivateKey());
        Assertions.assertNotNull(keySet.getPublicKey().getN());
        Assertions.assertNotNull(keySet.getPublicKey().getE());
        Assertions.assertNotNull(keySet.getPrivateKey().getN());
        Assertions.assertNotNull(keySet.getPrivateKey().getD());
        Assertions.assertNotEquals(0, keySet.getPublicKey().getN().compareTo(BigInteger.ZERO));
        Assertions.assertNotEquals(0, keySet.getPublicKey().getE().compareTo(BigInteger.ZERO));
        Assertions.assertNotEquals(0, keySet.getPrivateKey().getN().compareTo(BigInteger.ZERO));
        Assertions.assertNotEquals(0, keySet.getPrivateKey().getD().compareTo(BigInteger.ZERO));
    }

    /**
     * Checks if e and d are smaller than n, does NOT check if d*e = 1 mod phi because phi does not exist anymore
     */
    @Test
    public void ensureKeySetIsValid() {
        RSAKeySet keySet = RSAKeyGenerator.generate(2048, 40);
        RSAPublicKey publicKey = keySet.getPublicKey();
        RSAPrivateKey privateKey = keySet.getPrivateKey();
        Assertions.assertEquals(1, publicKey.getN().compareTo(publicKey.getE())); // n > e
        Assertions.assertEquals(1, privateKey.getN().compareTo(privateKey.getD())); // n > d
    }

    @Test
    public void ensureKeySetIsEmptyWhenBitsTooSmall() {
        RSAKeySet keySet = RSAKeyGenerator.generate(2, 40); // keine primzahlen in [0, 1]
        RSAKeySet keySet1 =  RSAKeyGenerator.generate(4, 40); // nur eine primzahl in [2, 3]

        Assertions.assertTrue(keySet.isEmpty());
        Assertions.assertTrue(keySet1.isEmpty());
    }

    @Test
    public void ensureKeySetIsEmptyWhenBitsTooSmallWithSeed() {
        RSAKeySet keySet = RSAKeyGenerator.generate(new BigInteger("42"), 2, 40); // keine primzahlen in [0, 1]
        RSAKeySet keySet1 =  RSAKeyGenerator.generate(new BigInteger("42"), 4, 40); // nur eine primzahl in [2, 3]

        Assertions.assertTrue(keySet.isEmpty());
        Assertions.assertTrue(keySet1.isEmpty());
    }

    @Test
    public void ensureKeySetIsEmptyWhenBitsUneven() {
        RSAKeySet keySet = RSAKeyGenerator.generate(5, 40);
        Assertions.assertTrue(keySet.isEmpty());
    }

    @Test
    public void ensureKeyGenerationWorksForSixBits() {
        RSAKeySet keySet = RSAKeyGenerator.generate(6, 40);
        Assertions.assertFalse(keySet.isEmpty());
    }
}
