package main.chat;

import main.krypto.StandardAlphabets;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Vector;
import java.util.concurrent.TimeUnit;

public class RSAChatManager {

    private static HashMap<String, RSAChat> chats = new HashMap<>();

    public static void main(String[] args) {
        StandardAlphabets.addStandardAlphabets();
        addChat("test", "utf16", new BigInteger("69"), 2048, 40);
        RSAChat chat = getChat("test");
        RSAChatParticipant alice = chat.addParticipant("alice");
        System.out.println("alice hat den chat betreten");
        RSAChatParticipant bob = chat.addParticipant("bob");
        System.out.println("bob hat den chat betreten");
        RSAChatParticipant charlie = chat.addParticipant("charlie");
        System.out.println("charlie hat den chat betreten");
        // Alice möchte eine Nachricht an Bob schicken
        System.out.println("Alice -> Bob:");
        String message = "Hallo Bob, Alice hier, wie ist das Wetter so bei dir?";
        System.out.println(message);
        String encrypted = chat.encryptMessage("bob", message);
        System.out.println(encrypted);
        // Bob nimmt diese Nachricht an
        System.out.println("Bob is reading:");
        String decrypted = chat.decryptMessage("bob", encrypted);
        System.out.println(decrypted);
        // Charlie versucht die Nachricht zu lesen
        System.out.println("Charlie is reading:");
        decrypted = chat.decryptMessage("charlie", encrypted);
        System.out.println(decrypted);
    }

    public static void addChat(String name, String alphabet, BigInteger seed, int bits, int rounds) {
        chats.put(name, new RSAChat(alphabet, seed, bits, rounds));
    }

    public static RSAChat getChat(String name) {
        return chats.get(name);
    }
}
