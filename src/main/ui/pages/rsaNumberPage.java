package main.ui.pages;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import main.krypto.*;
import java.math.BigInteger;

//Das ist die Page für den RSA-Zahlenmodus

public class rsaNumberPage extends VBox {

    //Hier werden alle UI-Elemente, die für die Page gebraucht werden, initalisiert

    private RSAKeySet keySet;
    private final TextArea inputArea = new TextArea();
    private final TextArea outputArea = new TextArea();
    private final TextField txtSeed = new TextField();
    private final TextField txtBits = new TextField();
    private final TextField txtRounds = new TextField();
    private final ToggleGroup modeGroup = new ToggleGroup();
    private final Button actionBtn = new Button("Verschlüsseln");
    private final Button btnGenerateKeys = new Button("RSA-Keys generieren");
    private final Label lblKeyStatus = new Label("Noch keine Keys erzeugt");
    private final Label lblPublicPreview = new Label("Klicken zum Anzeigen...");
    private final Label lblPrivatePreview = new Label("Klicken zum Anzeigen...");

    //Konstruktor der rsaNumberPage

    public rsaNumberPage() {

        setSpacing(25);
        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(40, 60, 40, 60));
        setStyle("-fx-background-color: #ecf0f1;");
        setMaxWidth(Double.MAX_VALUE);

        Label title = new Label("RSA Zahlenmodus");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        HBox keyInputBox = new HBox(25);
        keyInputBox.setAlignment(Pos.CENTER);

        VBox seedBox = createRoundedLabeledField("Seed", txtSeed, 240);
        VBox bitsBox = createRoundedLabeledField("Bits", txtBits, 200);
        txtBits.setText("2048");
        txtBits.setId("txtBits");

        txtSeed.setId("txtSeed");

        VBox roundsBox = createRoundedLabeledField("Runden", txtRounds, 200);
        txtRounds.setText("40");
        txtRounds.setId("txtRounds");
        keyInputBox.getChildren().addAll(seedBox, bitsBox, roundsBox);

        //Button zum Generieren der Keys
        btnGenerateKeys.setStyle("""
            -fx-font-size: 15px;
            -fx-background-color: #2ecc71;
            -fx-text-fill: white;
            -fx-background-radius: 20;
            -fx-padding: 10 30;
            -fx-cursor: hand;
            -fx-font-weight: bold;
        """);
        btnGenerateKeys.setId("btnGenerateKeys");

        HBox displayKeysBox = new HBox(25);
        displayKeysBox.setAlignment(Pos.CENTER);
        displayKeysBox.setMaxWidth(1200);
        displayKeysBox.getChildren().addAll(
                createPreviewCard("Public Key (e, n)", lblPublicPreview, true),
                createPreviewCard("Private Key (d, n)", lblPrivatePreview, false)
        );

        VBox mainContent = new VBox(25);
        mainContent.setAlignment(Pos.CENTER);
        mainContent.setMaxWidth(1200);

        //Das sind die Radiobuttons, um zwischen Ver-und Entschlüsseln wechseln zu können
        RadioButton encryptMode = new RadioButton("Verschlüsseln");
        encryptMode.setId("rbEncrypt");
        encryptMode.setToggleGroup(modeGroup);
        encryptMode.setSelected(true);
        RadioButton decryptMode = new RadioButton("Entschlüsseln");
        decryptMode.setId("rbDecrypt");
        decryptMode.setToggleGroup(modeGroup);

        //Style für die Radiobuttons
        String radioStyle = "-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-cursor: hand;";
        encryptMode.setStyle(radioStyle);
        decryptMode.setStyle(radioStyle);

        HBox modeBox = new HBox(60, encryptMode, decryptMode);
        modeBox.setAlignment(Pos.CENTER);

        //Eimgabefeld
        applyLargeAreaStyle(inputArea, "Zahl zum Verschlüsseln eingeben...");
        inputArea.setId("inputArea");

        //Ausgabefeld
        applyLargeAreaStyle(outputArea, "Ergebnis erscheint hier...");
        outputArea.setId("outputArea");
        outputArea.setEditable(false);

        //Der Button, der die Entschlüsselung und Verschlüsselung der Zahl im Eingabefeld auslöst
        actionBtn.setStyle("""
            -fx-font-size: 18px; 
            -fx-background-color: #3498db; 
            -fx-text-fill: white; 
            -fx-background-radius: 15; 
            -fx-padding: 12 50; 
            -fx-cursor: hand;
            -fx-font-weight: bold;
        """);
        actionBtn.setDisable(true);

        HBox actionAlign = new HBox(actionBtn);
        actionBtn.setId("btnAction");
        actionAlign.setAlignment(Pos.CENTER);

        mainContent.getChildren().addAll(
                modeBox,
                new Separator(),
                createSectionLabel("Eingabe"), inputArea,
                createSectionLabel("Ausgabe"), outputArea,
                actionAlign
        );

        setupLogic(encryptMode);

