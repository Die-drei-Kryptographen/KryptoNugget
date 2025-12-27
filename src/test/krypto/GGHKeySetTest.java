package test.krypto;

import main.krypto.GGHKeySet;
import main.math.BigDecimalMatrix;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class GGHKeySetTest {

    @Test
    public void testGGHKeySet() {
        BigDecimalMatrix u3 = BigDecimalMatrix.getUnitMatrix(3);
        GGHKeySet keySet0 = new GGHKeySet(u3, u3, u3);
        String expectedToString = "GGHKeySet [\n" +
                "publicKey=(\n" +
                "{{1, 0, 0},\n" +
                "{0, 1, 0},\n" +
                "{0, 0, 1}}),\n" +
                "privateKey=(\n" +
                "{{1, 0, 0},\n" +
                "{0, 1, 0},\n" +
                "{0, 0, 1}},\n" +
                "{{1, 0, 0},\n" +
                "{0, 1, 0},\n" +
                "{0, 0, 1}})]";

        Assertions.assertEquals(u3, keySet0.getPublicKey());
        Assertions.assertEquals(u3, keySet0.getPrivateKey().getKey());
        Assertions.assertEquals(u3, keySet0.getPrivateKey().getValue());
        Assertions.assertEquals(expectedToString, keySet0.toString());
    }
}
