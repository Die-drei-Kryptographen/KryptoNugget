package test.chat;

import main.chat.RSAChat;
import main.chat.RSAChatMessage;
import main.chat.RSAChatParticipant;
import main.krypto.StandardAlphabets;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

public class RSAChatTest {

    @Test
    public void ensureDirectMessageIsReadableOnlyForReceiverAndSender() {
        StandardAlphabets.addStandardAlphabets();
        RSAChat chat = new RSAChat("ascii", new BigInteger("69"), 64, 40);
        RSAChatParticipant alice = chat.addParticipant("alice");
        RSAChatParticipant bob = chat.addParticipant("bob");
        RSAChatParticipant charlie = chat.addParticipant("charlie");
        String message = "Hallo Bob, Alice hier, wie ist das Wetter so bei dir?";
        chat.sendMessage(alice.getUUID(), message, bob.getUUID()); // Alice sendet Nachricht an Bob

        RSAChatMessage lastMessageForAlice = chat.getAllMessagesForReceiver(alice.getUUID()).getLast(); // Alice soll ihre Nachricht ebenfalls lesen können
        Assertions.assertEquals(message, alice.decryptMessage(lastMessageForAlice.getMessageForReceiver(alice.getUUID()), chat.getAlphabet()));
        Assertions.assertEquals(alice.getUUID(), lastMessageForAlice.getSender()); // Alice sollte der Absender der Nachricht sein

        RSAChatMessage lastMessageForBob = chat.getAllMessagesForReceiver(bob.getUUID()).getLast(); // Bob möchte die neue Nachricht lesen
        Assertions.assertEquals(message, bob.decryptMessage(lastMessageForBob.getMessageForReceiver(bob.getUUID()), chat.getAlphabet()));
        Assertions.assertNotEquals(bob.getUUID(), lastMessageForBob.getSender()); // Bob ist nicht der Absender der Nachricht

        Assertions.assertEquals(0, chat.getAllMessagesForReceiver(charlie.getUUID()).size()); // Charlie hat die Nachricht nicht erhalten
        RSAChatMessage lastMessage = chat.getAllMessages().getLast();
        // Wenn Charlie sich als Bob ausgibt, kann er die Nachricht trotzdem nicht lesen, da sie mit Bobs publicKey verschlüsselt ist und nicht mit Charlies
        Assertions.assertNotEquals(message, charlie.decryptMessage(lastMessage.getMessageForReceiver(bob.getUUID()), chat.getAlphabet()));
    }

    @Test
    public void ensureMessageIsReadableForSenderAndAllReceivers() {
        StandardAlphabets.addStandardAlphabets();
        RSAChat chat = new RSAChat("ascii", new BigInteger("69"), 64, 40);
        RSAChatParticipant alice = chat.addParticipant("alice");
        RSAChatParticipant bob = chat.addParticipant("bob");
        RSAChatParticipant charlie = chat.addParticipant("charlie");
        String message = "Hallo Leute, wollen wir uns heute Nachmittag zum Grillen treffen?";
        chat.sendMessage(alice.getUUID(), message, bob.getUUID(), charlie.getUUID());

        Assertions.assertEquals(1, chat.getAllMessagesForReceiver(alice.getUUID()).size());
        Assertions.assertEquals(1, chat.getAllMessagesForReceiver(bob.getUUID()).size());
        Assertions.assertEquals(1, chat.getAllMessagesForReceiver(charlie.getUUID()).size());

        RSAChatMessage lastMessage = chat.getAllMessages().getLast();
        Assertions.assertEquals(message, alice.decryptMessage(lastMessage.getMessageForReceiver(alice.getUUID()), chat.getAlphabet()));
        Assertions.assertEquals(message, bob.decryptMessage(lastMessage.getMessageForReceiver(bob.getUUID()), chat.getAlphabet()));
        Assertions.assertEquals(message, charlie.decryptMessage(lastMessage.getMessageForReceiver(charlie.getUUID()), chat.getAlphabet()));
    }
}
