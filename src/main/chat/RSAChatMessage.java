package main.chat;

import java.util.HashMap;
import java.util.UUID;

public class RSAChatMessage {

    private UUID sender;
    /**
     * Contains all encrypted versions for all receivers.
     * Receiver -> EncryptedMessage
     */
    private HashMap<UUID, String> messageForReceivers = new HashMap<>();

    public RSAChatMessage(UUID sender, String messageForSender) {
        this.sender = sender;
        messageForReceivers.put(sender, messageForSender);
    }

    public void addMessageReceiver(UUID receiver, String messageForReceiver) {
        messageForReceivers.put(receiver, messageForReceiver);
    }

    public String getMessageForReceiver(UUID receiver) {
        if(!messageForReceivers.containsKey(receiver)) {
            throw new NullPointerException("Receiver does not exist");
        }
        return messageForReceivers.get(receiver);
    }

    public boolean containsReceiver(UUID receiver) {
        return messageForReceivers.containsKey(receiver);
    }

    public UUID getSender() {
        return sender;
    }
}