        getChildren().addAll(title, keyInputBox, btnGenerateKeys, lblKeyStatus, displayKeysBox, new Separator(), mainContent);
    }


    //Hilfsmethoden um Style bei mehreren UI-Elementen zu ändern, ohne immer wieder das gleiche zu tun

    private VBox createRoundedLabeledField(String labelText, TextField tf, double width) {
        Label l = new Label(labelText);
        l.setStyle("-fx-text-fill: #7f8c8d; -fx-font-weight: bold; -fx-font-size: 14px;");
        tf.setStyle("-fx-font-size: 14px; -fx-background-radius: 15; -fx-border-radius: 15; -fx-border-color: #bdc3c7; -fx-padding: 10; -fx-background-color: white;");
        tf.setPrefWidth(width);
        VBox box = new VBox(8, l, tf);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private void applyLargeAreaStyle(TextArea ta, String prompt) {
        ta.setPromptText(prompt);
        ta.setPrefHeight(250);
        ta.setWrapText(true);
        ta.setStyle("-fx-font-size: 14px; -fx-background-radius: 20; -fx-border-radius: 20; -fx-border-color: #bdc3c7; -fx-padding: 15; -fx-background-color: white;");
        VBox.setVgrow(ta, Priority.ALWAYS);
    }

    private Label createSectionLabel(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        return l;
    }


    //In dieser Methode befindet sich die Logik für den generateKeyButton und für den actionBtn, der die Verschlüsselung und Entschlüsselung auslöst
    private void setupLogic(RadioButton encryptMode) {
        modeGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            boolean isEncrypt = encryptMode.isSelected();
            actionBtn.setText(isEncrypt ? "Verschlüsseln" : "Entschlüsseln");
            inputArea.setPromptText(isEncrypt ? "Zahl zum Verschlüsseln eingeben..." : "Zahl zum Entschlüsseln eingeben...");
            outputArea.clear();
        });

        btnGenerateKeys.setOnAction(e -> {
            setLoadingState(true);
            String seedText = txtSeed.getText().trim();
            String bitsText = txtBits.getText().trim();
            String roundsText = txtRounds.getText().trim();

            new Thread(() -> {
                try {
                    BigInteger seed = seedText.isEmpty() ? BigInteger.valueOf(69) : new BigInteger(seedText);
                    int bits = Integer.parseInt(bitsText);
                    int rounds = Integer.parseInt(roundsText);

                    RSAKeySet generatedKeys = RSAKeyGenerator.generate(seed, bits, rounds);

                    Platform.runLater(() -> {
                        this.keySet = generatedKeys;
                        lblKeyStatus.setText("Schlüssel bereit!");
                        lblKeyStatus.setId("lblKeyStatus");
                        lblKeyStatus.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                        lblPublicPreview.setText("Public Key bereit (Klicken)");
                        lblPrivatePreview.setText("Private Key bereit (Klicken)");
                        actionBtn.setDisable(false);
                        setLoadingState(false);
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        setLoadingState(false);
                        showError("Fehler", "Generierung fehlgeschlagen: " + ex.getMessage());
                    });
                }
            }).start();
        });

        actionBtn.setOnAction(e -> {
            try {
                BigInteger val = new BigInteger(inputArea.getText().trim());
                if (encryptMode.isSelected()) {
                    outputArea.setText(RSA.encryptNumber(val, keySet.getPublicKey()).toString());
                } else {
                    outputArea.setText(RSA.decryptNumber(val, keySet.getPrivateKey()).toString());
                }
            } catch (Exception ex) {
                showError("Fehler", "Bitte eine gültige Zahl eingeben.");
            }
        });
    }

    //Methode, um bei generieren der Keys die Ausgabe des StatusLabels zu regeln
    private void setLoadingState(boolean isLoading) {
        if (isLoading) {
            this.setCursor(Cursor.WAIT);
            btnGenerateKeys.setDisable(true);
            btnGenerateKeys.setText("Berechne...");
        } else {
            this.setCursor(Cursor.DEFAULT);
            btnGenerateKeys.setDisable(false);
            btnGenerateKeys.setText("RSA-Keys generieren");
        }
    }

    //Baut die Anzeige des Private Key und Public Keys zusammen, die man im UI sieht. Also die drauf steht Klick mich an für Private/Public Key
    private VBox createPreviewCard(String title, Label previewLabel, boolean isPublic) {
        Label t = new Label(title);
        t.setStyle("-fx-text-fill: #2c3e50; -fx-font-weight: bold; -fx-font-size: 15px;");
        previewLabel.setStyle("-fx-background-color: white; -fx-border-color: #bdc3c7; -fx-border-radius: 15; -fx-background-radius: 15; -fx-padding: 15; -fx-text-fill: #7f8c8d; -fx-cursor: hand; -fx-font-size: 14px;");
        previewLabel.setMaxWidth(Double.MAX_VALUE);
        previewLabel.setAlignment(Pos.CENTER);
        previewLabel.setOnMouseClicked(e -> {
            if (keySet != null) {
                String keyContent = isPublic ?
                        "e: " + keySet.getPublicKey().getE() + "\n\nn: " + keySet.getPublicKey().getN() :
                        "d: " + keySet.getPrivateKey().getD() + "\n\nn: " + keySet.getPrivateKey().getN();
                showKeyPopup(title, keyContent);
            }
        });
        VBox box = new VBox(8, t, previewLabel);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    //Popup Fenster, wenn man sich Public Key oder Private Key im Detail anzeigen will
    private void showKeyPopup(String title, String content) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle(title);
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: #ecf0f1;");
        TextArea area = new TextArea(content);
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefSize(550, 400);
        area.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 14px; -fx-background-radius: 10;");
        Button copyBtn = new Button("Kopieren");
        copyBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 10;");
        copyBtn.setOnAction(e -> {
            Clipboard clipboard = Clipboard.getSystemClipboard();
            ClipboardContent cc = new ClipboardContent();
            cc.putString(content);
            clipboard.setContent(cc);
            copyBtn.setText("Kopiert!");
            copyBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-padding: 10 20; -fx-background-radius: 10;");
        });
        Button closeBtn = new Button("Schließen");
        closeBtn.setStyle("-fx-background-radius: 10; -fx-padding: 10 20;");
        closeBtn.setOnAction(e -> popup.close());
        HBox buttons = new HBox(15, copyBtn, closeBtn);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        layout.getChildren().addAll(new Label(title), area, buttons);
        popup.setScene(new Scene(layout));
        popup.showAndWait();
    }

    //Methode, um Errors auszugeben
    private void showError(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}