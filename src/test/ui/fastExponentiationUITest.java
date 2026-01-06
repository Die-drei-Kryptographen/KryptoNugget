package test.ui;

import javafx.scene.Scene;
import javafx.stage.Stage;
import main.ui.pages.fastExponentiationPage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.matcher.control.TextInputControlMatchers;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import static org.testfx.api.FxAssert.verifyThat;

public class fastExponentiationUITest extends ApplicationTest {

    private fastExponentiationPage page;

    @Override
    public void start(Stage stage) {
        page = new fastExponentiationPage();

        // fx:id direkt im Konstruktor von fastExponentiationPage setzen:
        // txtBase, txtExponent, btnCalc, txtResult
        page.lookupAll(".text-field").forEach(node -> {
            String prompt = ((javafx.scene.control.TextField) node).getPromptText();
            if ("Zahl eingeben".equals(prompt)) ((javafx.scene.control.TextField) node).setId("txtBase");
            if ("Exponent eingeben".equals(prompt)) ((javafx.scene.control.TextField) node).setId("txtExponent");
        });

        page.lookupAll(".button").forEach(node -> ((javafx.scene.control.Button) node).setId("btnCalc"));
        page.lookupAll(".text-area").forEach(node -> ((javafx.scene.control.TextArea) node).setId("txtResult"));

        stage.setScene(new Scene(page, 800, 600));
        stage.show();
    }

    /* ---------- Gültige Eingaben ---------- */
    @Test
    void validInputCalculatesResult() {
        clickOn("#txtBase").write("2");
        clickOn("#txtExponent").write("10");
        clickOn("#btnCalc");

        verifyThat("#txtResult", TextInputControlMatchers.hasText("1024"));
    }

    /* ---------- Fehlerhafte Eingaben ---------- */
    @Test
    void invalidInputShowsError() {
        clickOn("#txtBase").write("abc");
        clickOn("#txtExponent").write("10");
        clickOn("#btnCalc");

        verifyThat("#txtResult", TextInputControlMatchers.hasText("Ungültige Eingabe!"));
    }

    @Test
    void emptyInputShowsError() {
        clickOn("#btnCalc");

        verifyThat("#txtResult", TextInputControlMatchers.hasText("Ungültige Eingabe!"));
    }

    // Hilfsmethode zum Leeren und Schreiben
    private void clearAndWrite(String query, String text) {
        clickOn(query).push(KeyCode.SHORTCUT, KeyCode.A).push(KeyCode.BACK_SPACE).write(text);
    }

    /* ---------- Mathematische Grenzfälle ---------- */
    @Test
    void testExponentZero() {
        clearAndWrite("#txtBase", "12345");
        clearAndWrite("#txtExponent", "0");
        clickOn("#btnCalc");

        // Jede Zahl (außer 0^0, was hier oft auch 1 definiert wird) hoch 0 ist 1
        verifyThat("#txtResult", (TextArea ta) -> ta.getText().equals("1"));
    }

    @Test
    void testExponentOne() {
        clearAndWrite("#txtBase", "987654321");
        clearAndWrite("#txtExponent", "1");
        clickOn("#btnCalc");

        // Zahl hoch 1 bleibt die Zahl
        verifyThat("#txtResult", (TextArea ta) -> ta.getText().equals("987654321"));
    }

    /* ---------- Große Zahlen (BigInteger Test) ---------- */
    @Test
    void testLargeCalculation() {
        // 2^100 ist eine sehr lange Zahl, die in ein TextArea passen muss
        clearAndWrite("#txtBase", "2");
        clearAndWrite("#txtExponent", "100");
        clickOn("#btnCalc");

        String expected = "1267650600228229401496703205376";
        verifyThat("#txtResult", (TextArea ta) -> ta.getText().equals(expected));
    }

    /* ---------- UI-Feedback: Farben ---------- */
    @Test
    void testResultColorFeedback() {
        // Erfolgreich -> Grün
        clearAndWrite("#txtBase", "2");
        clearAndWrite("#txtExponent", "2");
        clickOn("#btnCalc");
        verifyThat("#txtResult", (TextArea ta) -> ta.getStyle().contains("green"));

        // Fehler -> Orange
        clearAndWrite("#txtBase", "keineZahl");
        clickOn("#btnCalc");
        verifyThat("#txtResult", (TextArea ta) -> ta.getStyle().contains("orange"));
    }

    /* ---------- Reset-Verhalten ---------- */
    @Test
    void testConsecutiveCalculations() {
        // Erste Rechnung
        clearAndWrite("#txtBase", "3");
        clearAndWrite("#txtExponent", "3");
        clickOn("#btnCalc");

        // Zweite Rechnung ohne manuelles Löschen des Ergebnisses
        clearAndWrite("#txtBase", "2");
        clearAndWrite("#txtExponent", "3");
        clickOn("#btnCalc");

        // Das alte Ergebnis "27" muss durch "8" ersetzt worden sein
        verifyThat("#txtResult", (TextArea ta) -> ta.getText().equals("8"));
    }
}
