package main.krypto;

import java.math.BigInteger;

public class StandardAlphabets {

    private static final char[] binary = {'0', '1'};
    private static final char[] binaryX = {'x', '0', '1'};
    private static final char[] decimal = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9'};
    private static final char[] hex = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};

    public static void main(String[] args) {
        addStandardAlphabets();

        RSAKeySet keySetBinary = RSAKeyGenerator.generate(new BigInteger("69"), 8, 40);
        if(keySetBinary.isEmpty()) return;
        System.out.println(keySetBinary);
        String message = "0101010100101";
        System.out.println(message);
        String encrypted = RSA.encrypt(message, "binary", keySetBinary.getPublicKey());
        System.out.println(encrypted);
        String decrypted = RSA.decrypt(encrypted, "binary", keySetBinary.getPrivateKey());
        System.out.println(decrypted);

        RSAKeySet keySetHex = RSAKeyGenerator.generate(new BigInteger("69"), 32, 40);
        if(keySetHex.isEmpty()) return;
        System.out.println(keySetHex);
        message = "159ac986d15ffa";
        System.out.println(message);
        encrypted = RSA.encrypt(message, "hex", keySetHex.getPublicKey());
        System.out.println(encrypted);
        decrypted = RSA.decrypt(encrypted, "hex", keySetHex.getPrivateKey());
        System.out.println(decrypted);

        RSAKeySet keySetAscii = RSAKeyGenerator.generate(new BigInteger("69"), 128, 40);
        if(keySetAscii.isEmpty()) return;
        System.out.println(keySetAscii);
        message = "Hello World!";
        System.out.println(message);
        encrypted = RSA.encrypt(message, "ascii", keySetAscii.getPublicKey());
        System.out.println(encrypted);
        decrypted = RSA.decrypt(encrypted, "ascii", keySetAscii.getPrivateKey());
        System.out.println(decrypted);

        RSAKeySet keySetUtf16 = RSAKeyGenerator.generate(new BigInteger("69"), 256, 40);
        if(keySetUtf16.isEmpty()) return;
        System.out.println(keySetUtf16);
        message = "\u042F \u043B\u044E\u0431\u043B\u044E \u0441\u0438\u0441\u043A\u0438.";
        System.out.println(message);
        encrypted = RSA.encrypt(message, "utf16", keySetUtf16.getPublicKey());
        System.out.println(encrypted);
        decrypted = RSA.decrypt(encrypted, "utf16", keySetUtf16.getPrivateKey());
        System.out.println(decrypted);

        message = "\u96FB\u8ECA\u304C\u5927\u597D\u304D\uD83D\uDE00\uD83D\uDE02\uD83D\uDC4D\uD83E\uDDD0";
        System.out.println(message);
        encrypted = RSA.encrypt(message, "utf16", keySetUtf16.getPublicKey());
        System.out.println(encrypted);
        decrypted = RSA.decrypt(encrypted, "utf16", keySetUtf16.getPrivateKey());
        System.out.println(decrypted);
    }

    public static void addStandardAlphabets() {
        RSA.addAlphabet("binary", binary);
        RSA.addAlphabet("binaryX", binaryX);
        RSA.addAlphabet("decimal", decimal);
        RSA.addAlphabet("hex", hex);
        final char[] ascii = new char[256];
        for (int i = 0; i < ascii.length; i++) {
            ascii[i] = (char) i;
        }
        RSA.addAlphabet("ascii", ascii);
        final char[] utf16 = new char[65536];
        for (int i = 0; i < utf16.length; i++) {
            utf16[i] = (char) i;
            //System.out.println(utf16[i]);
        }
        RSA.addAlphabet("utf16", utf16);
    }
}
