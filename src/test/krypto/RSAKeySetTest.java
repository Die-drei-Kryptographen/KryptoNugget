package test.krypto;

import main.krypto.RSAKeySet;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class RSAKeySetTest {

    @Test
    public void testRSAKeySet() {
        RSAKeySet k0 = new RSAKeySet(BigInteger.ZERO, BigInteger.ZERO, BigInteger.ZERO);
        RSAKeySet k1 = new RSAKeySet(BigInteger.ZERO, BigInteger.ONE, BigInteger.ZERO);
        RSAKeySet k2 = new RSAKeySet(BigInteger.ONE, BigInteger.TWO, BigInteger.ONE);

        Assertions.assertTrue(k0.isEmpty());
        Assertions.assertTrue(k1.isEmpty());
        Assertions.assertFalse(k2.isEmpty());

        Assertions.assertEquals("RSAKeySet [RSAPublicKey [n=1, e=2], RSAPrivateKey [n=1, d=1]]", k2.toString());
        Assertions.assertEquals("RSAPublicKey [n=1, e=2]", k2.getPublicKey().toString());
        Assertions.assertEquals("RSAPrivateKey [n=1, d=1]", k2.getPrivateKey().toString());
    }
}
