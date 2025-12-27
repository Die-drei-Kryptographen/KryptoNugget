package main.krypto;

import java.util.HashMap;

public class Alphabet {

    private final HashMap<Character, Integer> charToInt = new HashMap<>();
    private final char[] intToChar;

    public Alphabet(char[] characters) {
        intToChar = characters;
        for(int i = 0; i < characters.length; i++) {
            charToInt.put(intToChar[i], i);
        }
    }

    /**
     * If two of the same letters were given, the lengths should be different and thus make the alphabet invalid
     * @return false if the alphabet contains one letter at least twice
     */
    @SuppressWarnings("unused")
    public boolean isValid() {
        return charToInt.size() == intToChar.length;
    }

    public int size() {
        return intToChar.length;
    }

    @SuppressWarnings("unused")
    public boolean containsChar(char c) {
        return charToInt.containsKey(c);
    }

    public int getValueOfChar(char c) {
        return charToInt.get(c);
    }

    public char getCharAtValue(int value) {
        return intToChar[value];
    }

    public char getFirstChar() {
        return intToChar[0];
    }

    @Override
    public String toString() {
        String result = "[";
        for(int i = 0; i < intToChar.length; i++) {
            result += intToChar[i];
            if(i != intToChar.length - 1) {
                result += ", ";
            }
        }
        return result + "]";
    }
}
