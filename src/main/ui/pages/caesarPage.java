package main.ui.pages;

import main.krypto.caesar;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class caesarPage extends VBox {

    private final TextArea inputArea = new TextArea();
    private final TextArea outputArea = new TextArea();
    private final TextField keyField = new TextField();
    private final Button encryptBtn = new Button("Verschlüsseln");
    private final Button decryptBtn = new Button("Entschlüsseln");

    public caesarPage() {
        // --- Layout-Einstellungen ---
        this.getStyleClass().add("page-container"); // Gesamte Seite
        this.setPadding(new Insets(40));
        this.setSpacing(20);
        this.setAlignment(Pos.TOP_CENTER); // Zentriert den Inhalt auf der Seite

        // Setze eine maximale Breite für das Formular-Element, nicht die ganze VBox
        VBox formContainer = new VBox(15);
        formContainer.setMaxWidth(650); // Festgelegte Breite für das Formular
        formContainer.getStyleClass().add("caesar-form-container");

        // --- Komponenten-Styling und -Größe ---
        inputArea.setPromptText("Geben Sie hier den Klartext ein...");
        outputArea.setPromptText("Der Geheimtext wird hier erscheinen...");

        // Output ist nicht editierbar
        outputArea.setEditable(false);

        // CSS-Klassen hinzufügen
        inputArea.getStyleClass().add("code-area");
        outputArea.getStyleClass().add("code-area");
        keyField.getStyleClass().add("key-input");
        encryptBtn.getStyleClass().add("action-button");
        decryptBtn.getStyleClass().add("action-button");

        // Standardgröße (kann durch CSS überschrieben werden)
        inputArea.setPrefHeight(150.0);
        outputArea.setPrefHeight(150.0);

        // --- Schlüssel- und Button-Layout ---
        Label keyLabel = new Label("Schlüssel (0-25)");
        keyLabel.getStyleClass().add("input-label");

        HBox keyInputBox = new HBox(10);
        keyField.setPrefWidth(80);
        keyInputBox.getChildren().addAll(keyLabel, keyField);
        keyInputBox.setAlignment(Pos.CENTER_LEFT);

        HBox buttonBox = new HBox(20); // Abstand 20
        buttonBox.setAlignment(Pos.CENTER_RIGHT);

        // VBox.hgrow sorgt dafür, dass die HBox den gesamten Platz einnimmt
        HBox.setHgrow(buttonBox, Priority.ALWAYS);

        buttonBox.getChildren().addAll(encryptBtn, decryptBtn);

        // Kombinierter Header für Schlüssel und Buttons (verbessert das Layout)
        HBox controlRow = new HBox();
        controlRow.setSpacing(50);
        controlRow.setAlignment(Pos.CENTER_LEFT);
        controlRow.getChildren().addAll(keyInputBox, buttonBox);

        // --- Event-Handling ---
        decryptBtn.setOnAction(e -> {
            try {
                int key = Integer.parseInt(keyField.getText());
                inputArea.setText(caesar.decrypt(outputArea.getText(), key));
            } catch (NumberFormatException ex) {
                // Fehlermeldung anzeigen
                inputArea.setText("FEHLER: Bitte einen gültigen Schlüssel (Zahl) eingeben.");
            }
        });

        encryptBtn.setOnAction(e -> {
            try {
                int key = Integer.parseInt(keyField.getText());
                outputArea.setText(caesar.encrypt(inputArea.getText(), key));
            } catch (NumberFormatException ex) {
                // Fehlermeldung anzeigen
                outputArea.setText("FEHLER: Bitte einen gültigen Schlüssel (Zahl) eingeben.");
            }
        });

        // --- Komponenten zur Form hinzufügen ---
        formContainer.getChildren().addAll(
                new Label("Klartext (Eingabe)"),
                inputArea,
                new Label("Geheimtext (Ausgabe)"),
                outputArea,
                controlRow
        );

        this.getChildren().add(formContainer);
    }
}