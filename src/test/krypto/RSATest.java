package test.krypto;

import main.krypto.RSA;
import main.krypto.RSAKeyGenerator;
import main.krypto.RSAKeySet;
import org.junit.Assert;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class RSATest {

    @Test
    public void ensurePaddingIsDone() {
        char[] chars = {'x', '0', '1'};
        RSA.addAlphabet("binary", chars);
        RSAKeySet keySet = RSAKeyGenerator.generate(8, 40);

        String a = RSA.encrypt("x011", "binary", keySet.getPublicKey());
        String b = RSA.encrypt("011", "binary", keySet.getPublicKey());
        Assert.assertEquals(a, b);
    }

    @Test
    public void ensureDecryptionResultsInOriginalMessage() {
        char[] chars = {'x', '0', '1'};
        RSA.addAlphabet("binary", chars);
        RSAKeySet keySet = RSAKeyGenerator.generate(8, 40);
        String text = "xxx1";
        String encrypted = RSA.encrypt(text, "binary", keySet.getPublicKey());
        String decrypted = RSA.decrypt(encrypted, "binary", keySet.getPrivateKey());
        Assert.assertEquals(text, decrypted);
    }

    @Test
    public void ensureDecryptionOfNumbersResultsInOriginalNumber() {
        RSAKeySet keySet = RSAKeyGenerator.generate(8, 40);
        BigInteger num = new BigInteger("123456789");
        BigInteger encrypted = RSA.encryptNumber(num, keySet.getPublicKey());
        BigInteger decrypted = RSA.decryptNumber(encrypted, keySet.getPrivateKey());
        Assert.assertEquals(num, decrypted);
    }
}
