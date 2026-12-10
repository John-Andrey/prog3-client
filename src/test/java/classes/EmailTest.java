package classes;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmailTest {

    private Email email(long id) {
        return new Email(
            new ArrayList<>(List.of("dest@test.com")),
            "sender@test.com", id, "2024/01/01 10:00:00", "corpo", "titolo"
        );
    }

    // --- Test 1: il fix NPE: equals(null) non deve lanciare NullPointerException ---
    @Test
    void equals_null_returnsFalse() {
        assertFalse(email(1).equals(null));
    }

    // --- Test 2: equals con tipo diverso non lancia ClassCastException ---
    @Test
    void equals_differentType_returnsFalse() {
        assertFalse(email(1).equals("non-email"));
    }

    // --- Test 3: due Email con stesso ID sono uguali (usato da list.remove() nel delete) ---
    @Test
    void equals_sameId_returnsTrue() {
        assertEquals(email(42), email(42));
    }

    // --- Test 4: due Email con ID diversi non sono uguali ---
    @Test
    void equals_differentId_returnsFalse() {
        assertNotEquals(email(1), email(2));
    }

    // --- Test 5: getAllSenders esclude l'utente corrente (logica reply-all) ---
    @Test
    void getAllSenders_excludesCurrentUser() {
        var receivers = new ArrayList<>(List.of("a@test.com", "b@test.com"));
        var e = new Email(receivers, "sender@test.com", 1, "ts", "corpo", "titolo");
        // Reply-all di a@test.com: deve ricevere b@test.com e sender, NON se stesso
        var result = e.getAllSenders("a@test.com");
        assertFalse(result.contains("a@test.com"), "l'utente corrente non deve essere nei destinatari");
        assertTrue(result.contains("b@test.com"));
        assertTrue(result.contains("sender@test.com"));
    }
}