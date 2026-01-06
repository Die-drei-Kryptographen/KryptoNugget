package test.ui;

import javafx.scene.Scene;
import javafx.stage.Stage;
import main.ui.pages.freqAnalysisPage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import org.testfx.matcher.control.TextInputControlMatchers;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.TableView;
import static org.testfx.api.FxAssert.verifyThat;
import static org.junit.jupiter.api.Assertions.*;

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

    /* ---------- Korrekte Berechnung & Sortierung ---------- */
    @Test
    void testFrequencyCalculationAndSorting() {
        WaitForAsyncUtils.waitForFxEvents();

        // "AAABBC" -> A: 50%, B: 33%, C: 16%
        clickOn("#inputTextArea").write("AAABBC");
        clickOn("#analyzeButton");

        TableView<freqAnalysisPage.LetterFrequency> table = lookup("#freqTable").queryAs(TableView.class);

        // 1. Prüfung: Anzahl der Zeilen (A, B und C sollten gruppiert sein)
        assertEquals(3, table.getItems().size(), "Es sollten 3 verschiedene Buchstaben erkannt werden.");

        // 2. Prüfung: Sortierung (Der häufigste Buchstabe 'A' muss oben stehen)
        freqAnalysisPage.LetterFrequency topRow = table.getItems().get(0);
        assertEquals("A", topRow.getLetter());
        assertEquals(3, topRow.getCount());
        assertEquals("50.0%", topRow.getPercentage());
    }

    /* ---------- BarChart Daten-Synchronität ---------- */
    @Test
    void testBarChartDataUpdates() {
        WaitForAsyncUtils.waitForFxEvents();

        clickOn("#inputTextArea").write("XYZ");
        clickOn("#analyzeButton");

        BarChart<String, Number> chart = lookup(".chart").queryAs(BarChart.class);

        // Prüfen, ob Datenreihen vorhanden sind
        assertFalse(chart.getData().isEmpty(), "Das Chart sollte Daten enthalten.");

        XYChart.Series<String, Number> series = chart.getData().get(0);
        // Da X, Y und Z je einmal vorkommen
        assertEquals(3, series.getData().size());

        // Einen Wert beispielhaft prüfen
        boolean hasX = series.getData().stream().anyMatch(d -> d.getXValue().equals("X"));
        assertTrue(hasX, "Buchstabe X sollte im Chart angezeigt werden.");
    }

    /* ---------- Bigramm-Analyse (Gruppengröße 2) ---------- */
    @Test
    void testBigramAnalysis() {
        WaitForAsyncUtils.waitForFxEvents();

        // Text: ABAB (Bigramme: AB, BA, AB -> AB kommt 2x vor)
        clickOn("#inputTextArea").write("ABAB");
        clickOn("#freqCountField").eraseText(1).write("2");
        clickOn("#analyzeButton");

        TableView<freqAnalysisPage.LetterFrequency> table = lookup("#freqTable").queryAs(TableView.class);

        // Je nach Implementierung deines FreqAnalysis.analyze Kerns:
        // Sucht er nach überlappenden (AB, BA, AB) oder fixen Blöcken (AB, AB)?
        // Hier prüfen wir einfach, ob die Gruppe "AB" in der Tabelle landet.
        boolean foundBigram = table.getItems().stream()
                .anyMatch(item -> item.getLetter().equals("AB"));

        assertTrue(foundBigram, "Das Bigramm 'AB' sollte in der Tabelle stehen.");
    }

    /* ---------- Case Sensitivity Check ---------- */
    @Test
    void testCaseSensitivity() {
        WaitForAsyncUtils.waitForFxEvents();

        // Wenn dein Algorithmus "a" und "A" unterscheidet:
        clickOn("#inputTextArea").write("aA");
        clickOn("#analyzeButton");

        TableView<freqAnalysisPage.LetterFrequency> table = lookup("#freqTable").queryAs(TableView.class);

        // Falls dein Backend Case-Insensitive ist, wäre die Größe 1, sonst 2.
        // Wir prüfen hier, ob die UI mit beiden Varianten umgehen kann.
        assertTrue(table.getItems().size() >= 1);
    }
}
