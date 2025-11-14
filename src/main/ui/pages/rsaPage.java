package main.ui.pages;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import main.RandomnessManager;
import main.krypto.RSAKeyGenerator;
import main.krypto.RSAKeySet;

import java.math.BigInteger;

public class rsaPage extends VBox {

    public rsaPage() {
        setSpacing(30);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: #ecf0f1; -fx-padding: 50;");

        // --- Eingabe: Seed ---
        Label lblSeed = new Label("Seed");
        lblSeed.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextField txtSeed = new TextField();
        txtSeed.setPromptText("Seed eingeben");
        txtSeed.setPrefSize(200, 40);
        txtSeed.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 6 10 6 10;
        """);

        VBox boxSeed = new VBox(5, lblSeed, txtSeed);
        boxSeed.setAlignment(Pos.CENTER);

        // --- Eingabe: Bitlänge ---
        Label lblBits = new Label("Anzahl Bits");
        lblBits.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextField txtBits = new TextField();
        txtBits.setPromptText("z. B. 1024 oder 2048");
        txtBits.setPrefSize(200, 40);
        txtBits.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 6 10 6 10;
        """);

        VBox boxBits = new VBox(5, lblBits, txtBits);
        boxBits.setAlignment(Pos.CENTER);

        // --- Eingabe: Miller-Rabin-Runden ---
        Label lblRounds = new Label("Miller-Rabin Runden");
        lblRounds.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextField txtRounds = new TextField();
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

        // --- Eingabefelder nebeneinander ---
        HBox hboxInputs = new HBox(40, boxSeed, boxBits, boxRounds);
        hboxInputs.setAlignment(Pos.CENTER);

        // --- Button ---
        Button btnGenerate = new Button("RSA-Schlüssel generieren");
        btnGenerate.setStyle("""
            -fx-font-size: 16px;
            -fx-background-color: #3498db;
            -fx-text-fill: white;
            -fx-background-radius: 15;
            -fx-padding: 10 20 10 20;
        """);

        Button btnReset = new Button("Zentralen Counter Zurücksetzen");
        btnReset.setStyle("""
            -fx-font-size: 16px;
            -fx-background-color: #3498db;
            -fx-text-fill: white;
            -fx-background-radius: 15;
            -fx-padding: 10 20 10 20;
        """);

        //Buttons nebeneinander
        HBox hboxButtons = new HBox();
        hboxButtons.getChildren().addAll(btnGenerate, btnReset);
        hboxButtons.setSpacing(40);
        hboxButtons.setAlignment(Pos.CENTER);

        // --- Ausgabe: Öffentlicher Schlüssel ---
        Label lblPublicKey = new Label("Öffentlicher Schlüssel");
        lblPublicKey.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextArea txtPublicKey = new TextArea();
        txtPublicKey.setEditable(false);
        txtPublicKey.setWrapText(true);
        txtPublicKey.setPrefWidth(600);
        txtPublicKey.setPrefHeight(120);
        txtPublicKey.setStyle("""
            -fx-font-size: 14px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 10;
        """);

        VBox publicKeyBox = new VBox(5, lblPublicKey, txtPublicKey);
        publicKeyBox.setAlignment(Pos.CENTER);

        // --- Ausgabe: Privater Schlüssel ---
        Label lblPrivateKey = new Label("Privater Schlüssel");
        lblPrivateKey.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextArea txtPrivateKey = new TextArea();
        txtPrivateKey.setEditable(false);
        txtPrivateKey.setWrapText(true);
        txtPrivateKey.setPrefWidth(600);
        txtPrivateKey.setPrefHeight(120);
        txtPrivateKey.setStyle("""
            -fx-font-size: 14px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 10;
        """);

        VBox privateKeyBox = new VBox(5, lblPrivateKey, txtPrivateKey);
        privateKeyBox.setAlignment(Pos.CENTER);

        //Beim Drücken des Buttons btnGenerate werden öffentlicher und privater Schlüssel generiert.
        //Hier werden die Eingaben der Textfelder genommen und der Methode generate() übergeben
        //Die Ergebnisse werden dann in den TextAreas txtPublicKey und txtPrivateKey ausgegeben
        btnGenerate.setOnAction(e -> {
            try {
                BigInteger seed = new BigInteger(txtSeed.getText());
                int bits = Integer.parseInt(txtBits.getText());
                int rounds = Integer.parseInt(txtRounds.getText());

                RSAKeySet keySet = RSAKeyGenerator.generate(seed, bits, rounds);

                txtPublicKey.setStyle("-fx-text-fill: blue; -fx-font-size: 14px;");
                txtPrivateKey.setStyle("-fx-text-fill: green; -fx-font-size: 14px;");

                txtPublicKey.setText(keySet.getPublicKey().getKey().toString() + ", "+ keySet.getPublicKey().getValue().toString());
                txtPrivateKey.setText(keySet.getPrivateKey().getKey().toString() +", " + keySet.getPrivateKey().getValue().toString());

            } catch (Exception ex) {
                txtPublicKey.setText("Fehler bei der Eingabe oder Generierung!");
                txtPrivateKey.setText("Fehler bei der Eingabe oder Generierung!");
                txtPublicKey.setStyle("-fx-text-fill: orange; -fx-font-size: 14px;");
                txtPrivateKey.setStyle("-fx-text-fill: orange; -fx-font-size: 14px;");
            }
        });
        //Beim Drücken des Buttons wird der zentrale Counter zurückgesetzt, indem die Methode resetCentralCounter aufgerufen wird
        btnReset.setOnAction(e->{
            RandomnessManager.resetCentralCounter();
        });

        //Hier wird das Layout der RSA Page zusammengebaut
        getChildren().addAll(hboxInputs, hboxButtons, publicKeyBox, privateKeyBox);
    }
}