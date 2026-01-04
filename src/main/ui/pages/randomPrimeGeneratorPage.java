package main.ui.pages;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import main.krypto.PseudoRandomPseudoPrimeNumberGenerator;
import main.krypto.freqAnalysis;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class randomPrimeGeneratorPage extends VBox {

    public randomPrimeGeneratorPage() {
        setSpacing(30);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: #ecf0f1; -fx-padding: 50;");

        // --- Eingabe: Miller-Rabin Runden ---
        Label lblRounds = new Label("Miller-Rabin Runden");
        lblRounds.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextField txtRounds = new TextField();
        txtRounds.setId("txtRounds");
        txtRounds.setPromptText("z. B. 20");
        txtRounds.setPrefSize(200, 40);
        txtRounds.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 6 10 6 10;
        """);

        VBox boxRounds = new VBox(5, lblRounds, txtRounds);
        boxRounds.setAlignment(Pos.CENTER);

        // --- Eingabe: Untere Grenze ---
        Label lblLower = new Label("Untere Grenze");
        lblLower.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextField txtLower = new TextField();
        txtLower.setId("txtLower");
        txtLower.setPromptText("z. B. 1000");
        txtLower.setPrefSize(200, 40);
        txtLower.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 6 10 6 10;
        """);

        VBox boxLower = new VBox(5, lblLower, txtLower);
        boxLower.setAlignment(Pos.CENTER);

        // --- Eingabe: Obere Grenze ---
        Label lblUpper = new Label("Obere Grenze");
        lblUpper.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextField txtUpper = new TextField();
        txtUpper.setId("txtUpper");
        txtUpper.setPromptText("z. B. 10000");
        txtUpper.setPrefSize(200, 40);
        txtUpper.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 6 10 6 10;
        """);

        VBox boxUpper = new VBox(5, lblUpper, txtUpper);
        boxUpper.setAlignment(Pos.CENTER);

        // --- Eingabefelder nebeneinander ---
        HBox hboxInputs = new HBox(40, boxRounds, boxLower, boxUpper);
        hboxInputs.setAlignment(Pos.CENTER);

        // --- Button ---
        Button btnGenerate = new Button("Pseudo-Primzahl generieren");
        btnGenerate.setId("btnGenerate");
        btnGenerate.setStyle("""
            -fx-font-size: 16px;
            -fx-background-color: #3498db;
            -fx-text-fill: white;
            -fx-background-radius: 15;
            -fx-padding: 10 20 10 20;
        """);

        // --- Ausgabe ---
        Label lblResult = new Label("Generierte Pseudo-Primzahl");
        lblResult.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextArea txtResult = new TextArea();
        txtResult.setId("txtResult");
        txtResult.setEditable(false);
        txtResult.setWrapText(true);
        txtResult.setPrefWidth(600);
        txtResult.setPrefHeight(150);
        txtResult.setStyle("""
            -fx-font-size: 14px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 10;
        """);

        VBox resultBox = new VBox(5, lblResult, txtResult);
        resultBox.setAlignment(Pos.CENTER);

        // --- Button Action ---
        btnGenerate.setOnAction(e -> {
            try {
                int rounds = Integer.parseInt(txtRounds.getText());
                BigInteger lower = new BigInteger(txtLower.getText());
                BigInteger upper = new BigInteger(txtUpper.getText());

                if (lower.compareTo(upper) >= 0) {
                    txtResult.setText("Fehler: Untere Grenze muss kleiner als obere Grenze sein!");
                    txtResult.setStyle("-fx-text-fill: orange; -fx-font-size: 14px;");
                    return;
                }

                BigInteger pseudoPrime = PseudoRandomPseudoPrimeNumberGenerator.getPseudoRandomPseudoPrimeNumber(lower, upper, rounds);
                txtResult.setText(pseudoPrime.toString());
                txtResult.setStyle("-fx-text-fill: green; -fx-font-size: 14px;");

            } catch (Exception ex) {
                txtResult.setText("Ungültige Eingabe!");
                txtResult.setStyle("-fx-text-fill: orange; -fx-font-size: 14px;");
            }
        });

        // --- Layout zusammensetzen ---
        getChildren().addAll(hboxInputs, btnGenerate, resultBox);
    }
}