package main.ui.pages;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.text.TextAlignment;
import main.krypto.freqAnalysis;

import javafx.geometry.Insets;
import javafx.scene.layout.VBox;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

import javafx.scene.chart.XYChart;

import java.util.*;

public class freqAnalysisPage extends VBox {

    // Komponenten
    private final TextArea inputTextArea = new TextArea();
    private final TextField freqCountField = new TextField();
    private final Button analyzeButton = new Button("Analyse starten");
    private final Label freqCountLabel = new Label("Größe der Buchstabengruppe");


    // BarChart
    private final CategoryAxis xAxis = new CategoryAxis();
    private final NumberAxis yAxis = new NumberAxis();
    private final BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);

    // Tabelle
    private final TableView<LetterFrequency> freqTable = new TableView<>();

    public freqAnalysisPage() {

        // --- Layout Einstellungen ---
        this.setPadding(new Insets(50));
        this.setSpacing(30);
        this.setStyle("-fx-background-color: #ecf0f1;");

        inputTextArea.setId("inputTextArea");
        freqCountField.setId("freqCountField");
        analyzeButton.setId("analyzeButton");
        freqTable.setId("freqTable");

        // --- Texteingabe ---
        Label inputLabel = new Label("Texteingabe");
        inputLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #2c3e50; -fx-font-weight: bold;");

        inputTextArea.setPromptText("Gib hier den zu analysierenden Geheimtext ein...");
        inputTextArea.setPrefHeight(150);
        inputTextArea.setWrapText(true);
        inputTextArea.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 10;
        """);

        // --- Gruppengröße ---
        freqCountLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        freqCountField.setPrefWidth(60);
        freqCountField.setText("1");
        freqCountField.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 6 10 6 10;
        """);

        HBox freqCountHBox = new HBox(10, freqCountLabel, freqCountField);
        freqCountHBox.setAlignment(Pos.CENTER_LEFT);

        // --- Button ---
        analyzeButton.setStyle("""
            -fx-font-size: 16px;
            -fx-background-color: #3498db;
            -fx-text-fill: white;
            -fx-background-radius: 15;
            -fx-padding: 10 20 10 20;
        """);

        // --- BarChart ---
        xAxis.setLabel("Buchstabe");
        yAxis.setLabel("Häufigkeit (%)");
        barChart.setTitle("Häufigkeitsanalyse");
        barChart.setLegendVisible(false);
        barChart.setPrefHeight(400);
        barChart.setAnimated(false);
        barChart.setBarGap(0.0);
        barChart.setCategoryGap(5.0);

        // --- Tabelle ---
        TableColumn<LetterFrequency, String> letterCol = new TableColumn<>("Buchstabe");
        letterCol.setCellValueFactory(new PropertyValueFactory<>("letter"));
        letterCol.setPrefWidth(150);

        TableColumn<LetterFrequency, Integer> percentageCol = new TableColumn<>("Relative Häufigkeit");
        percentageCol.setCellValueFactory(new PropertyValueFactory<>("percentage"));
        percentageCol.setPrefWidth(150);

        TableColumn<LetterFrequency, Integer> countCol = new TableColumn<>("Absolute Häufigkeit");
        countCol.setCellValueFactory(new PropertyValueFactory<>("count"));
        countCol.setPrefWidth(150);

        freqTable.getColumns().addAll(letterCol, percentageCol, countCol);
        freqTable.setPrefWidth(450);
        freqTable.setPrefHeight(400);

        // --- Analyse Button Aktion ---
        analyzeButton.setOnAction(e -> {
            int groupSize = 1;
            try {
                groupSize = Integer.parseInt(freqCountField.getText());
            } catch (NumberFormatException ex) {
                freqCountField.setText("1");
            }

            Map<String, Integer> freqMap = freqAnalysis.analyze(inputTextArea.getText(), groupSize);

            // --- BarChart füllen ---
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            List<String> order = new ArrayList<>(freqMap.keySet());
            order.sort((a, b) -> freqMap.get(b) - freqMap.get(a));

            for (String letter : order) {
                series.getData().add(new XYChart.Data<>(letter, freqMap.get(letter)));
            }
            barChart.getData().clear();
            barChart.getData().add(series);

            // --- Tabelle füllen ---
            ObservableList<LetterFrequency> tableData = FXCollections.observableArrayList();
            for (String letter : order) {
                tableData.add(new LetterFrequency(letter, freqMap.get(letter), inputTextArea.getText().length()));
            }
            freqTable.setItems(tableData);
        });

        // --- Layout BarChart + Tabelle ---
        HBox analysisBox = new HBox(30, barChart, freqTable);
        analysisBox.setAlignment(Pos.CENTER);

        // --- Komponenten hinzufügen ---
        this.getChildren().addAll(
                inputLabel,
                inputTextArea,
                freqCountHBox,
                analyzeButton,
                analysisBox
        );
    }

    // --- Hilfsklasse für Tabelle ---
    public static class LetterFrequency {
        private final String letter;
        private final double count;
        private final int textLength;

        public LetterFrequency(String letter, int count, int textLength) {
            this.letter = letter;
            this.count =  count;
            this.textLength = textLength;
        }

        public String getLetter() { return letter; }
        public String getPercentage() { return Math.round((count/textLength)*10000.0)/100.0 + "%"; }
        public int getCount() { return (int) count; }
    }
}

