package test.ui;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import main.ui.pages.rsaChatPage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import java.util.Optional;
import java.util.function.BooleanSupplier;

import static org.testfx.api.FxAssert.verifyThat;

public class rsaChatUITest extends ApplicationTest {

    private rsaChatPage page;

    @Override
    public void start(Stage stage) {
        page = new rsaChatPage();
        stage.setScene(new Scene(page, 1000, 700));
        stage.show();
    }

    /**
     * Hilfsmethode, um ein Feld sicher zu leeren, bevor neuer Text geschrieben wird.
     */
    private void clearAndWrite(String query, String text) {
        doubleClickOn(query).push(KeyCode.SHORTCUT, KeyCode.A).push(KeyCode.BACK_SPACE).write(text);
    }

    private void waitForCondition(BooleanSupplier condition, int maxRetries, int delayMs) {
        int tries = 0;
        while (!condition.getAsBoolean() && tries < maxRetries) {
            WaitForAsyncUtils.waitForFxEvents();
            try { Thread.sleep(delayMs); } catch (InterruptedException ignored) {}
            tries++;
        }
    }

    @Test
    void createChatAndAddParticipant() {
        // Felder leeren und Werte setzen (Presets werden ignoriert)
        clickOn("#txtSeed").write("12345");
        clearAndWrite("#txtBits", "512");
        clearAndWrite("#txtRounds", "10");

        clickOn("#btnCreateChat");

        WaitForAsyncUtils.waitForFxEvents();

        verifyThat("#statusLog", (TextArea ta) -> ta.getText().contains("RSA Chat erstellt"));

        clickOn("#txtParticipant").write("Alice");
        clickOn("#btnAddParticipant");

        waitForCondition(
                () -> lookup("#cbViewer").queryAs(ComboBox.class).getItems().contains("Alice"),
                50, 100
        );

        verifyThat("#cbViewer", (ComboBox<?> cb) -> cb.getItems().contains("Alice"));
    }

    @Test
    void sendMessageBetweenParticipants() {
        // Hier lassen wir die Bits/Runden einfach auf den Presets (2048/40)
        clickOn("#txtSeed").write("123");
        clickOn("#btnCreateChat");
        WaitForAsyncUtils.waitForFxEvents();

        clickOn("#txtParticipant").write("Alice");
        clickOn("#btnAddParticipant");
        waitForCondition(() -> lookup("#cbViewer").queryAs(ComboBox.class).getItems().contains("Alice"), 50, 100);

        clickOn("#txtParticipant").write("Bob");
        clickOn("#btnAddParticipant");
        waitForCondition(() -> lookup("#cbViewer").queryAs(ComboBox.class).getItems().contains("Bob"), 50, 100);

        interact(() -> {
            lookup("#cbViewer").queryAs(ComboBox.class).getSelectionModel().select("Alice");
        });

        interact(() -> {
            lookup("#lvChatPartner").queryAs(ListView.class).getSelectionModel().select("Bob");
        });

        clickOn("#txtMessage").write("Hallo Bob!");
        clickOn("#btnSend");

        waitForCondition(
                () -> !lookup("#lvMessages").queryAs(ListView.class).getItems().isEmpty(),
                50, 100
        );

        verifyThat("#lvMessages", (ListView<?> lv) -> !lv.getItems().isEmpty());
    }

    @Test
    void resetChatClearsEverything() {
        clickOn("#btnCreateChat");
        WaitForAsyncUtils.waitForFxEvents();

        clickOn("#txtParticipant").write("Alice");
        clickOn("#btnAddParticipant");
        waitForCondition(() -> lookup("#cbViewer").queryAs(ComboBox.class).getItems().contains("Alice"), 50, 100);

        // Reset-Button über Text suchen (da keine ID vergeben wurde)
        Optional<Button> resetBtn = lookup(".button")
                .queryAllAs(Button.class)
                .stream()
                .filter(b -> b.getText().contains("Reset"))
                .findFirst();

        resetBtn.ifPresent(b -> interact(b::fire));
        WaitForAsyncUtils.waitForFxEvents();

        verifyThat("#statusLog", (TextArea ta) -> ta.getText().contains("System wurde zurückgesetzt"));
        verifyThat("#cbViewer", (ComboBox<?> cb) -> cb.getItems().isEmpty());
        verifyThat("#lvChatPartner", (ListView<?> lv) -> lv.getItems().isEmpty());
        verifyThat("#lvMessages", (ListView<?> lv) -> lv.getItems().isEmpty());
    }
}