package main.chat;

import java.math.BigInteger;
import java.util.HashMap;

public class RSAChatManager {

    private static HashMap<String, RSAChat> chatsByName = new HashMap<>();

    public static void addChat(String name, String alphabet, BigInteger seed, int bits, int rounds) {
        chatsByName.put(name, new RSAChat(alphabet, seed, bits, rounds));
    }

    public static RSAChat getChat(String name) {
        return chatsByName.get(name);
    }
}
