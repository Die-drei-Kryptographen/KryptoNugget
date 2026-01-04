package test.ui;

import javafx.scene.Scene;
import javafx.stage.Stage;
import main.ui.pages.fastExponentiationPage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.matcher.control.TextInputControlMatchers;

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
}
