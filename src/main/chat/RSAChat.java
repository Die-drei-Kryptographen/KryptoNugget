package main.chat;

import main.krypto.Alphabet;
import main.krypto.RSA;
import main.krypto.RSAKeyGenerator;
import main.krypto.RSAKeySet;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;

public class RSAChat {

    private final String alphabet;
    private final BigInteger seed;
    private final int bits, rounds;
    private HashMap<String, RSAChatParticipant> participants = new HashMap<>();
    private ArrayList<RSAChatMessage> messages = new ArrayList<>();

    public RSAChat(String alphabet, BigInteger seed, int bits, int rounds) {
        this.alphabet = alphabet;
        this.seed = seed;
        this.bits = bits;
        this.rounds = rounds;
    }

    public void sendMessage(String sender, String message, String... receivers) {
        if(!participants.containsKey(sender)) return;
        for(String receiver : receivers) {
            if(!participants.containsKey(receiver)) return;
        }
        String messageForSender = RSA.encrypt(message, alphabet, participants.get(sender).getPublicKey());
        RSAChatMessage chatMessage = new RSAChatMessage(sender, messageForSender);
        for(String receiver : receivers) {
            String messageForReceiver = RSA.encrypt(message, alphabet, participants.get(receiver).getPublicKey());
            chatMessage.addMessageReceiver(receiver, messageForReceiver);
        }
        messages.add(chatMessage);
    }

    public ArrayList<RSAChatMessage> getAllMessagesForReceiver(String receiver) {
        ArrayList<RSAChatMessage> messagesForReceiver = new ArrayList<>();
        for(int i = 0; i < messages.size(); i++) {
            if(messages.get(i).containsReceiver(receiver)) messagesForReceiver.add(messages.get(i));
        }
        return messagesForReceiver;
    }

    public ArrayList<RSAChatMessage> getAllMessages() {
        return new ArrayList<>(messages);
    }

    public String encryptMessage(String receiver, String message) {
        return RSA.encrypt(message, alphabet, participants.get(receiver).getPublicKey());
    }

    public String decryptMessage(String receiver, String message) {
        return participants.get(receiver).decryptMessage(message, alphabet);
    }

    public RSAChatParticipant addParticipant(String name) {
        RSAKeySet keySet = RSAKeyGenerator.generate(seed, bits, rounds);
        RSAChatParticipant participant = new RSAChatParticipant(name, keySet);
        participants.put(name, participant);
        return participant;
    }

    public RSAChatParticipant getParticipant(String name) {
        return participants.get(name);
    }

    public String getAlphabet() {
        return alphabet;
    }
}
