package test.krypto;

import javafx.util.Pair;
import main.krypto.RSAKeyGenerator;
import main.krypto.RSAKeySet;
import org.junit.Assert;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class RSAKeyGeneratorTest {

    @Test
    public void ensureKeySetIsFilled() {
        RSAKeySet keySet = RSAKeyGenerator.generate(2048, 40);
        Assert.assertNotNull(keySet.getPublicKey());
        Assert.assertNotNull(keySet.getPrivateKey());
        Assert.assertNotNull(keySet.getPublicKey().getKey());
        Assert.assertNotNull(keySet.getPublicKey().getValue());
        Assert.assertNotNull(keySet.getPrivateKey().getKey());
        Assert.assertNotNull(keySet.getPrivateKey().getValue());
        Assert.assertNotEquals(0, keySet.getPublicKey().getKey().compareTo(BigInteger.ZERO));
        Assert.assertNotEquals(0, keySet.getPublicKey().getValue().compareTo(BigInteger.ZERO));
        Assert.assertNotEquals(0, keySet.getPrivateKey().getKey().compareTo(BigInteger.ZERO));
        Assert.assertNotEquals(0, keySet.getPrivateKey().getValue().compareTo(BigInteger.ZERO));
    }

    @Test
    /**
     * Checks if e and d are smaller than n, does NOT check if d*e = 1 mod phi because phi does not exist anymore
     */
    public void ensureKeySetIsValid() {
        RSAKeySet keySet = RSAKeyGenerator.generate(2048, 40);
        Pair<BigInteger, BigInteger> publicKey = keySet.getPublicKey();
        Pair<BigInteger, BigInteger> privateKey = keySet.getPrivateKey();
        Assert.assertEquals(1, publicKey.getKey().compareTo(publicKey.getValue())); // n > e
        Assert.assertEquals(1, privateKey.getKey().compareTo(privateKey.getValue())); // n > d
    }

    @Test
    public void ensureKeySetIsEmptyWhenBitsTooSmall() {
        RSAKeySet keySet = RSAKeyGenerator.generate(2, 40);
        Assert.assertTrue(keySet.isEmpty());
    }

    @Test
    public void ensureKeySetIsEmptyWhenBitsUneven() {
        RSAKeySet keySet = RSAKeyGenerator.generate(5, 40);
        Assert.assertTrue(keySet.isEmpty());
    }
}
