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

    @Test
    void testLargeNumberGeneration() {
        // Testet, ob der Generator auch mit sehr großen BigIntegers (über Long.MAX_VALUE) umgehen kann
        String largeLower = "1000000000000000000000";
        String largeUpper = "1000000000000000005000";

        clearAndWrite("#txtRounds", "5");
        clearAndWrite("#txtLower", largeLower);
        clearAndWrite("#txtUpper", largeUpper);
        clickOn("#btnGenerate");

        WaitForAsyncUtils.waitForFxEvents();

        verifyThat("#txtResult", (TextArea ta) -> {
            BigInteger res = new BigInteger(ta.getText().trim());
            BigInteger lower = new BigInteger(largeLower);
            BigInteger upper = new BigInteger(largeUpper);
            return res.compareTo(lower) >= 0 && res.compareTo(upper) <= 0;
        });
    }

    @Test
    void testColorChangeOnSuccessAndError() {
        // 1. Proviziere Fehler (Orange)
        clearAndWrite("#txtRounds", "10");
        clearAndWrite("#txtLower", "500");
        clearAndWrite("#txtUpper", "100"); // Lower > Upper
        clickOn("#btnGenerate");

        verifyThat("#txtResult", (TextArea ta) -> ta.getStyle().contains("-fx-text-fill: orange;"));

        // 2. Erzeuge Erfolg (Grün)
        clearAndWrite("#txtLower", "100");
        clearAndWrite("#txtUpper", "500");
        clickOn("#btnGenerate");

        verifyThat("#txtResult", (TextArea ta) -> ta.getStyle().contains("-fx-text-fill: green;"));
    }

    @Test
    void testEmptyFieldsShowInvalidInput() {
        // Testet, was passiert wenn Felder leer gelassen werden
        clearAndWrite("#txtRounds", "");
        clearAndWrite("#txtLower", "100");
        clearAndWrite("#txtUpper", "200");

        clickOn("#btnGenerate");

        verifyThat("#txtResult", (TextArea ta) -> ta.getText().equals("Ungültige Eingabe!"));
    }

    @Test
    void testNegativeNumbersHandling() {
        // Falls dein Generator negative Grenzen erlaubt, sollte er trotzdem im Bereich bleiben.
        // Falls er sie nicht erlaubt, sollte "Ungültige Eingabe" oder die Fehlermeldung kommen.
        clearAndWrite("#txtRounds", "10");
        clearAndWrite("#txtLower", "-100");
        clearAndWrite("#txtUpper", "-10");

        clickOn("#btnGenerate");

        verifyThat("#txtResult", (TextArea ta) -> {
            String txt = ta.getText();
            if(txt.contains("Ungültige") || txt.contains("Fehler")) return true;
            BigInteger res = new BigInteger(txt);
            return res.compareTo(BigInteger.valueOf(-100)) >= 0;
        });
    }

    @Test
    void testZeroRounds() {
        // Miller-Rabin mit 0 Runden ist mathematisch unsicher, sollte aber nicht abstürzen
        clearAndWrite("#txtRounds", "0");
        clearAndWrite("#txtLower", "100");
        clearAndWrite("#txtUpper", "200");

        clickOn("#btnGenerate");

        // Prüfen, ob trotzdem eine Zahl generiert wurde (oder eine Fehlermeldung kommt)
        verifyThat("#txtResult", (TextArea ta) -> !ta.getText().isEmpty());
    }
}