package test.ui;

import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import main.ui.pages.randomPrimeGeneratorPage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.math.BigInteger;

import static org.testfx.api.FxAssert.verifyThat;

public class randomPrimeGeneratorUITest extends ApplicationTest {

    private randomPrimeGeneratorPage page;

    @Override
    public void start(Stage stage) {
        page = new randomPrimeGeneratorPage();
        // Großes Fenster, damit alles sichtbar ist
        stage.setScene(new Scene(page, 900, 850));
        stage.show();
    }

    private void clearAndWrite(String query, String text) {
        // Diese Methode löscht das Feld wirklich komplett vor dem Schreiben
        clickOn(query).push(KeyCode.SHORTCUT, KeyCode.A).push(KeyCode.BACK_SPACE).write(text);
    }

    @Test
    void generatePseudoPrimeWorks() {
        // Vor dem Test das Ergebnisfeld leeren
        interact(() -> lookup("#txtResult").queryAs(TextArea.class).clear());

        clearAndWrite("#txtRounds", "10");
        clearAndWrite("#txtLower", "1000");
        clearAndWrite("#txtUpper", "1100");
        clickOn("#btnGenerate");

        WaitForAsyncUtils.waitForFxEvents();

        verifyThat("#txtResult", (TextArea ta) -> {
            String text = ta.getText().trim();
            try {
                BigInteger val = new BigInteger(text);
                return val.compareTo(BigInteger.valueOf(1000)) >= 0 &&
                        val.compareTo(BigInteger.valueOf(1100)) <= 0;
            } catch (Exception e) { return false; }
        });
    }

    @Test
    void lowerGreaterOrEqualUpperShowsError() {
        // Alle Felder putzen, damit keine "Ungültige Eingabe" provoziert wird
        clearAndWrite("#txtRounds", "10");
        clearAndWrite("#txtLower", "1200");
        clearAndWrite("#txtUpper", "1100");

        clickOn("#btnGenerate");
        WaitForAsyncUtils.waitForFxEvents();

        // Wir prüfen direkt den Textinhalt ohne Matchers-Klasse
        verifyThat("#txtResult", (TextArea ta) ->
                ta.getText().contains("Fehler: Untere Grenze muss kleiner als obere Grenze sein!")
        );
    }

    @Test
    void invalidInputShowsError() {
        // Hier provozieren wir den "Ungültige Eingabe" Fehler
        clearAndWrite("#txtRounds", "abc");
        clearAndWrite("#txtLower", "100");
        clearAndWrite("#txtUpper", "200");

        clickOn("#btnGenerate");
        WaitForAsyncUtils.waitForFxEvents();

        verifyThat("#txtResult", (TextArea ta) ->
                ta.getText().contains("Ungültige Eingabe!")
        );
    }
}