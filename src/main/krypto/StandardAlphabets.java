package main.krypto;

import java.math.BigInteger;

public class StandardAlphabets {

    private static final char[] binary = {'0', '1'};
    private static final char[] binaryX = {'x', '0', '1'};
    private static final char[] decimal = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9'};
    private static final char[] hex = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};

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
