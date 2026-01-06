package test.ui;

import javafx.scene.control.Labeled;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;
import main.ui.kryptoNuggetFrontend;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isVisible;
import static org.junit.jupiter.api.Assertions.*;

public class kryptoNuggetUITest extends ApplicationTest {

    @Override
    public void start(Stage stage) throws Exception {
        new kryptoNuggetFrontend().start(stage);
    }

    @Test
    void testAllSidebarButtons() {
        WaitForAsyncUtils.waitForFxEvents();

        // Mapping von Button-ID zu Klassen-Typ
        Object[][] steps = {
                {"#navRSA", main.ui.pages.rsaNumberPage.class},
                {"#navChat", main.ui.pages.rsaChatPage.class},
                {"#navGGH", main.ui.pages.gghPage.class},
                {"#navCaesar", main.ui.pages.caesarPage.class},
                {"#navFreqAnalysis", main.ui.pages.freqAnalysisPage.class},
                {"#navMillerRabin", main.ui.pages.millerRabinPage.class},
                {"#navFastExponentation", main.ui.pages.fastExponentiationPage.class},
                {"#navPrime", main.ui.pages.randomPrimeGeneratorPage.class},
                {"#navTeam", main.ui.pages.teamPage.class}
        };

        for (Object[] step : steps) {
            String buttonId = (String) step[0];
            Class<?> pageClass = (Class<?>) step[1];

            // 1. Button suchen und sicherstellen, dass er im Sichtfeld ist
            ToggleButton btn = lookup(buttonId).queryAs(ToggleButton.class);
            moveTo(btn);

            // 2. Klick mit kurzem Verschnaufen für die UI
            clickOn(btn);
            WaitForAsyncUtils.waitForFxEvents();

            // 3. Warten auf die Seite
            waitForCondition(() -> {
                // Wir schauen nach, ob im SceneGraph eine Node existiert,
                // die exakt unsere Page-Klasse ist
                boolean pageExists = lookup(n -> pageClass.isInstance(n)).queryAs(javafx.scene.Node.class) != null;
                return pageExists && btn.isSelected();
            }, 5000);

            // 4. Absicherung
            assertTrue(btn.isSelected(), "Fehler: " + buttonId + " ist nicht selektiert.");
        }
    }

    @Test
    void testFullNavigationFlow() {
        // 1. Miller-Rabin Test
        clickOn("#navMillerRabin");
        // Nutze eine kleine Verzögerung oder warte, bis der Button da ist
        waitForCondition(() -> !lookup("#btnTest").queryAll().isEmpty(), 2000);
        verifyThat("#btnTest", isVisible());

        // 2. RSA Chat
        clickOn("#navChat");
        // Hier prüfen wir auf den Button, den du in der Chat-Page hast
        waitForCondition(() -> !lookup("#btnCreateChat").queryAll().isEmpty(), 2000);
        verifyThat("#btnCreateChat", isVisible());

        // 3. Caesar Verschlüsselung
        clickOn("#navCaesar");
        // Falls du keine ID hast, suchen wir per Text, aber wir WARTEN darauf
        waitForCondition(() -> !lookup(".label").queryAll().stream()
                .anyMatch(n -> ((javafx.scene.control.Label)n).getText().contains("Verschiebung")), 2000);

        // 4. Primzahlen generieren
        clickOn("#navPrime");
        waitForCondition(() -> !lookup("#btnGenerate").queryAll().isEmpty(), 2000);
        verifyThat("#btnGenerate", isVisible());
    }

    // Hilfsmethode (falls noch nicht in dieser Klasse vorhanden)
    private void waitForCondition(java.util.function.BooleanSupplier condition, int timeoutMs) {
        long start = System.currentTimeMillis();
        while (System.currentTimeMillis() - start < timeoutMs) {
            if (condition.getAsBoolean()) return;
            WaitForAsyncUtils.waitForFxEvents();
            try { Thread.sleep(50); } catch (InterruptedException ignored) {}
        }
        throw new AssertionError("Timeout beim Warten auf UI-Element");
    }

    @Test
    void testToggleGroupExclusivity() {
        // 1. Warte bis die Stage wirklich da ist
        WaitForAsyncUtils.waitForFxEvents();

        // 2. Referenzen holen
        ToggleButton rsaBtn = lookup("#navRSA").queryAs(ToggleButton.class);
        ToggleButton chatBtn = lookup("#navChat").queryAs(ToggleButton.class);

        // 3. Robustes Klicken: Wir klicken nicht nur, wir warten auf den Effekt
        // Falls er nicht schon selektiert ist, klicken wir.
        if (!rsaBtn.isSelected()) {
            clickOn("#navRSA");
            // Warten bis JavaFX den Status geändert hat
            waitForCondition(rsaBtn::isSelected, 3000);
        }

        assertTrue(rsaBtn.isSelected(), "RSA sollte initial ausgewählt sein");
        assertFalse(chatBtn.isSelected(), "Chat sollte initial NICHT ausgewählt sein");

        // 4. Wechsel zum Chat mit Sicherheits-Warten
        clickOn("#navChat");
        waitForCondition(chatBtn::isSelected, 3000);

        assertFalse(rsaBtn.isSelected(), "RSA sollte abgewählt sein, wenn Chat gewählt wird");
        assertTrue(chatBtn.isSelected(), "Chat sollte jetzt ausgewählt sein");
    }

    @Test
    void testDashboardStateAtStartup() {
        // Prüft, ob beim Start das Dashboard (Willkommenstext) sichtbar ist
        verifyThat("Willkommen bei KryptoNugget", isVisible());

        // Prüfen, ob nach dem Navigieren das Dashboard verschwunden ist
        clickOn("#navRSA");
        // Der Text sollte nun nicht mehr im StackPane vorhanden sein (durch setAll)
        assertFalse(lookup("Willkommen bei KryptoNugget").tryQuery().isPresent());
    }

    @Test
    void testSidebarResponsiveLayout() {
        // Prüft, ob die Sidebar-Buttons die volle Breite nutzen (wie im Code gesetzt)
        ToggleButton rsaBtn = lookup("#navRSA").queryAs(ToggleButton.class);

        // Da setMaxWidth(Double.MAX_VALUE) gesetzt wurde, sollte der Button
        // fast so breit sein wie die Sidebar selbst
        assertTrue(rsaBtn.getWidth() > 100);
    }
}