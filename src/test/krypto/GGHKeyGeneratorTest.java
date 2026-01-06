package test.krypto;

import main.RandomnessManager;
import main.krypto.GGHKeyGenerator;
import main.krypto.GGHKeySet;
import main.math.BigDecimalMatrix;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class GGHKeyGeneratorTest {

    @Test
    public void ensureGeneratedKeySetIsFilled() {
        RandomnessManager.resetCentralCounter();
        GGHKeySet keySet = GGHKeyGenerator.generate(2, BigInteger.TWO, 2, 10, new int[]{-3, -2, -1, 1, 2, 3});
        BigDecimalMatrix z2 = new BigDecimalMatrix(2);

        Assertions.assertNotEquals(z2, keySet.getPublicKey());
        Assertions.assertNotEquals(z2, keySet.getPrivateKey().getKey());
        Assertions.assertNotEquals(z2, keySet.getPrivateKey().getValue());

    }

    @Test
    public void ensureGeneratedKeySetIsFilledWithWhenGeratingWithMaxK() {
        RandomnessManager.resetCentralCounter();
        GGHKeySet keySet = GGHKeyGenerator.generate(2, BigInteger.TWO, 2, 10, 3);
        BigDecimalMatrix z2 = new BigDecimalMatrix(2);

        Assertions.assertNotEquals(z2, keySet.getPublicKey());
        Assertions.assertNotEquals(z2, keySet.getPrivateKey().getKey());
        Assertions.assertNotEquals(z2, keySet.getPrivateKey().getValue());

    }
}
