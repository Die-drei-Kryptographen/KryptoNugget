package test.krypto;

import main.krypto.Alphabet;
import main.krypto.RSA;
import main.krypto.RSAKeyGenerator;
import main.krypto.RSAKeySet;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

public class RSATest {

    @Test
    public void ensurePaddingIsDone() {
        char[] chars = {'x', '0', '1'};
        RSA.addAlphabet("binary", chars);
        RSAKeySet keySet = RSAKeyGenerator.generate(16, 40); // 8 bit gehen auch, aber nicht wenn alle tests laufen???
        String a = RSA.encrypt("xxxxxx011", "binary", keySet.getPublicKey());
        String b = RSA.encrypt("011", "binary", keySet.getPublicKey());
        assertEquals(a, b);
    }

    @Test
    public void ensureDecryptionIsInvalidIfWrongLength() {
        char[] chars = {'x', '0', '1'};
        RSA.addAlphabet("binary", chars);
        RSAKeySet keySet = RSAKeyGenerator.generate(16, 40);
        String text = "xxxxxxxx1";
        String encrypted = RSA.encrypt(text, "binary", keySet.getPublicKey());
        String decrypted = RSA.decrypt(encrypted.substring(0, 2), "binary", keySet.getPrivateKey());

        assertEquals("Der eingegebene Text ist ungültig", decrypted);
    }

    @Test
    public void ensureDecryptionResultsInOriginalMessage() {
        char[] chars = {'x', '0', '1'};
        RSA.addAlphabet("binary", chars);
        RSAKeySet keySet = RSAKeyGenerator.generate(16, 40);
        String text = "xxxxxxxx1";
        String encrypted = RSA.encrypt(text, "binary", keySet.getPublicKey());
        String decrypted = RSA.decrypt(encrypted, "binary", keySet.getPrivateKey());

        assertEquals(text, decrypted);
    }

    @Test
    public void ensureDecryptionOfNumbersResultsInOriginalNumber() {
        RSAKeySet keySet = RSAKeyGenerator.generate(64, 40);

        BigInteger num = new BigInteger("123");
        BigInteger encrypted = RSA.encryptNumber(num, keySet.getPublicKey());
        BigInteger decrypted = RSA.decryptNumber(encrypted, keySet.getPrivateKey());

        assertEquals(num, decrypted);
    }

    @Test
    public void ensureAlphabetsCanBeAddedAndRetrieved() {
        char[] ternary = new char[]{'0', '1', '2'};
        String octal = "01234567";

        RSA.addAlphabet("ternary", ternary);
        RSA.addAlphabet("octal", octal);

        Alphabet t = RSA.getAlphabet("ternary");
        Alphabet o = RSA.getAlphabet("octal");

        assertEquals(3, t.size());
        assertEquals('0', t.getFirstChar());
        assertTrue(t.isValid());
        assertTrue(t.containsChar('0'));
        assertTrue(t.containsChar('1'));
        assertTrue(t.containsChar('2'));
        assertFalse(t.containsChar('3'));
        assertEquals("[0, 1, 2]", t.toString());

        assertEquals(8, o.size());
        assertTrue(o.isValid());
        assertEquals("[0, 1, 2, 3, 4, 5, 6, 7]", o.toString());
    }
}
