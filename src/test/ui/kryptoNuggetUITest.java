package test.ui;

import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;
import main.ui.kryptoNuggetFrontend;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isVisible;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class kryptoNuggetUITest extends ApplicationTest {

    @Override
    public void start(Stage stage) throws Exception {
        new kryptoNuggetFrontend().start(stage);
    }

    @Test
    void testNavigation() {
        // Sicherstellen, dass die App geladen ist
        verifyThat("Willkommen bei KryptoNugget", isVisible());

        // 1. Navigation zum RSA-Modus
        clickOn("#navRSA");
        // Warten, bis die UI den Austausch der Page im StackPane verarbeitet hat
        WaitForAsyncUtils.waitForFxEvents();
        verifyThat("RSA Zahlenmodus", isVisible());

        // 2. Navigation zum Primzahlgenerator
        clickOn("#navPrime");
        WaitForAsyncUtils.waitForFxEvents();

        // TIPP: Wenn der lange Text "Zufällige Pseudoprimzahl..." nicht gefunden wird,
        // suche stattdessen nach einem eindeutigen Element-ID der Seite (z.B. dem Button)
        verifyThat("#btnGenerate", isVisible());
    }

    @Test
    void testSidebarToggleLogic() {
        // Manchmal hilft ein kurzer Moment am Anfang, damit die Stage bereit ist
        WaitForAsyncUtils.waitForFxEvents();

        ToggleButton rsaBtn = lookup("#navRSA").queryAs(ToggleButton.class);

        // Falls der Button im Startmoment nicht selektiert ist, klicken wir ihn einmal
        if (!rsaBtn.isSelected()) {
            clickOn("#navRSA");
        }

        assertTrue(rsaBtn.isSelected(), "RSA Button sollte ausgewählt sein");

        clickOn("#navPrime");
        WaitForAsyncUtils.waitForFxEvents();

        ToggleButton primeBtn = lookup("#navPrime").queryAs(ToggleButton.class);
        assertTrue(primeBtn.isSelected(), "Prime Button sollte nach Klick ausgewählt sein");
    }
}