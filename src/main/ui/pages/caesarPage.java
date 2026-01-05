package main.ui.pages;

import javafx.scene.control.*;
import main.krypto.caesar;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class caesarPage extends VBox {

    private final TextArea inputArea = new TextArea();
    private final TextArea outputArea = new TextArea();
    private final TextField keyField = new TextField();
    private final ToggleGroup modeGroup = new ToggleGroup();
    private final Button actionBtn = new Button("Verschlüsseln");

    public caesarPage() {
        setSpacing(30);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(50));
        setStyle("-fx-background-color: #ecf0f1;");

        // --- Moduswahl ---
        RadioButton encryptMode = new RadioButton("Verschlüsseln");
        encryptMode.setToggleGroup(modeGroup);
        encryptMode.setSelected(true);

        RadioButton decryptMode = new RadioButton("Entschlüsseln");
        decryptMode.setToggleGroup(modeGroup);

        HBox modeBox = new HBox(30, encryptMode, decryptMode);
        modeBox.setAlignment(Pos.CENTER);

        // --- Eingabefelder ---
        inputArea.setPromptText("Hier den Text eingeben...");
        inputArea.setId("inputArea");
        inputArea.setPrefHeight(150);
        inputArea.setWrapText(true);
        inputArea.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 10;
        """);

        outputArea.setPromptText("Hier erscheint das Ergebnis...");
        outputArea.setId("outputArea");
        outputArea.setPrefHeight(150);
        outputArea.setWrapText(true);
        outputArea.setEditable(false);
        outputArea.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 10;
        """);

        // --- Schlüsselfeld ---
        Label keyLabel = new Label("Schlüssel (0-25)");
        keyLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        keyField.setPrefWidth(100);
        keyField.setId("keyField");
        keyField.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 6 10 6 10;
        """);

        HBox keyBox = new HBox(10, keyLabel, keyField);
        keyBox.setAlignment(Pos.CENTER_LEFT);

        // --- Aktionsbutton ---
        actionBtn.setStyle("""
            -fx-font-size: 16px;
            -fx-background-color: #3498db;
            -fx-text-fill: white;
            -fx-background-radius: 15;
            -fx-padding: 10 20 10 20;
        """);
        actionBtn.setId("actionBtn");

        HBox actionBox = new HBox(actionBtn);
        actionBox.setAlignment(Pos.CENTER_RIGHT);

        // --- Event-Handling für Moduswechsel ---
        modeGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (encryptMode.isSelected()) {
                actionBtn.setText("Verschlüsseln");
                inputArea.setPromptText("Hier den Klartext eingeben...");
                outputArea.setPromptText("Hier erscheint der Geheimtext...");
            } else {
                actionBtn.setText("Entschlüsseln");
                inputArea.setPromptText("Hier den Geheimtext eingeben...");
                outputArea.setPromptText("Hier erscheint der Klartext...");
            }
            // --- Textfelder zurücksetzen ---
            inputArea.clear();
            outputArea.clear();
        });


        // --- Aktion Button ---
        actionBtn.setOnAction(e -> {
            try {
                int key = Integer.parseInt(keyField.getText());
                if (encryptMode.isSelected()) {
                    outputArea.setText(caesar.encrypt(inputArea.getText(), key));
                } else {
                    outputArea.setText(caesar.decrypt(inputArea.getText(), key));
                }
            } catch (NumberFormatException ex) {
                String msg = "FEHLER: Bitte einen gültigen Schlüssel (0-25) eingeben.";
                if (encryptMode.isSelected()) outputArea.setText(msg);
                else inputArea.setText(msg);
            }
        });
        Label inputLabel = new Label("Eingabe");
        inputLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #2c3e50; -fx-font-weight: bold;");

        Label outputLabel = new Label("Ausgabe");
        outputLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #2c3e50; -fx-font-weight: bold;");

        // --- Layout zusammenbauen ---
        VBox formBox = new VBox(20,
                modeBox,
                inputLabel,
                inputArea,
                outputLabel,
                outputArea,
                keyBox,
                actionBox
        );
        formBox.setAlignment(Pos.CENTER);

        getChildren().add(formBox);
    }
}