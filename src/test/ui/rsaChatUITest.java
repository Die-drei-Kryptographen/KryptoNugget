package test.ui;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import main.ui.pages.rsaChatPage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import java.util.function.BooleanSupplier;
import static org.testfx.api.FxAssert.verifyThat;
import static org.junit.jupiter.api.Assertions.*;

public class rsaChatUITest extends ApplicationTest {

    private rsaChatPage page;

    @Override
    public void start(Stage stage) {
        page = new rsaChatPage();
        stage.setScene(new Scene(page, 1500, 1000));
        stage.show();
    }

    private void waitForCondition(BooleanSupplier condition, int timeoutMs) {
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < timeoutMs) {
            WaitForAsyncUtils.waitForFxEvents();
            if (condition.getAsBoolean()) return;
            try { Thread.sleep(100); } catch (InterruptedException ignored) {}
        }
        throw new AssertionError("Bedingung wurde innerhalb von " + timeoutMs + "ms nicht erfüllt.");
    }

    private void waitUntilEnabled(String query) {
        waitForCondition(() -> !lookup(query).query().isDisabled(), 15000);
    }

    @Test
    void createChatAndAddParticipant() {
        clickOn("#txtSeed").write("12345");
        // Bits auf 512 reduzieren für schnellere Tests
        doubleClickOn("#txtBits").push(KeyCode.CONTROL, KeyCode.A).push(KeyCode.BACK_SPACE).write("512");
        clickOn("#btnCreateChat");

        verifyThat("#statusLog", (TextArea ta) -> ta.getText().contains("RSA Chat erstellt"));

        clickOn("#txtParticipant").write("Alice");
        waitUntilEnabled("#btnAddParticipant"); // Warten bis Button bereit
        clickOn("#btnAddParticipant");

        waitForCondition(() -> lookup("#cbViewer").queryAs(ComboBox.class).getItems().contains("Alice"), 10000);
        verifyThat("#cbViewer", (ComboBox<?> cb) -> cb.getItems().contains("Alice"));
    }

    @Test
    void sendMessageBetweenParticipants() {
        clickOn("#txtSeed").write("69");
        doubleClickOn("#txtBits").push(KeyCode.CONTROL, KeyCode.A).push(KeyCode.BACK_SPACE).write("512");
        clickOn("#btnCreateChat");

        // Alice hinzufügen
        clickOn("#txtParticipant").write("Alice");
        waitUntilEnabled("#btnAddParticipant");
        clickOn("#btnAddParticipant");
        waitForCondition(() -> lookup("#cbViewer").queryAs(ComboBox.class).getItems().contains("Alice"), 10000);

        clickOn("#txtParticipant").write("Bob");
        waitUntilEnabled("#btnAddParticipant");
        clickOn("#btnAddParticipant");
        waitForCondition(() -> lookup("#cbViewer").queryAs(ComboBox.class).getItems().contains("Bob"), 10000);

        interact(() -> lookup("#cbViewer").queryAs(ComboBox.class).getSelectionModel().select("Alice"));
        interact(() -> lookup("#lvChatPartner").queryAs(ListView.class).getSelectionModel().select("Bob"));

        clickOn("#txtMessage").write("Hallo Bob!");
        waitUntilEnabled("#btnSend");
        clickOn("#btnSend");

        waitForCondition(() -> !lookup("#lvMessages").queryAs(ListView.class).getItems().isEmpty(), 5000);

        verifyThat("#lvMessages", (ListView<?> lv) -> lv.getItems().size() == 1);
    }

    @Test
    void testKeyPopupVisibility() {
        clickOn("#txtSeed").write("777");
        doubleClickOn("#txtBits").push(KeyCode.CONTROL, KeyCode.A).push(KeyCode.BACK_SPACE).write("512");
        clickOn("#btnCreateChat");
        clickOn("#txtParticipant").write("Alice");
        waitUntilEnabled("#btnAddParticipant");
        clickOn("#btnAddParticipant");
        waitForCondition(() -> lookup("#cbViewer").queryAs(ComboBox.class).getItems().contains("Alice"), 10000);

        interact(() -> lookup("#cbViewer").queryAs(ComboBox.class).getSelectionModel().select("Alice"));

        clickOn("Mein Schlüssel 🔑");

        verifyThat(".dialog-pane", Node::isVisible);

        type(KeyCode.ENTER);
    }

    @Test
    void testSignatureVerificationIcon() {
        // 1. Setup Chat & Teilnehmer
        clickOn("#txtSeed").write("42");
        doubleClickOn("#txtBits").push(KeyCode.CONTROL, KeyCode.A).push(KeyCode.BACK_SPACE).write("512");
        clickOn("#btnCreateChat");

        clickOn("#txtParticipant").write("Alice");
        waitUntilEnabled("#btnAddParticipant");
        clickOn("#btnAddParticipant");
        waitForCondition(() -> lookup("#cbViewer").queryAs(ComboBox.class).getItems().contains("Alice"), 8000);

        clickOn("#txtParticipant").write("Bob");
        waitUntilEnabled("#btnAddParticipant");
        clickOn("#btnAddParticipant");
        waitForCondition(() -> lookup("#cbViewer").queryAs(ComboBox.class).getItems().contains("Bob"), 8000);

        interact(() -> {
            lookup("#cbViewer").queryAs(ComboBox.class).getSelectionModel().select("Alice");
            lookup("#lvChatPartner").queryAs(ListView.class).getSelectionModel().select("Bob");
        });

        clickOn("#txtMessage").write("Signatur Test");
        clickOn("#btnSend");

        waitForCondition(() -> {
            return !lookup((javafx.scene.Node n) -> n instanceof Label && ((Label) n).getText().contains("✅"))
                    .queryAll().isEmpty();
        }, 5000);

        verifyThat("Du ✅", javafx.scene.Node::isVisible);
    }

    @Test
    void resetChatClearsEverything() {
        clickOn("#btnCreateChat");

        clickOn("Reset 🔄");

        verifyThat("#statusLog", (TextArea ta) -> ta.getText().contains("System wurde zurückgesetzt"));
        verifyThat("#cbViewer", (ComboBox<?> cb) -> cb.getItems().isEmpty());

        assertTrue(lookup("#btnShowMyKey").query().isDisabled());
    }

    @Test
    void testSignatureTamperingChangesIcon() {
        // 1. Setup
        clickOn("#txtSeed").write("123");
        doubleClickOn("#txtBits").write("1024");
        clickOn("#btnCreateChat");

        clickOn("#txtParticipant").write("Alice");
        clickOn("#btnAddParticipant");

        waitForCondition(() -> {
            ComboBox<String> cb = lookup("#cbViewer").queryAs(ComboBox.class);
            return cb.getItems().contains("Alice");
        }, 10000);

        clickOn("#txtParticipant").write("Bob");
        clickOn("#btnAddParticipant");
        waitForCondition(() -> {
            ComboBox<String> cb = lookup("#cbViewer").queryAs(ComboBox.class);
            return cb.getItems().contains("Bob");
        }, 10000);

        clickOn("#cbViewer").clickOn("Alice");
        clickOn("Bob");

        clickOn("#txtMessage").write("Test Nachricht");
        clickOn("#btnSend");

        waitForCondition(() -> {
            ListView<?> lv = lookup("#lvMessages").queryAs(ListView.class);
            return !lv.getItems().isEmpty();
        }, 5000);

        clickOn("Details...");

        clickOn("#areaSigTamper")
                .push(KeyCode.SHORTCUT, KeyCode.A)
                .push(KeyCode.BACK_SPACE)
                .write("FALSCHE_SIGNATUR_123");

        clickOn("OK");

        waitForCondition(() -> {
            return lookup(".label").queryAll().stream()
                    .anyMatch(node -> ((Label) node).getText().contains("❌"));
        }, 5000);

        boolean hasErrorIcon = lookup(".label").queryAll().stream()
                .anyMatch(node -> ((Label) node).getText().contains("❌"));
        assertTrue(hasErrorIcon, "Das Icon sollte nach der Manipulation auf ❌ gewechselt haben!");
    }
}