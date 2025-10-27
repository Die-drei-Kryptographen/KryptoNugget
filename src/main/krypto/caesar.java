package main.krypto;

public class caesar {
    public static String encrypt(String text, int amount) {
        text = text.toUpperCase();
        String result = "";
        for(int i = 0; i < text.length(); i++) {
            result += (char) ((text.charAt(i) - 65 + amount) % 26 + 65);
        }
        return result;
    }

    public static String decrypt(String text, int amount) {
        text = text.toUpperCase();
        String result = "";
        for(int i = 0; i < text.length(); i++) {
            result += (char) ((text.charAt(i) - 65 + (26 - amount)) % 26 + 65);
        }
        return result;
    }
}
