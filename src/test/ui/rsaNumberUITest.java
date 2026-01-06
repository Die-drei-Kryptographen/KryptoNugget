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
        Scene scene = new Scene(page, 1000, 950);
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

    @Test
    void testCompleteEncryptionDecryptionRoundtrip() {
        // 1. Setup: Kleine Keys für Speed
        clearAndWrite("#txtBits", "512");
        clickOn("#btnGenerateKeys");
        waitForCondition(() -> !lookup("#btnAction").query().isDisabled(), 10000);

        // 2. Verschlüsseln
        String secret = "987654321012345";
        clickOn("#inputArea").write(secret);
        clickOn("#btnAction");

        waitForCondition(() -> !lookup("#outputArea").queryAs(TextArea.class).getText().isEmpty(), 2000);
        String ciphertext = lookup("#outputArea").queryAs(TextArea.class).getText();
        assertNotEquals(secret, ciphertext, "Ciphertext sollte nicht identisch mit Plaintext sein.");

        // 3. Entschlüsseln
        clickOn("#rbDecrypt");
        clearAndWrite("#inputArea", ciphertext);
        clickOn("#btnAction");

        waitForCondition(() -> lookup("#outputArea").queryAs(TextArea.class).getText().equals(secret), 2000);
        verifyThat("#outputArea", (TextArea ta) -> ta.getText().equals(secret));
    }

    @Test
    void testLoadingStateFeedback() {
        // Erzwinge längere Berechnung durch hohe Bits
        clearAndWrite("#txtBits", "2048");
        clickOn("#btnGenerateKeys");

        // Prüfen, ob UI den Ladezustand anzeigt
        verifyThat("#btnGenerateKeys", isDisabled());
        verifyThat("#btnGenerateKeys", (Button b) -> b.getText().contains("Berechne"));

        // Cursor-Typ kann schwerer direkt geprüft werden, aber der Button-State ist ein guter Proxy
    }

    @Test
    void testClipboardCopyFunction() {
        // 1. Setup
        clearAndWrite("#txtSeed", "");
        clearAndWrite("#txtBits", "512");
        clearAndWrite("#txtRounds", "40");

        clickOn("#btnGenerateKeys");

        // 2. Warten mit queryAll() statt queryNullable()
        waitForCondition(() -> {
            // queryAll() gibt eine leere Menge zurück, wenn nichts gefunden wurde, statt eine Exception zu werfen
            return lookup("#lblKeyStatus").queryAll().stream()
                    .anyMatch(node -> ((Label) node).getText().contains("bereit"));
        }, 10000);

        // 3. Auf Preview klicken
        clickOn("Public Key bereit (Klicken)");

        // 4. Warten bis das Popup-Fenster mit dem Button "Kopieren" da ist
        waitForCondition(() -> !lookup("Kopieren").queryAll().isEmpty(), 3000);

        clickOn("Kopieren");

        // 5. Verifiziere das Feedback
        verifyThat("Kopiert!", isVisible());

        clickOn("Schließen");
    }

    @Test
    void testLargeNumberHandling() {
        clearAndWrite("#txtBits", "1024");
        clickOn("#btnGenerateKeys");
        waitForCondition(() -> !lookup("#btnAction").query().isDisabled(), 10000);

        // Teste eine Zahl, die größer als Long.MAX_VALUE ist (BigInteger Test)
        String bigVal = "1234567890123456789012345678901234567890";
        clickOn("#inputArea").write(bigVal);
        clickOn("#btnAction");

        waitForCondition(() -> !lookup("#outputArea").queryAs(TextArea.class).getText().isEmpty(), 2000);
        assertDoesNotThrow(() -> new java.math.BigInteger(lookup("#outputArea").queryAs(TextArea.class).getText()));
    }

    @Test
    void testActionBtnDisabledInitially() {
        clearAndWrite("#txtBits", "512");
        // Bevor Keys generiert wurden, darf der Button nicht klickbar sein
        verifyThat("#btnAction", isDisabled());

        // Nach Generierung muss er aktiv sein
        clickOn("#btnGenerateKeys");
        waitForCondition(() -> !lookup("#btnAction").query().isDisabled(), 10000);
        verifyThat("#btnAction", isEnabled());
    }

    @Test
    void testSeedEmptyFallback() {
        clearAndWrite("#txtSeed", ""); // Leer lassen
        clearAndWrite("#txtBits", "512");
        clearAndWrite("#txtRounds", "40");

        clickOn("#btnGenerateKeys");

        // Es sollte KEIN Fehler kommen, sondern "Schlüssel bereit!"
        waitForCondition(() -> {
            return lookup("#lblKeyStatus").queryAll().stream()
                    .anyMatch(node -> ((Label) node).getText().contains("bereit"));
        }, 10000);

        verifyThat("#lblKeyStatus", (Label l) -> l.getText().contains("Schlüssel bereit"));
    }
}