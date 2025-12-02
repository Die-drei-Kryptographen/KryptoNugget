package main.chat;

import javafx.util.Pair;
import main.krypto.RSA;
import main.krypto.RSAKeySet;

import java.math.BigInteger;

public class RSAChatParticipant {

    private String name;
    private RSAKeySet keySet;

    public RSAChatParticipant(String name, RSAKeySet keySet) {
        this.name = name;
        this.keySet = keySet;
    }

    public String decryptMessage(String message, String alphabet) {
        return RSA.stripPaddingFromMessage(RSA.decrypt(message, alphabet, keySet.getPrivateKey()), alphabet);
    }

    public String getName() {
        return name;
    }

    public Pair<BigInteger, BigInteger> getPublicKey() {
        return keySet.getPublicKey();
    }

    @Override
    public String toString() {
        return "RSAParticipant [name=" + name + ", keySet=" + keySet + "]";
    }
}
