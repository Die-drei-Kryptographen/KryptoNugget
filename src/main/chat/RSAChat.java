package main.chat;

import main.krypto.RSA;
import main.krypto.RSAKeyGenerator;
import main.krypto.RSAKeySet;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class RSAChat {

    private final String alphabet;
    private final BigInteger seed;
    private final int bits, rounds;

    private final HashMap<UUID, RSAChatParticipant> participantsByUUID = new HashMap<>();
    private final ArrayList<RSAChatMessage> messages = new ArrayList<>();

    public RSAChat(String alphabet, BigInteger seed, int bits, int rounds) {
        this.alphabet = alphabet;
        this.seed = seed;
        this.bits = bits;
        this.rounds = rounds;
    }

    public void sendMessage(UUID sender, String message, UUID... receivers) {
        if(!participantsByUUID.containsKey(sender)) {
            throw new NullPointerException("Sender does not exist");
        }
        for(UUID receiver : receivers) {
            if(!participantsByUUID.containsKey(receiver)) {
                throw new NullPointerException("At least one receiver does not exist");
            }
        }
        String messageForSender = RSA.encrypt(message, alphabet, participantsByUUID.get(sender).getPublicKey());
        RSAChatMessage chatMessage = new RSAChatMessage(sender, messageForSender);
        for(UUID receiver : receivers) {
            String messageForReceiver = RSA.encrypt(message, alphabet, participantsByUUID.get(receiver).getPublicKey());
            chatMessage.addMessageReceiver(receiver, messageForReceiver);
        }
        messages.add(chatMessage);
    }

    public ArrayList<RSAChatMessage> getAllMessagesForReceiver(UUID receiver) {
        ArrayList<RSAChatMessage> messagesForReceiver = new ArrayList<>();
        for(int i = 0; i < messages.size(); i++) {
            if(messages.get(i).containsReceiver(receiver)) messagesForReceiver.add(messages.get(i));
        }
        return messagesForReceiver;
    }

    public ArrayList<RSAChatMessage> getAllMessages() {
        return new ArrayList<>(messages);
    }

    public RSAChatParticipant addParticipant(String name) {
        RSAKeySet keySet = RSAKeyGenerator.generate(seed, bits, rounds);
        RSAChatParticipant participant = new RSAChatParticipant(name, keySet);
        participantsByUUID.put(participant.getUUID(), participant);
        return participant;
    }

    public RSAChatParticipant getParticipant(UUID uuid) {
        return participantsByUUID.get(uuid);
    }

    public String getAlphabet() {
        return alphabet;
    }
}
