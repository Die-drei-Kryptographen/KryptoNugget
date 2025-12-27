package test.krypto;

import main.krypto.Alphabet;
import main.krypto.RSA;
import main.krypto.RSAKeyGenerator;
import main.krypto.RSAKeySet;
import org.junit.Assert;
import org.junit.jupiter.api.Assertions;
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
        BigInteger num = new BigInteger("123");
        BigInteger encrypted = RSA.encryptNumber(num, keySet.getPublicKey());
        BigInteger decrypted = RSA.decryptNumber(encrypted, keySet.getPrivateKey());
        Assert.assertEquals(num, decrypted);
    }

    @Test
    public void ensureAlphabetsCanBeAddedAndRetrieved() {
        char[] ternary = new char[]{'0', '1', '2'};
        String octal = "01234567";

        RSA.addAlphabet("ternary", ternary);
        RSA.addAlphabet("octal", octal);
        Alphabet t = RSA.getAlphabet("ternary");
        Alphabet o = RSA.getAlphabet("octal");

        Assertions.assertEquals(3, t.size());
        Assertions.assertEquals('0', t.getFirstChar());
        Assertions.assertTrue(t.isValid());
        Assertions.assertTrue(t.containsChar('0'));
        Assertions.assertTrue(t.containsChar('1'));
        Assertions.assertTrue(t.containsChar('2'));
        Assertions.assertFalse(t.containsChar('3'));
        Assertions.assertEquals("[0, 1, 2]", t.toString());

        Assertions.assertEquals(8, o.size());
        Assertions.assertTrue(o.isValid());
        Assertions.assertEquals("[0, 1, 2, 3, 4, 5, 6, 7]", o.toString());
    }
}
