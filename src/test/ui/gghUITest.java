package test.ui;

import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import main.ui.pages.gghPage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import org.testfx.matcher.control.TextInputControlMatchers;

import static org.testfx.api.FxAssert.verifyThat;

public class gghUITest extends ApplicationTest {

    private gghPage page;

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
}
