package main.ui.pages;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import main.math.FastExponentiation;

import java.math.BigInteger;

public class fastExponentiationPage extends VBox {

    public fastExponentiationPage() {
        setSpacing(30);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: #ecf0f1; -fx-padding: 50;");

        // --- Eingabe: Basis ---
        Label lblBase = new Label("Zahl (Basis)");
        lblBase.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextField txtBase = new TextField();
        txtBase.setPromptText("Zahl eingeben");
        txtBase.setPrefSize(200, 40);
        txtBase.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 6 10 6 10;
        """);

        VBox boxBase = new VBox(5, lblBase, txtBase);
        boxBase.setAlignment(Pos.CENTER);

        // --- Eingabe: Exponent ---
        Label lblExponent = new Label("Exponent");
        lblExponent.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextField txtExponent = new TextField();
        txtExponent.setPromptText("Exponent eingeben");
        txtExponent.setPrefSize(200, 40);
        txtExponent.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 6 10 6 10;
        """);

        VBox boxExponent = new VBox(5, lblExponent, txtExponent);
        boxExponent.setAlignment(Pos.CENTER);

        // --- Zusammen nebeneinander ---
        HBox hbox = new HBox(40, boxBase, boxExponent);
        hbox.setAlignment(Pos.CENTER);

        // --- Button ---
        Button btnCalc = new Button("Berechnen");
        btnCalc.setStyle("""
            -fx-font-size: 16px;
            -fx-background-color: #3498db;
            -fx-text-fill: white;
            -fx-background-radius: 15;
            -fx-padding: 10 20 10 20;
        """);

        // --- Ergebnisfeld (mehrzeilig & scrollbar) ---
        Label lblResultTitle = new Label("Ergebnis:");
        lblResultTitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextArea txtResult = new TextArea();
        txtResult.setEditable(false);
        txtResult.setWrapText(true); // automatischer Zeilenumbruch
        txtResult.setPrefWidth(500);
        txtResult.setPrefHeight(200); // größer für lange Zahlen
        txtResult.setStyle("""
            -fx-font-size: 14px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 10;
        """);

        VBox resultBox = new VBox(10, lblResultTitle, txtResult);
        resultBox.setAlignment(Pos.CENTER);

        // --- Aktion bei Button-Klick ---
        btnCalc.setOnAction(e -> {
            try {
                BigInteger base = new BigInteger(txtBase.getText());
                BigInteger exponent = new BigInteger(txtExponent.getText());

                BigInteger result = FastExponentiation.squareAndMultiply(base, exponent);

                txtResult.setText(result.toString());
                txtResult.setStyle("-fx-text-fill: green; -fx-font-size: 14px;");

            } catch (Exception ex) {
                txtResult.setText("Ungültige Eingabe!");
                txtResult.setStyle("-fx-text-fill: orange; -fx-font-size: 14px;");
            }
        });

        // --- Alles zusammensetzen ---
        getChildren().addAll(hbox, btnCalc, resultBox);
    }
}

