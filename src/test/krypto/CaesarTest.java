package test.krypto;

import main.krypto.Caesar;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CaesarTest {

    @Test
    void encrypt_basicShift() {
        assertEquals("BCD", Caesar.encrypt("ABC", 1));
        assertEquals("KHOOR", Caesar.encrypt("HELLO", 3));
    }

    @Test
    void decrypt_basicShift() {
        assertEquals("ABC", Caesar.decrypt("BCD", 1));
        assertEquals("HELLO", Caesar.decrypt("KHOOR", 3));
    }

    @Test
    void roundTrip_encryptThenDecrypt_returnsOriginalUppercased() {
        String input = "HelloWorld";
        int k = 5;

        String enc = Caesar.encrypt(input, k);
        String dec = Caesar.decrypt(enc, k);

        // because implementation uppercases input
        assertEquals(input.toUpperCase(), dec);
    }

    @Test
    void wrapAround_Z_to_A() {
        assertEquals("A", Caesar.encrypt("Z", 1));
        assertEquals("Z", Caesar.decrypt("A", 1));
    }

    @Test
    void shiftZero_isIdentityForLetters() {
        assertEquals("ABC", Caesar.encrypt("ABC", 0));
        assertEquals("ABC", Caesar.decrypt("ABC", 0));
    }

    @Test
    void shiftTwentySix_isIdentityForLetters() {
        assertEquals("ABC", Caesar.encrypt("ABC", 26));
        assertEquals("ABC", Caesar.decrypt("ABC", 26));
    }

    @Test
    void shiftGreaterThan26_isEquivalentModulo26() {
        assertEquals(Caesar.encrypt("ABC", 1), Caesar.encrypt("ABC", 27));
        assertEquals(Caesar.decrypt("BCD", 1), Caesar.decrypt("BCD", 27));
    }

    @Test
    void emptyString_returnsEmpty() {
        assertEquals("", Caesar.encrypt("", 3));
        assertEquals("", Caesar.decrypt("", 3));
    }

    @Test
    void nonLetters_areTransformedByCurrentImplementation() {
        String input = "A Z!";
        int k = 7;

        String enc = Caesar.encrypt(input, k);

        // Document current behavior: non-letters are also transformed, output length stays the same
        assertNotNull(enc);
        assertEquals(input.length(), enc.length());
        assertNotEquals(input.toUpperCase(), enc);

        // Only letters are guaranteed to round-trip correctly in this implementation.
        String lettersOnly = "AZ";
        String decLettersOnly = Caesar.decrypt(Caesar.encrypt(lettersOnly, k), k);
        assertEquals(lettersOnly, decLettersOnly);
    }


    @Test
    void nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Caesar.encrypt(null, 3));
        assertThrows(NullPointerException.class, () -> Caesar.decrypt(null, 3));
    }

    @Test
    void negativeShift_currentBehavior_documented() {
        // With negative amount, Java's % can yield negative values, producing non A-Z chars.
        // We document that the method does NOT guard against this.
        String enc = Caesar.encrypt("ABC", -1);

        // At minimum, length stays the same and it returns a non-null string.
        assertNotNull(enc);
        assertEquals(3, enc.length());

        // Also document that round-trip with the same negative shift does not necessarily restore text reliably.
        // (Depending on negative modulo behavior, it can break.)
        String dec = Caesar.decrypt(enc, -1);
        assertNotNull(dec);
        assertEquals(3, dec.length());
    }

    @Test
    void decrypt_withLargeShift_isEquivalentModulo26() {
        assertEquals("ABC", Caesar.decrypt("DEF", 3));
        assertEquals(Caesar.decrypt("DEF", 3), Caesar.decrypt("DEF", 29)); // 29 % 26 == 3
    }
}
