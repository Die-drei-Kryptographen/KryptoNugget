package test.krypto;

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
}
