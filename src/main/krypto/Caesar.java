package main.krypto;

public class Caesar {
    public static String encrypt(String text, int amount) {
        text = text.toUpperCase();
        String result = "";
        for(int i = 0; i < text.length(); i++) {
            if(!isValidLetter(text.charAt(i))) {
                result += text.charAt(i);
                continue;
            }
            result += (char) ((text.charAt(i) - 65 + amount) % 26 + 65);
        }
        return result;
    }

    public static String decrypt(String text, int amount) {
        text = text.toUpperCase();
        String result = "";
        for(int i = 0; i < text.length(); i++) {
            if(!isValidLetter(text.charAt(i))) {
                result += text.charAt(i);
                continue;
            }
            result += (char) ((text.charAt(i) - 65 + (26 - amount)) % 26 + 65);
        }
        return result;
    }

    private static boolean isValidLetter(char c) {
        if(c >= 'a' && c <= 'z') return true;
        if(c >= 'A' && c <= 'Z') return true;
        return false;
    }
}
