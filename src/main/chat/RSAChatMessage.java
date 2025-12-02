package main.chat;

import java.util.HashMap;

public class RSAChatMessage {

    private String sender;
    /**
     * Contains all encrypted versions for all receivers.
     * Receiver -> EncryptedMessage
     */
    private HashMap<String, String> messageReceivers = new HashMap<>();

    public RSAChatMessage(String sender, String messageForSender) {
        this.sender = sender;
        messageReceivers.put(sender, messageForSender);
    }

    public void addMessageReceiver(String receiver, String messageForReceiver) {
        messageReceivers.put(receiver, messageForReceiver);
    }

    public String getMessageForReceiver(String receiver) {
        if(!messageReceivers.containsKey(receiver)) return null;
        return messageReceivers.get(receiver);
    }

    public boolean containsReceiver(String receiver) {
        return messageReceivers.containsKey(receiver);
    }

    public String getSender() {
        return sender;
    }
}
