package test.ui;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import main.ui.pages.rsaNumberPage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.function.BooleanSupplier;

import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isDisabled;
import static org.testfx.matcher.base.NodeMatchers.isEnabled;
import static org.testfx.matcher.base.NodeMatchers.isVisible;
import static org.junit.jupiter.api.Assertions.*;

public class rsaNumberUITest extends ApplicationTest {

    private rsaNumberPage page;

    @Override
    public void start(Stage stage) {
        page = new rsaNumberPage();
        // Wir setzen eine Standardgröße, die groß genug ist
        Scene scene = new Scene(page, 1000, 800);
        stage.setScene(scene);
        stage.show();
    }

    private void clearAndWrite(String query, String text) {
        clickOn(query).push(KeyCode.SHORTCUT, KeyCode.A).push(KeyCode.BACK_SPACE).write(text);
    }

    private void waitForCondition(BooleanSupplier condition, int timeoutMs) {
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < timeoutMs) {
            WaitForAsyncUtils.waitForFxEvents();
            if (condition.getAsBoolean()) return;
            try { Thread.sleep(50); } catch (InterruptedException ignored) {}
        }
        throw new AssertionError("Timeout: Bedingung nicht erfüllt.");
    }

    // Hilfsmethode, um sicherzustellen, dass der Button wirklich geklickt wird
    private void clickActionButton() {
        // Da der Button fixiert ist, sollte er immer sichtbar sein.
        // Wir erzwingen den Fokus, falls die ScrollPane ihn "geklaut" hat.
        clickOn("#btnAction");
    }

    @Test
    void testCompleteEncryptionDecryptionRoundtrip() {
        // 1. Setup
        clearAndWrite("#txtBits", "512");
        clickOn("#btnGenerateKeys");

        // Warten bis Button aktiviert wird
        waitForCondition(() -> !lookup("#btnAction").query().isDisabled(), 10000);

        // 2. Verschlüsseln
        String secret = "987654321012345";
        clickOn("#inputArea").write(secret);

        clickActionButton(); // Nutze die Hilfsmethode

        waitForCondition(() -> !lookup("#outputArea").queryAs(TextArea.class).getText().isEmpty(), 2000);
        String ciphertext = lookup("#outputArea").queryAs(TextArea.class).getText();
        assertNotEquals(secret, ciphertext);

        // 3. Entschlüsseln
        clickOn("#rbDecrypt");
        clearAndWrite("#inputArea", ciphertext);

        clickActionButton(); // Nutze die Hilfsmethode

        waitForCondition(() -> lookup("#outputArea").queryAs(TextArea.class).getText().equals(secret), 2000);
        assertEquals(secret, lookup("#outputArea").queryAs(TextArea.class).getText());
    }

    @Test
    void testLoadingStateFeedback() {
        clearAndWrite("#txtBits", "2048");
        clickOn("#btnGenerateKeys");

        verifyThat("#btnGenerateKeys", isDisabled());
        verifyThat("#btnGenerateKeys", (Button b) -> b.getText().contains("Berechne"));
    }

    @Test
    void testClipboardCopyFunction() {
        clearAndWrite("#txtBits", "512");
        clickOn("#btnGenerateKeys");

        waitForCondition(() -> {
            return lookup("#lblKeyStatus").queryAll().stream()
                    .anyMatch(node -> ((Label) node).getText().contains("bereit"));
        }, 10000);

        // Klick auf die Preview-Karte
        clickOn("Public Key bereit (Klicken)");

        // Das Popup ist ein neues Fenster, TestFX findet "Kopieren" dort
        waitForCondition(() -> !lookup("Kopieren").queryAll().isEmpty(), 3000);
        clickOn("Kopieren");

        verifyThat("Kopiert!", isVisible());
        clickOn("Schließen");
    }

    @Test
    void testLargeNumberHandling() {
        clearAndWrite("#txtBits", "1024");
        clickOn("#btnGenerateKeys");
        waitForCondition(() -> !lookup("#btnAction").query().isDisabled(), 10000);

        String bigVal = "1234567890123456789012345678901234567890";
        clickOn("#inputArea").write(bigVal);

        clickActionButton();

        waitForCondition(() -> !lookup("#outputArea").queryAs(TextArea.class).getText().isEmpty(), 2000);
        assertDoesNotThrow(() -> new java.math.BigInteger(lookup("#outputArea").queryAs(TextArea.class).getText()));
    }

    @Test
    void testActionBtnDisabledInitially() {
        // 1. Prüfung: Direkt nach dem Start muss der "Verschlüsseln"-Button deaktiviert sein,
        // da noch keine Keys generiert wurden.
        verifyThat("#btnAction", isDisabled());

        // 2. Setup für die Generierung (kleine Bit-Zahl für schnellen Test)
        clearAndWrite("#txtBits", "512");
        clickOn("#btnGenerateKeys");

        // 3. Warten, bis der Hintergrund-Thread fertig ist und den Button aktiviert
        waitForCondition(() -> {
            Button btn = lookup("#btnAction").queryAs(Button.class);
            return !btn.isDisabled();
        }, 15000); // 15 Sekunden Zeit geben für die RSA-Berechnung

        // 4. Prüfung: Jetzt muss er aktiv sein
        verifyThat("#btnAction", isEnabled());
    }

    @Test
    void testSeedEmptyFallback() {
        clearAndWrite("#txtSeed", "");
        clearAndWrite("#txtBits", "512");

        clickOn("#btnGenerateKeys");

        waitForCondition(() -> {
            return lookup("#lblKeyStatus").queryAll().stream()
                    .anyMatch(node -> ((Label) node).getText().contains("bereit"));
        }, 10000);

        verifyThat("#lblKeyStatus", (Label l) -> l.getText().contains("Schlüssel bereit"));
    }
}