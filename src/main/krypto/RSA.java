package main.krypto;

import javafx.util.Pair;
import main.math.FastExponentiation;

import java.math.BigInteger;
import java.util.HashMap;

public class RSA {

    private static final HashMap<String, Alphabet> alphabets = new HashMap<>();

    /**
     * Encrypts a text in a given alphabet with the given publicKey
     * @param text the text to encrypt
     * @param alphabetName a valid alphabet that has been registered before
     * @param publicKey the public key (n, e)
     * @return the encrypted text
     */
    public static String encrypt(String text, String alphabetName, Pair<BigInteger, BigInteger> publicKey) {
        String encrypted = "";
        Alphabet alphabet = alphabets.get(alphabetName);
        int blockSize = calculateBlockSize(alphabet.size(), publicKey.getKey());
        while(text.length() % blockSize != 0) {
            text = alphabet.getCharAtValue(0) + text;
        }
        for(int i = 0; i < (text.length() / blockSize); i++) {
            String block = text.substring(i * blockSize, (i + 1) * blockSize);
            BigInteger blockValue = getBlockValue(blockSize, block, alphabet);
            BigInteger cypherBlockValue = FastExponentiation.squareAndMultiplyAndMod(blockValue, publicKey.getValue(), publicKey.getKey());
            String cypherBlock = getBlockFromValue(blockSize + 1, cypherBlockValue, alphabet);
            encrypted += cypherBlock;
        }
        return encrypted;
    }

    /**
     * Decrypts a text in a given alphabet with the given publicKey
     * @param text the text to decrypt
     * @param alphabetName a valid alphabet that has been registered before
     * @param privateKey the private key (n, d)
     * @return the decrypted text
     */
    public static String decrypt(String text, String alphabetName, Pair<BigInteger, BigInteger> privateKey) {
        String decrypted = "";
        Alphabet alphabet = alphabets.get(alphabetName);
        int blockSize = calculateBlockSize(alphabet.size(), privateKey.getKey()) + 1;
        if(text.length() % blockSize != 0) return "Der eingegebene Text ist ungültig";
        for(int i = 0; i < (text.length() / blockSize); i++) {
            String cypherBlock = text.substring(i * blockSize, (i + 1) * blockSize);
            BigInteger cypherBlockValue = getBlockValue(blockSize, cypherBlock, alphabet);
            BigInteger blockValue = FastExponentiation.squareAndMultiplyAndMod(cypherBlockValue, privateKey.getValue(), privateKey.getKey());
            String block = getBlockFromValue(blockSize - 1, blockValue, alphabet);
            decrypted += block;
        }
        return decrypted;
    }

    /**
     * Encrypts a number with the given publicKey
     * @param number the number to encrypt
     * @param publicKey the public key (n, e)
     * @return the encrypted text
     */
    public static BigInteger encryptNumber(BigInteger number, Pair<BigInteger, BigInteger> publicKey) {
        String text = number + "";
        String encrypted = "";
        int blockSize = calculateBlockSize(10, publicKey.getKey());
        while(text.length() % blockSize != 0) {
            text = "0" + text;
        }
        for(int i = 0; i < (text.length() / blockSize); i++) {
            String block = text.substring(i * blockSize, (i + 1) * blockSize);
            BigInteger blockValue = new BigInteger(block);
            BigInteger cypherBlockValue = FastExponentiation.squareAndMultiplyAndMod(blockValue, publicKey.getValue(), publicKey.getKey());
            String cypherBlock = cypherBlockValue + "";
            while(cypherBlock.length() != blockSize + 1) cypherBlock = "0" + cypherBlock;
            encrypted += cypherBlock;
        }
        return new BigInteger(encrypted);
    }

    /**
     * Decrypts a number with the given publicKey
     * @param number the number to decrypt
     * @param privateKey the private key (n, d)
     * @return the decrypted text
     */
    public static BigInteger decryptNumber(BigInteger number, Pair<BigInteger, BigInteger> privateKey) {
        String text = number + "";
        String decrypted = "";
        int blockSize = calculateBlockSize(10, privateKey.getKey()) + 1;
        while(text.length() % blockSize != 0) {
            text = "0" + text;
        }
        for(int i = 0; i < (text.length() / blockSize); i++) {
            String cypherBlock = text.substring(i * blockSize, (i + 1) * blockSize);
            BigInteger cypherBlockValue = new BigInteger(cypherBlock);
            BigInteger blockValue = FastExponentiation.squareAndMultiplyAndMod(cypherBlockValue, privateKey.getValue(), privateKey.getKey());
            String block = blockValue + "";
            while(block.length() != blockSize - 1) block = "0" + block;
            decrypted += block;
        }
        return new BigInteger(decrypted);
    }

    public static String stripPaddingFromMessage(String message, String alphabet) {
        int paddingAmount = 0;
        while(message.charAt(paddingAmount) == alphabets.get(alphabet).getFirstChar()) paddingAmount++;
        return message.substring(paddingAmount, message.length());
    }

    // g-adische Entwicklung von String zu Zahl
    private static BigInteger getBlockValue(int blockSize, String block, Alphabet alphabet) {
        BigInteger blockValue = BigInteger.ZERO;
        for(int j = blockSize - 1; j >= 0; j--) {
            BigInteger charValue = BigInteger.valueOf(alphabet.getValueOfChar(block.charAt(blockSize - (j + 1))));
            charValue = charValue.multiply(FastExponentiation.squareAndMultiply(BigInteger.valueOf(alphabet.size()), BigInteger.valueOf(j)));
            blockValue = blockValue.add(charValue);
        }
        return blockValue;
    }

    // g-adische Entwicklung von Zahl zu String
    private static String getBlockFromValue(int blockSize, BigInteger blockValue, Alphabet alphabet) {
        String block = "";
        BigInteger characterCutter = BigInteger.valueOf(alphabet.size());
        for(int i = 0; i < blockSize; i++) {
            BigInteger characterValue = blockValue.mod(characterCutter); // hintersten Character nehmen
            blockValue = blockValue.divide(characterCutter); // hintersten Character abschneiden
            block = alphabet.getCharAtValue(characterValue.intValue()) + block;
        }
        return block;
    }

    /**
     * calculates the block size for the message = log(n-1)/log(chars.length)
     * @param chars the number of characters in the alphabet
     * @param n the modulus
     * @return the block size for the message
     */
    public static int calculateBlockSize(int chars, BigInteger n) {
        n = n.subtract(BigInteger.ONE);
        int blockSize = -1;
        while(n.compareTo(BigInteger.ONE) >= 0) {
            n = n.divide(BigInteger.valueOf(chars));
            blockSize++;
        }
        return blockSize;
    }

    /**
     * Registers the given alphabet with the given namen
     * @param name the name of the alphabet
     * @param alphabet a string that contains all characters of the alphabet
     */
    @SuppressWarnings("unused")
    public static void addAlphabet(String name, String alphabet) {
        char[] characters = new char[alphabet.length()];
        for(int i = 0; i < characters.length; i++) {
            characters[i] = alphabet.charAt(i);
        }
        alphabets.put(name, new Alphabet(characters));
    }

    /**
     * Registers the given alphabet with the given name
     * @param name the name of the alphabet
     * @param chars a char[] that contains all characters of the alphabet
     */
    public static void addAlphabet(String name, char[] chars) {
        alphabets.put(name, new Alphabet(chars));
    }

    public static Alphabet getAlphabet(String name) {
        return alphabets.get(name);
    }
}
