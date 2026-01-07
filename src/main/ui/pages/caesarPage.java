package main.ui.pages;

import javafx.scene.control.*;
import main.krypto.Caesar;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

//Page für die Caesar-Verschlüsselung
public class caesarPage extends VBox {

    //UI-Komponenten für die Page werden initialisiert
    private final TextArea inputArea = new TextArea();
    private final TextArea outputArea = new TextArea();
    private final TextField keyField = new TextField();
    private final ToggleGroup modeGroup = new ToggleGroup();
    private final Button actionBtn = new Button("Verschlüsseln");

    //Konstruktor der Page
    public caesarPage() {
        setSpacing(30);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(50));
        setStyle("-fx-background-color: #ecf0f1;");

        //Radiobuttons zum Auswählen, ob Eingabe ver- oder entschlüsselt werden soll
        RadioButton encryptMode = new RadioButton("Verschlüsseln");
        encryptMode.setToggleGroup(modeGroup);
        encryptMode.setSelected(true);

        RadioButton decryptMode = new RadioButton("Entschlüsseln");
        decryptMode.setToggleGroup(modeGroup);

        HBox modeBox = new HBox(30, encryptMode, decryptMode);
        modeBox.setAlignment(Pos.CENTER);

        //Eingabefeld für den Text, der ver- oder entschlüsselt werden soll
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

        //Ausgabefeld für den ent- oder verschlüsselten Text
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

        //Eingabe des Schlüssels und das Label für die Eingabe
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

        //Button für die Ent- oder Verschlüsselung. Hier wird Style und Id gesetzt(Benötigt für UI-Test)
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

        // Event Handler für den Wechsel zwischen Ver- und Entschlüsseln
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
            inputArea.clear();
            outputArea.clear();
        });


        //Event Handler für den Button der die Ver- oder Entschlüsselung durchführt
        actionBtn.setOnAction(e -> {
            try {
                int key = Integer.parseInt(keyField.getText());
                if (encryptMode.isSelected()) {
                    outputArea.setText(Caesar.encrypt(inputArea.getText(), key));
                } else {
                    outputArea.setText(Caesar.decrypt(inputArea.getText(), key));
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

        //Zusammenbau des Layouts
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