package ui.pages;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

public class freqAnalysisPage extends VBox {

    // Komponenten als private Felder
    private final TextArea inputTextArea = new TextArea();
    private final Button analyzeButton = new Button("Analyse starten");

    // BarChart Komponenten
    private final CategoryAxis xAxis = new CategoryAxis();
    private final NumberAxis yAxis = new NumberAxis();
    private final BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);

    public freqAnalysisPage() {

        // 1. Layout-Einstellungen
        this.setPadding(new Insets(20));
        this.setSpacing(10);

        // 2. Komponenten konfigurieren
        inputTextArea.setPromptText("Gib hier den zu analysierenden Geheimtext ein...");
        inputTextArea.setPrefHeight(150);

        // BarChart konfigurieren
        xAxis.setLabel("Buchstabe");
        yAxis.setLabel("Häufigkeit (%)");
        barChart.setTitle("Häufigkeitsanalyse");
        barChart.setLegendVisible(false);
        barChart.setPrefHeight(400);

        analyzeButton.setOnAction(e -> {
            //Hier wird später die Häufigkeitsanalyse angestoßen
        });

        // Hier werden alle Komponenten zur VBox hinzugefügt
        this.getChildren().addAll(
                new Label("Texteingabe"),
                inputTextArea,
                analyzeButton,
                barChart
        );
    }
}

