package test.krypto;

import main.krypto.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class StandardAlphabetsTest {

    @Test
    public void testBinary() {
        StandardAlphabets.addStandardAlphabets();

        RSAKeySet keySetBinary = RSAKeyGenerator.generate(new BigInteger("69"), 16, 40);
        if(keySetBinary.isEmpty()) Assertions.fail();
        String message = "101010100101";
        String encrypted = RSA.encrypt(message, "binary", keySetBinary.getPublicKey());
        String decrypted = RSA.decrypt(encrypted, "binary", keySetBinary.getPrivateKey());

        Assertions.assertNotEquals(message, encrypted);
        Assertions.assertEquals(message, RSA.stripPaddingFromMessage(decrypted, "binary"));
    }

    @Test
    public void testHex() {
        StandardAlphabets.addStandardAlphabets();

        RSAKeySet keySetHex = RSAKeyGenerator.generate(new BigInteger("69"), 32, 40);
        if(keySetHex.isEmpty()) Assertions.fail();
        String message = "159ac986d15ffa";
        String encrypted = RSA.encrypt(message, "hex", keySetHex.getPublicKey());
        String decrypted = RSA.decrypt(encrypted, "hex", keySetHex.getPrivateKey());

        Assertions.assertNotEquals(message, encrypted);
        Assertions.assertEquals(message, RSA.stripPaddingFromMessage(decrypted, "hex"));
    }

    @Test
    public void testAscii() {
        StandardAlphabets.addStandardAlphabets();

        RSAKeySet keySetAscii = RSAKeyGenerator.generate(new BigInteger("69"), 128, 40);
        if(keySetAscii.isEmpty()) Assertions.fail();
        String message = "Hello World!";
        String encrypted = RSA.encrypt(message, "ascii", keySetAscii.getPublicKey());
        String decrypted = RSA.decrypt(encrypted, "ascii", keySetAscii.getPrivateKey());

        Assertions.assertNotEquals(message, encrypted);
        Assertions.assertEquals(message, RSA.stripPaddingFromMessage(decrypted, "ascii"));
    }

    @Test
    public void testUtf16() {
        StandardAlphabets.addStandardAlphabets();

        RSAKeySet keySetUtf16 = RSAKeyGenerator.generate(new BigInteger("69"), 256, 40);
        if(keySetUtf16.isEmpty()) Assertions.fail();
        String message = "\u042F \u043B\u044E\u0431\u043B\u044E \u0441\u0438\u0441\u043A\u0438.";
        String encrypted = RSA.encrypt(message, "utf16", keySetUtf16.getPublicKey());
        String decrypted = RSA.decrypt(encrypted, "utf16", keySetUtf16.getPrivateKey());

        Assertions.assertNotEquals(message, encrypted);
        Assertions.assertEquals(message, RSA.stripPaddingFromMessage(decrypted, "utf16"));

        message = "\u96FB\u8ECA\u304C\u5927\u597D\u304D\uD83D\uDE00\uD83D\uDE02\uD83D\uDC4D\uD83E\uDDD0";
        encrypted = RSA.encrypt(message, "utf16", keySetUtf16.getPublicKey());
        decrypted = RSA.decrypt(encrypted, "utf16", keySetUtf16.getPrivateKey());

        Assertions.assertNotEquals(message, encrypted);
        Assertions.assertEquals(message, RSA.stripPaddingFromMessage(decrypted, "utf16"));
    }

    @Test
    public void ensureInvalidAlphabetsAreDetected() {
        Alphabet alphabet = new Alphabet(new char[]{'a', 'a'});

        Assertions.assertFalse(alphabet.isValid());
    }
}
