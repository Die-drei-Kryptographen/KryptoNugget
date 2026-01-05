package test.ui;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import main.ui.pages.rsaNumberPage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.function.BooleanSupplier;

import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isVisible;
import static org.testfx.matcher.control.LabeledMatchers.hasText;

public class rsaNumberUITest extends ApplicationTest {

    private rsaNumberPage page;

    @Override
    public void start(Stage stage) {
        page = new rsaNumberPage();
        // Erhöhe die Höhe auf mindestens 950 Pixel
        Scene scene = new Scene(page, 1000, 950);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Hilfsmethode zum sauberen Überschreiben von Feldern (Presets ignorieren)
     */
    private void clearAndWrite(String query, String text) {
        clickOn(query).push(KeyCode.SHORTCUT, KeyCode.A).push(KeyCode.BACK_SPACE).write(text);
    }

    private void waitForCondition(BooleanSupplier condition, int maxRetries, int delayMs) {
        int tries = 0;
        while (!condition.getAsBoolean() && tries < maxRetries) {
            WaitForAsyncUtils.waitForFxEvents();
            try { Thread.sleep(delayMs); } catch (InterruptedException ignored) {}
            tries++;
        }
    }

    @Test
    void testKeyGenerationAndEncryption() {
        // Bits auf 512 reduzieren für schnellere Testausführung
        clearAndWrite("#txtBits", "512");
        clearAndWrite("#txtRounds", "10");

        clickOn("#btnGenerateKeys");

        // Warten bis der Hintergrund-Thread fertig ist
        waitForCondition(() -> {
            try {
                return lookup("#lblKeyStatus").queryAs(Label.class).getText().contains("Schlüssel bereit");
            } catch (Exception e) { return false; }
        }, 100, 100);

        // Zahl eingeben und verschlüsseln
        clickOn("#inputArea").write("42069");
        clickOn("#btnAction");

        // Ergebnis prüfen (darf nicht leer und nicht die Originalzahl sein)
        verifyThat("#outputArea", (TextArea ta) ->
                !ta.getText().isEmpty() && !ta.getText().equals("42069")
        );
    }

    @Test
    void testModeSwitch() {
        // Prüfen ob der Button-Text korrekt mit den RadioButtons umschaltet
        clickOn("#rbDecrypt");
        verifyThat("#btnAction", hasText("Entschlüsseln"));

        clickOn("#rbEncrypt");
        verifyThat("#btnAction", hasText("Verschlüsseln"));
    }

    @Test
    void testInvalidInputError() {
        // 1. Keys generieren
        clickOn("#btnGenerateKeys");

        // 2. Warten, bis der Button AKTIV (enabled) wird
        waitForCondition(() -> {
            try {
                // Wir prüfen, ob der Button existiert UND nicht mehr disabled ist
                return !lookup("#btnAction").queryAs(Button.class).isDisabled();
            } catch (Exception e) {
                return false;
            }
        }, 100, 100);

        // 3. Jetzt ist der Button garantiert sichtbar und klickbar
        clickOn("#inputArea").write("UngueltigeZahl");
        clickOn("#btnAction");

        // Alert prüfen
        verifyThat("Bitte eine gültige Zahl eingeben.", isVisible());
        clickOn("OK");
    }

    @Test
    void testKeyPopupAndCopy() {
        clickOn("#btnGenerateKeys");
        waitForCondition(() -> {
            try { return lookup("#lblKeyStatus").queryAs(Label.class).getText().contains("bereit"); }
            catch (Exception e) { return false; }
        }, 100, 100);

        // Auf Vorschau klicken (Labels haben keine IDs, also über Text)
        clickOn("Public Key bereit (Klicken)");

        // Prüfen ob Popup offen ist und Schließen-Button funktioniert
        verifyThat("Kopieren", isVisible());
        clickOn("Schließen");
    }
}