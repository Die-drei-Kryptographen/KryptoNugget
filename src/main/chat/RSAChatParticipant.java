package main.chat;

import main.krypto.RSA;
import main.krypto.RSAKeySet;
import main.krypto.RSAPrivateKey;
import main.krypto.RSAPublicKey;

import java.util.UUID;

public class RSAChatParticipant {

    private UUID uuid = UUID.randomUUID();
    private String name;
    private RSAKeySet keySet;

    public RSAChatParticipant(String name, RSAKeySet keySet) {
        this.name = name;
        this.keySet = keySet;
    }

    public String decryptMessage(String message, String alphabet) {
        return RSA.stripPaddingFromMessage(RSA.decrypt(message, alphabet, keySet.getPrivateKey()), alphabet);
    }

    public UUID getUUID() {
        return uuid;
    }

    public String getName() {
        return name;
    }

    public RSAPublicKey getPublicKey() {
        return keySet.getPublicKey();
    }

    public RSAPrivateKey getPrivateKey() {
        return keySet.getPrivateKey();
    }

    @Override
    public boolean equals(Object o) {
        if(!(o instanceof RSAChatParticipant other)) return false;
        return other.getUUID().equals(uuid);
    }

    @Override
    public String toString() {
        return "RSAParticipant [uuid=" + uuid + ", name=" + name + ", keySet=" + keySet + "]";
    }
}
