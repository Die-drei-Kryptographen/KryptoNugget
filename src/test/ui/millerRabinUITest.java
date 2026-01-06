package test.ui;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import main.ui.pages.millerRabinPage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import static org.testfx.api.FxAssert.verifyThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class millerRabinUITest extends ApplicationTest {

    private millerRabinPage page;

    @Override
    public void start(Stage stage) {
        page = new millerRabinPage();

        stage.setScene(new Scene(page, 800, 600));
        stage.show();
    }

    private void clearAndWrite(String query, String text) {
        clickOn(query).push(KeyCode.SHORTCUT, KeyCode.A).push(KeyCode.BACK_SPACE).write(text);
    }

    /* ---------- Gültige Primzahl ---------- */
    @Test
    void primeNumberShowsPositiveResult() {
        clickOn("#txtNumber").write("7");
        clickOn("#txtRounds").write("5");
        clickOn("#btnTest");

        verifyThat("#lblResult", lbl -> ((Label) lbl).getText().contains("wahrscheinlich eine Primzahl"));
    }

    /* ---------- Zusammengesetzte Zahl ---------- */
    @Test
    void compositeNumberShowsNegativeResult() {
        clickOn("#txtNumber").write("9");
        clickOn("#txtRounds").write("5");
        clickOn("#btnTest");

        verifyThat("#lblResult", lbl -> ((Label) lbl).getText().contains("ist zusammengesetzt"));
    }

    /* ---------- Gerade Zahl ---------- */
    @Test
    void evenNumberShowsError() {
        clickOn("#txtNumber").write("8");
        clickOn("#txtRounds").write("5");
        clickOn("#btnTest");

        verifyThat("#lblResult", lbl -> ((Label) lbl).getText().contains("gerade Zahl"));
    }

    /* ---------- Ungültige Eingabe ---------- */
    @Test
    void invalidInputShowsError() {
        clickOn("#txtNumber").write("abc");
        clickOn("#txtRounds").write("xyz");
        clickOn("#btnTest");

        verifyThat("#lblResult", lbl -> ((Label) lbl).getText().contains("Ungültige Eingabe"));
    }

    /* ---------- Große Primzahl (RSA-Niveau) ---------- */
    @Test
    void testLargePrimeNumber() {
        // Eine bekannte 100-Bit Primzahl
        String largePrime = "1267650600228229401496703205653";
        clearAndWrite("#txtNumber", largePrime);
        clearAndWrite("#txtRounds", "20");
        clickOn("#btnTest");

        verifyThat("#lblResult", (Label l) ->
                l.getText().contains("wahrscheinlich eine Primzahl") &&
                        l.getStyle().contains("green")
        );
    }

    /* ---------- Grenzfall: Die Zahl 2 ---------- */
    /* ---------- Grenzfall: Die Zahl 2 ---------- */
    @Test
    void testNumberTwoHandling() {
        clearAndWrite("#txtNumber", "2");
        clearAndWrite("#txtRounds", "10");
        clickOn("#btnTest");

        // Der Test muss den exakten Wortlaut deiner Sonderfall-Behandlung kennen
        verifyThat("#lblResult", (Label l) -> l.getText().contains("einzige gerade) Primzahl"));
    }

    /* ---------- Grenzfall: Die Zahl 1 ---------- */
    @Test
    void testNumberOneHandling() {
        clearAndWrite("#txtNumber", "1");
        clearAndWrite("#txtRounds", "10");
        clickOn("#btnTest");

        // Prüfen, ob die 1 korrekt als "keine Primzahl" erkannt wird
        verifyThat("#lblResult", (Label l) -> l.getText().contains("keine Primzahl"));
    }

    /* ---------- Fehlende Runden ---------- */
    @Test
    void testMissingRoundsShowsError() {
        clearAndWrite("#txtNumber", "17");
        clearAndWrite("#txtRounds", ""); // Feld leer lassen
        clickOn("#btnTest");

        verifyThat("#lblResult", (Label l) ->
                l.getText().contains("Ungültige Eingabe") &&
                        l.getStyle().contains("orange")
        );
    }

    /* ---------- Farbtest (UI-Konsistenz) ---------- */
    @Test
    void testResultColorsChange() {
        // Teste Rot bei zusammengesetzter Zahl
        clearAndWrite("#txtNumber", "15");
        clearAndWrite("#txtRounds", "5");
        clickOn("#btnTest");
        verifyThat("#lblResult", (Label l) -> l.getStyle().contains("red"));

        // Teste Grün bei Primzahl
        clearAndWrite("#txtNumber", "13");
        clickOn("#btnTest");
        verifyThat("#lblResult", (Label l) -> l.getStyle().contains("green"));
    }

    /* ---------- Miller-Rabin mit 0 Runden ---------- */
    @Test
    void testZeroRounds() {
        clearAndWrite("#txtNumber", "17");
        clearAndWrite("#txtRounds", "0");
        clickOn("#btnTest");

        // Miller-Rabin gibt bei 0 Runden oft standardmäßig true zurück,
        // da keine Zeugen für Zusammengesetztheit gefunden werden können.
        verifyThat("#lblResult", (Label l) -> !l.getText().isEmpty());
    }
}
