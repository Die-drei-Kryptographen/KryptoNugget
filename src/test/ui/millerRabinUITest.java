package test.ui;

import javafx.scene.Scene;
import javafx.scene.control.Label;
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
}
