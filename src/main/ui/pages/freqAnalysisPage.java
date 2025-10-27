package main.ui.pages;

import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.text.TextAlignment;
import main.krypto.freqAnalysis;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

import javafx.scene.chart.XYChart;

import java.util.*;

public class freqAnalysisPage extends VBox {

    // Komponenten als private Felder
    private final TextArea inputTextArea = new TextArea();
    private final TextArea freqCountTextArea = new TextArea();
    private final Button analyzeButton = new Button("Analyse starten");
    private final Label freqCountLabel = new Label("Größe der Buchstabengruppe");
    private final HBox freqCountHBox = new HBox();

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

        freqCountTextArea.setPrefHeight(30.0);
        freqCountTextArea.setPrefWidth(30.0);
        freqCountTextArea.setPadding(new Insets(10));

        freqCountLabel.setPadding(new Insets(20));

        freqCountHBox.getChildren().addAll(freqCountLabel, freqCountTextArea);

        // BarChart konfigurieren
        xAxis.setLabel("Buchstabe");
        yAxis.setLabel("Häufigkeit (%)");
        barChart.setTitle("Häufigkeitsanalyse");
        barChart.setLegendVisible(false);
        barChart.setPrefHeight(400);
        barChart.setAnimated(false); // Kann manchmal helfen
        barChart.setBarGap(0.0);     // Abstand zwischen den einzelnen Balken
        barChart.setCategoryGap(5.0);

        analyzeButton.setOnAction(e -> {
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            Map<String, Integer> freqMap = freqAnalysis.analyze(inputTextArea.getText(), Integer.parseInt(freqCountTextArea.getText()));

            ArrayList<String> order = new ArrayList<String>();
            freqMap.forEach((character, count) -> {
                boolean inserted = false;
                for(int i = 0; i < order.size(); i++) {
                    if(freqMap.get(order.get(i)) < count) {
                        order.add(i, character);
                        inserted = true;
                        break;
                    }
                }
                if(!inserted) order.add(character);

            });

            for(int i = 0; i < order.size(); i++) {
                series.getData().add(new XYChart.Data(order.get(i), freqMap.get(order.get(i))));
            }

            barChart.getData().clear();
            barChart.getData().add(series);

        });

        // Hier werden alle Komponenten zur VBox hinzugefügt
        this.getChildren().addAll(
                new Label("Texteingabe"),
                inputTextArea,
                freqCountHBox,
                analyzeButton,
                barChart
        );
    }
}

