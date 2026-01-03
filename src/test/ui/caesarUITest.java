package test.ui;

import javafx.scene.Scene;
import javafx.stage.Stage;
import main.ui.pages.caesarPage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.matcher.control.LabeledMatchers;
import org.testfx.matcher.control.TextInputControlMatchers;

import static org.testfx.api.FxAssert.verifyThat;

public class caesarUITest extends ApplicationTest {

    private caesarPage page;

    @Override
    public void start(Stage stage) {
        page = new caesarPage(); // fx:id bereits im Konstruktor gesetzt

        stage.setScene(new Scene(page, 800, 600));
        stage.show();
    }

    /* ---------- Initialzustand ---------- */
    @Test
    void initialModeIsEncrypt() {
        verifyThat("#actionBtn", LabeledMatchers.hasText("Verschlüsseln"));
    }

    /* ---------- Encrypt ---------- */
    @Test
    void encryptValidInput() {
        clickOn("#inputArea").write("ABC");
        clickOn("#keyField").write("1");
        clickOn("#actionBtn");

        verifyThat("#outputArea", TextInputControlMatchers.hasText("BCD"));
    }

    /* ---------- Decrypt ---------- */
    @Test
    void decryptValidInput() {
        clickOn("Entschlüsseln");

        clickOn("#inputArea").write("BCD");
        clickOn("#keyField").write("1");
        clickOn("#actionBtn");

        verifyThat("#outputArea", TextInputControlMatchers.hasText("ABC"));
    }

    /* ---------- Fehlerfall ---------- */
    @Test
    void invalidKeyShowsErrorInEncryptMode() {
        clickOn("#inputArea").write("TEST");
        clickOn("#keyField").write("abc");
        clickOn("#actionBtn");

        verifyThat("#outputArea",
                TextInputControlMatchers.hasText("FEHLER: Bitte einen gültigen Schlüssel (0-25) eingeben."));
    }

    @Test
    void invalidKeyShowsErrorInDecryptMode() {
        clickOn("Entschlüsseln");

        clickOn("#inputArea").write("TEST");
        clickOn("#keyField").write("!");
        clickOn("#actionBtn");

        verifyThat("#inputArea",
                TextInputControlMatchers.hasText("FEHLER: Bitte einen gültigen Schlüssel (0-25) eingeben."));
    }

    /* ---------- Moduswechsel ---------- */
    @Test
    void modeSwitchClearsFields() {
        clickOn("#inputArea").write("ABC");
        clickOn("#keyField").write("1");

        clickOn("Entschlüsseln");

        verifyThat("#inputArea", TextInputControlMatchers.hasText(""));
        verifyThat("#outputArea", TextInputControlMatchers.hasText(""));
    }
}
