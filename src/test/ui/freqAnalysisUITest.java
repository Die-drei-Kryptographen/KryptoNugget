package test.ui;

import javafx.scene.Scene;
import javafx.stage.Stage;
import main.ui.pages.freqAnalysisPage;
import main.ui.pages.freqAnalysisPage.LetterFrequency;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import org.testfx.matcher.control.TextInputControlMatchers;

import static org.testfx.api.FxAssert.verifyThat;

public class freqAnalysisUITest extends ApplicationTest {

    private freqAnalysisPage page;

    @Override
    public void start(Stage stage) {
        page = new freqAnalysisPage(); // fx:id bereits im Konstruktor gesetzt
        stage.setScene(new Scene(page, 1000, 600));
        stage.show();
    }

    /* ---------- Gültige Eingabe ---------- */
    @Test
    void validInputFillsTableAndChart() {
        // sicherstellen, dass Scene vollständig gerendert ist
        WaitForAsyncUtils.waitForFxEvents();

        clickOn("#inputTextArea").write("AABBC");
        clickOn("#freqCountField").eraseText(1).write("1");
        clickOn("#analyzeButton");

        // Tabelle enthält Einträge
        verifyThat("#freqTable", table -> ((javafx.scene.control.TableView<?>) table).getItems().size() > 0);
    }

    /* ---------- Ungültige Gruppengröße ---------- */
    @Test
    void invalidGroupSizeResetsToDefault() {
        WaitForAsyncUtils.waitForFxEvents();

        clickOn("#inputTextArea").write("ABC");
        clickOn("#freqCountField").eraseText(1).write("xyz"); // ungültig
        clickOn("#analyzeButton");

        // freqCountField sollte wieder "1" sein
        verifyThat("#freqCountField", TextInputControlMatchers.hasText("1"));
    }

    /* ---------- Leere Eingabe ---------- */
    @Test
    void emptyInputDoesNotCrash() {
        WaitForAsyncUtils.waitForFxEvents();

        clickOn("#inputTextArea").eraseText(0);
        clickOn("#freqCountField").eraseText(1).write("1");
        clickOn("#analyzeButton");

        // Tabelle sollte leer sein
        verifyThat("#freqTable", table -> ((javafx.scene.control.TableView<?>) table).getItems().isEmpty());
    }
}
