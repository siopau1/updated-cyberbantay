package cyberbantay;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CipherTest {

    private static final String[] KEYS = {"7", "BANTAY", "k3y"};
    private static final String TEXT = "Attack the database at midnight, okay? 123";

    @Test
    void everyCipherDecryptsWhatItEncrypts() {
        for (int i = 0; i < CipherFactory.NAMES.length; i++) {
            CipherStrategy cipher = CipherFactory.create(CipherFactory.NAMES[i]);
            assertEquals(TEXT, cipher.decrypt(cipher.encrypt(TEXT, KEYS[i]), KEYS[i]), cipher.getName());
            assertEquals("", cipher.decrypt(cipher.encrypt("", KEYS[i]), KEYS[i]), cipher.getName());
        }
    }

    @Test
    void caesarWithKeyThreeTurnsAbcIntoDef() {
        assertEquals("DEF", new CaesarCipher().encrypt("ABC", "3"));
        assertEquals("Abc, xyz!", new CaesarCipher().encrypt("Xyz, uvw!", "3"));
    }

    @Test
    void vigenereMatchesTheTextbookExample() {
        assertEquals("LXFOPVEFRNHR", new VigenereCipher().encrypt("ATTACKATDAWN", "LEMON"));
    }

    @Test
    void xorWritesHexAndTheSameKeyReversesIt() {
        assertEquals("030e070704", new XorCipher().encrypt("hello", "k"));
        assertEquals("hello", new XorCipher().decrypt("030e070704", "k"));
    }

    @Test
    void badKeysAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new CaesarCipher().encrypt("x", "26"));
        assertThrows(IllegalArgumentException.class, () -> new CaesarCipher().encrypt("x", "three"));
        assertThrows(IllegalArgumentException.class, () -> new VigenereCipher().encrypt("x", "KEY1"));
        assertThrows(IllegalArgumentException.class, () -> new XorCipher().encrypt("x", ""));
        assertThrows(IllegalArgumentException.class, () -> new XorCipher().decrypt("not hex", "k"));
        assertThrows(IllegalArgumentException.class, () -> CipherFactory.create("enigma"));
    }

    @Test
    void frequencyAnalysisCracksEveryCaesarKey() {
        String paragraph = "Small businesses in the Philippines are attacked every day, and most of them "
                + "have no security team, so one phishing email can expose thousands of customers.";
        for (int key = 0; key < 26; key++) {
            assertEquals(key, CaesarCipher.crack(new CaesarCipher().encrypt(paragraph, String.valueOf(key))));
        }
        assertThrows(IllegalArgumentException.class, () -> CaesarCipher.crack("12345"));
    }

    @Test
    void everyInterceptedMessageCanBeSolvedFromItsHint() {
        String[] vigenereAnswers = {"VISAYAS", "MANILA", "ADOBO", "BANTAY", "MIAGAO"};
        for (int seed = 0; seed < 100; seed++) {
            InterceptedMessage m = InterceptedMessage.create(Halimaw.values()[seed % 6], new Random(seed));
            assertFalse(m.isSolved());
            if (m.getCipherName().equals("Caesar")) {
                m.tryDecrypt("Caesar", String.valueOf(CaesarCipher.crack(m.getCiphertext())));
            } else if (m.getCipherName().equals("XOR")) {
                m.tryDecrypt("XOR", m.getHint().substring(m.getHint().lastIndexOf(": ") + 2));
            } else {
                for (String answer : vigenereAnswers) {
                    m.tryDecrypt("Vigenere", answer);
                }
            }
            assertTrue(m.isSolved(), "seed " + seed);
        }
    }

    @Test
    void aWrongGuessLeavesTheMessageLocked() {
        InterceptedMessage m = new InterceptedMessage("Caesar", "Hit the web server", "5", "hint");
        m.tryDecrypt("Caesar", "6");
        assertFalse(m.isSolved());
        assertThrows(IllegalStateException.class, m::getPlaintext);
    }
}
