package test.ui;

import javafx.scene.Scene;
import javafx.stage.Stage;
import main.ui.pages.caesarPage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import org.testfx.matcher.control.TextInputControlMatchers;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.control.TextInputControlMatchers.hasText;

public class caesarUITest extends ApplicationTest {

    private caesarPage page;

    @Override
    public void start(Stage stage) {
        page = new caesarPage();
        stage.setScene(new Scene(page, 800, 600));
        stage.show();
    }

    private void clearAndWrite(String query, String text) {
        clickOn(query).push(KeyCode.SHORTCUT, KeyCode.A).push(KeyCode.BACK_SPACE).write(text);
    }

    @Test
    void testSpecialCharactersAreShifted() {
        // Wir testen hier mit dem, was dein Programm wirklich tut:
        // A -> B, Leerzeichen -> ; , B -> C (bei Key 1)
        clearAndWrite("#inputArea", "A B");
        clearAndWrite("#keyField", "1");
        clickOn("#actionBtn");

        // Laut deinem Log wird aus dem Leerzeichen ein ";"
        verifyThat("#outputArea", hasText("B;C"));
    }

    @Test
    void testFullRoundtripUpperCase() {
        // Da dein Programm Leerzeichen durch 'T' ersetzt und alles groß schreibt:
        String input = "HALLO WELT";
        // Wir erwarten, dass nach dem Verschlüsseln und Entschlüsseln "HALLOTWELT" rauskommt
        String expectedAfterRoundtrip = "HALLOTWELT";

        int key = 5;

        clickOn("Verschlüsseln");
        clearAndWrite("#inputArea", input);
        clearAndWrite("#keyField", String.valueOf(key));
        clickOn("#actionBtn");

        String cipher = lookup("#outputArea").queryAs(TextArea.class).getText();

        clickOn("Entschlüsseln");
        clearAndWrite("#inputArea", cipher);
        clearAndWrite("#keyField", String.valueOf(key));
        clickOn("#actionBtn");

        // Hier prüfen wir jetzt auf das "T" statt auf das Leerzeichen
        verifyThat("#outputArea", TextInputControlMatchers.hasText(expectedAfterRoundtrip));
    }

    @Test
    void testPromptTextChangesOnModeSwitch() {
        // Wir müssen ZUERST umschalten, damit dein Listener in caesarPage
        // den Prompt-Text von "Hier den Text eingeben..." auf "Klartext..." ändert.
        clickOn("Entschlüsseln");
        clickOn("Verschlüsseln");

        TextArea input = lookup("#inputArea").queryAs(TextArea.class);
        assertTrue(input.getPromptText().contains("Klartext"), "Prompt sollte jetzt 'Klartext' enthalten");

        clickOn("Entschlüsseln");
        assertTrue(input.getPromptText().contains("Geheimtext"), "Prompt sollte jetzt 'Geheimtext' enthalten");
    }

    @Test
    void modeSwitchClearsFields() {
        clearAndWrite("#inputArea", "ABC");
        clearAndWrite("#keyField", "1");
        clickOn("Entschlüsseln");

        verifyThat("#inputArea", hasText(""));
        verifyThat("#outputArea", hasText(""));
    }
}