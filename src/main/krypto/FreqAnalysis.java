package main.krypto;

import java.util.Map;
import java.util.TreeMap;

public class FreqAnalysis {

    public static Map<String, Integer> analyze(String text, int n) {

        TreeMap<String, Integer> distribution = new TreeMap<>();
        text = text.toUpperCase();
        String cleaned = "";
        for(int i = 0; i < text.length(); i++) {
            if(Character.isLetter(text.charAt(i))) cleaned += text.charAt(i);
        }
        for (int i = 0; i <= cleaned.length() - n; i++) {
            String character = cleaned.substring(i, i + n);
            if (distribution.containsKey(character)) {
                distribution.put(character, distribution.get(character) + 1);
            } else {
                distribution.put(character, 1);
            }
        }
        return distribution;
    }
}
