package test.ui;

import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import main.ui.pages.gghPage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import org.testfx.matcher.control.TextInputControlMatchers;
import javafx.scene.control.Button;
import static org.testfx.api.FxAssert.verifyThat;
import static org.junit.jupiter.api.Assertions.*;

import static org.testfx.api.FxAssert.verifyThat;

public class gghUITest extends ApplicationTest {

    private gghPage page;

    // Hilfsmethode zum sauberen Überschreiben von Textfeldern
    private void clearAndWrite(String query, String text) {
        clickOn(query).push(KeyCode.SHORTCUT, KeyCode.A).push(KeyCode.BACK_SPACE).write(text);
    }
    @Override
    public void start(Stage stage) {
        page = new gghPage();

        // IDs setzen, falls noch nicht gesetzt
        page.lookupAll(".text-area").forEach(node -> {
            if(node == page.lookup(".text-area")) node.setId("inputArea");
        });
        page.lookupAll(".button").forEach(node -> {
            if(node == page.lookup(".button")) node.setId("actionBtn");
        });

        stage.setScene(new Scene(page, 1000, 800));
        stage.show();
    }

    @Test
    void keyGenerationEnablesActionButton() {
        WaitForAsyncUtils.waitForFxEvents();

        // Eingabefelder füllen
        clickOn("#txtN").eraseText(1).write("3");
        clickOn("#txtB").eraseText(3).write("100");
        clickOn("#txtX").eraseText(1).write("5");
        clickOn("#txtK").eraseText(3).write("1,2");

        clickOn("#btnGen");

        // Prüfen, ob Action-Button nun aktiviert ist
        verifyThat("#actionBtn", node -> !node.isDisable());
    }

    @Test
    void encryptDecryptFlowAddsToHistory() {
        WaitForAsyncUtils.waitForFxEvents();

        // Key generieren
        clickOn("#txtN").eraseText(1).write("3");
        clickOn("#txtB").eraseText(3).write("100");
        clickOn("#txtX").eraseText(1).write("5");
        clickOn("#txtK").eraseText(3).write("1,2");
        clickOn("#btnGen");

        // Input schreiben und verschlüsseln
        clickOn("#inputArea").write("1,2,3");
        clickOn("#actionBtn"); // Verschlüsseln

        verifyThat("#outputHistory", ta -> ((TextArea) ta).getText().contains("ENCRYPT"));

        // Umschalten auf Entschlüsseln
        clickOn("Entschlüsseln");
        clickOn("#inputArea").write("4,5,6"); // Beispielwert
        clickOn("#actionBtn"); // Entschlüsseln

        verifyThat("#outputHistory", ta -> ((TextArea) ta).getText().contains("DECRYPT"));
    }


    @Test
    void clearHistoryButtonWorks() {
        WaitForAsyncUtils.waitForFxEvents();

        clickOn("#outputHistory").write("Test History");
        clickOn("#btnClear");

        verifyThat("#outputHistory", TextInputControlMatchers.hasText(""));
    }

    /* ---------- Fehlerbehandlung: Ungültige KeyGen Parameter ---------- */
    @Test
    void testInvalidKeyGenParameters() {
        // Buchstaben statt Zahlen eingeben
        clearAndWrite("#txtN", "abc");
        clickOn("#btnGen");

        // Prüfen, ob eine Fehlermeldung in der Historie erscheint
        verifyThat("#outputHistory", (TextArea ta) ->
                ta.getText().contains("❌ FEHLER") && ta.getText().contains("KeyGen fehlgeschlagen")
        );

        // Der Action-Button sollte weiterhin deaktiviert bleiben
        Button actionBtn = lookup("#actionBtn").queryAs(Button.class);
        assertTrue(actionBtn.isDisable(), "Action-Button sollte bei Fehler deaktiviert bleiben");
    }

    /* ---------- Validierung: Leere Vektor-Eingabe ---------- */
    @Test
    void testEmptyVectorInputError() {
        // Erst gültigen Key generieren, um Button freizuschalten
        clickOn("#btnGen");

        // Input Area leer lassen oder nur Leerzeichen
        clearAndWrite("#inputArea", "   ");
        clickOn("#actionBtn");

        // Prüfen, ob die RuntimeException aus parseVector abgefangen wurde
        verifyThat("#outputHistory", (TextArea ta) -> ta.getText().contains("Eingabe ist leer!"));
    }

    /* ---------- Formatierung: Alternative Vektor-Schreibweisen ---------- */
    @Test
    void testVectorParsingRobustness() {
        clickOn("#btnGen");

        // Dein Code nutzt input.replaceAll("[\\[\\]\\s]", ""),
        // daher sollten Klammern [1,2,3] auch funktionieren
        clearAndWrite("#inputArea", "[10, 20, 30]");
        clickOn("#actionBtn");

        // Prüfen, ob der Log den Vektor korrekt übernommen hat (ohne Klammern im Log-Tag)
        verifyThat("#outputHistory", (TextArea ta) -> ta.getText().contains("10, 20, 30"));
    }

    /* ---------- UI-State: Button Text & Farbe bei Moduswechsel ---------- */
    @Test
    void testModeToggleChangesButton() {
        Button actionBtn = lookup("#actionBtn").queryAs(Button.class);

        // Standard: Verschlüsseln
        assertEquals("Verschlüsseln", actionBtn.getText());

        // Klick auf RadioButton "Entschlüsseln"
        clickOn("Entschlüsseln");
        assertEquals("Entschlüsseln", actionBtn.getText());

        // Prüfen, ob die Farbe gewechselt hat (dein Code setzt #27ae60 für Decrypt)
        assertTrue(actionBtn.getStyle().contains("#27ae60"));

        // Zurückwechseln
        clickOn("Verschlüsseln");
        assertEquals("Verschlüsseln", actionBtn.getText());
        assertTrue(actionBtn.getStyle().contains("#3498db"));
    }

    /* ---------- Stresstest: Große Dimensionen ---------- */
    @Test
    void testLargeDimensionPerformanceUI() {
        // Dimension n=10 (kann bei Gitterverfahren schon etwas dauern)
        clearAndWrite("#txtN", "10");
        clickOn("#btnGen");

        // Warten auf KeyGen (längeres Timeout)
        WaitForAsyncUtils.waitForFxEvents();

        verifyThat("#outputHistory", (TextArea ta) -> ta.getText().contains("🔓 Öffentlicher Schlüssel"));
    }
}
