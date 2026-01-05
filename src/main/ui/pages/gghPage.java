package main.ui.pages;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import main.krypto.*;
import main.math.BigIntegerVector;
import java.math.BigInteger;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class gghPage extends VBox {

    private GGHKeySet keySet;

    private final TextArea inputArea = new TextArea();
    private final TextArea outputHistory = new TextArea();
    private final ToggleGroup modeGroup = new ToggleGroup();
    private final Button actionBtn = new Button("Verschlüsseln");

    private final TextField txtN = new TextField("3");
    private final TextField txtB = new TextField("100");
    private final TextField txtT = new TextField("2");
    private final TextField txtX = new TextField("5");
    private final TextField txtK = new TextField("1, 2");

    public gghPage() {

        txtN.setId("txtN");
        txtB.setId("txtB");
        txtX.setId("txtX");
        txtK.setId("txtK");
        inputArea.setId("inputArea");
        outputHistory.setId("outputHistory");
        actionBtn.setId("actionBtn");

        // Nutzt die gesamte Breite der VBox
        this.setSpacing(20);
        this.setAlignment(Pos.TOP_CENTER);
        this.setPadding(new Insets(30));
        this.setStyle("-fx-background-color: #f5f7f9;");

        // WICHTIG: Damit die Seite die volle Breite nutzt
        this.setMaxWidth(Double.MAX_VALUE);

        // --- 1. SCHLÜSSEL-KONFIGURATION ---
        Label configTitle = createStyledLabel("GGH Schlüssel-Konfiguration", "22px", true);

        GridPane configGrid = new GridPane();
        configGrid.setHgap(40); configGrid.setVgap(15);
        configGrid.setAlignment(Pos.CENTER);
        configGrid.setPadding(new Insets(25));
        configGrid.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-border-color: #bdc3c7; -fx-border-radius: 15;");

        // Die Textfelder sollen sich innerhalb des Grids etwas dehnen
        txtN.setPrefWidth(200); txtB.setPrefWidth(200);
        txtK.setPrefWidth(200); txtX.setPrefWidth(200);

        configGrid.add(createStyledLabel("Dimension (n):", "14px", false), 0, 0);
        configGrid.add(txtN, 1, 0);
        configGrid.add(createStyledLabel("Good Base (b):", "14px", false), 0, 1);
        configGrid.add(txtB, 1, 1);
        configGrid.add(createStyledLabel("Faktoren (k):", "14px", false), 2, 0);
        configGrid.add(txtK, 3, 0);
        configGrid.add(createStyledLabel("Runden (x):", "14px", false), 2, 1);
        configGrid.add(txtX, 3, 1);

        Button btnGen = new Button("Schlüsselpaar generieren");
        btnGen.setId("btnGen");
        btnGen.setPrefWidth(400); // Breiterer Button
        btnGen.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15; -fx-padding: 12 20; -fx-cursor: hand; -fx-font-size: 15px;");

        // --- 2. CRYPTO BEREICH ---
        Separator sep = new Separator();
        sep.setPadding(new Insets(10, 0, 10, 0));

        RadioButton encryptMode = new RadioButton("Verschlüsseln");
        RadioButton decryptMode = new RadioButton("Entschlüsseln");
        encryptMode.setToggleGroup(modeGroup); encryptMode.setSelected(true);
        encryptMode.setStyle("-fx-text-fill: #2c3e50; -fx-font-weight: bold; -fx-font-size: 16px;");
        decryptMode.setStyle("-fx-text-fill: #2c3e50; -fx-font-weight: bold; -fx-font-size: 16px;");
        decryptMode.setToggleGroup(modeGroup);

        HBox modeBox = new HBox(60, encryptMode, decryptMode);
        modeBox.setAlignment(Pos.CENTER);

        String areaStyle = "-fx-font-family: 'Consolas'; -fx-font-size: 15px; -fx-border-color: #bdc3c7; -fx-background-radius: 15; -fx-border-radius: 15; -fx-padding: 15;";
        inputArea.setPromptText("Vektor hier eingeben (z.B. 1, 2, 3)...");
        inputArea.setPrefHeight(100);
        inputArea.setMaxWidth(Double.MAX_VALUE); // Volle Breite!
        inputArea.setStyle(areaStyle);

        outputHistory.setEditable(false);
        outputHistory.setPrefHeight(400); // Mehr Höhe für das Log
        outputHistory.setMaxWidth(Double.MAX_VALUE); // Volle Breite!
        outputHistory.setStyle(areaStyle + "-fx-control-inner-background: #ffffff; -fx-text-fill: #34495e;");

        actionBtn.setMaxWidth(Double.MAX_VALUE); // Button streckt sich über die Breite
        actionBtn.setMinHeight(55);
        updateButtonStyle("#3498db");
        actionBtn.setDisable(true);

        // Historie Header
        Button btnClear = new Button("Historie leeren 🗑");
        btnClear.setId("btnClear");
        btnClear.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-background-radius: 10; -fx-padding: 8 15; -fx-cursor: hand;");
        btnClear.setOnAction(e -> outputHistory.clear());

        HBox historyHeader = new HBox(10, createStyledLabel("Historie & Detailliertes Log:", "18px", true), new Pane(), btnClear);
        HBox.setHgrow(historyHeader.getChildren().get(1), Priority.ALWAYS);
        historyHeader.setAlignment(Pos.CENTER_LEFT);

        // --- EVENT HANDLING ---
        btnGen.setOnAction(e -> {
            try {
                int n = Integer.parseInt(txtN.getText());
                BigInteger b = new BigInteger(txtB.getText());
                int t = Integer.parseInt(txtT.getText());
                int x = Integer.parseInt(txtX.getText());
                String[] kParts = txtK.getText().split(",");
                int[] k = new int[kParts.length];
                for(int i=0; i<kParts.length; i++) k[i] = Integer.parseInt(kParts[i].trim());

                keySet = GGHKeyGenerator.generate(n, b, t, x, k);
                actionBtn.setDisable(false);

                // Hier wurde die Ausgabe erweitert:
                String keyLog = "🔑 SCHLÜSSELPAAR GENERIERT\n\n" +
                        "🔓 Öffentlicher Schlüssel (Bad Base W):\n" + keySet.getPublicKey() + "\n\n" +
                        "🔒 Privater Schlüssel (Good Base V):\n" + keySet.getPrivateKey();

                addToHistory("🔑 KEYGEN", keyLog);

            } catch (Exception ex) {
                addToHistory("❌ FEHLER", "KeyGen fehlgeschlagen: " + ex.getMessage());
            }
        });

        modeGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (encryptMode.isSelected()) { actionBtn.setText("Verschlüsseln"); updateButtonStyle("#3498db"); }
            else { actionBtn.setText("Entschlüsseln"); updateButtonStyle("#27ae60"); }
        });

        actionBtn.setOnAction(e -> {
            try {
                BigIntegerVector inputVector = parseVector(inputArea.getText());
                if (encryptMode.isSelected()) {
                    BigIntegerVector cipher = GGH.encrypt(inputVector, keySet, Integer.parseInt(txtN.getText()), new BigInteger(txtB.getText()));
                    addToHistory("🔒 ENCRYPT", "Eingabe (m): " + inputVector + "\nErgebnis (c): " + cipher);
                } else {
                    BigIntegerVector plain = GGH.decrypt(inputVector, keySet);
                    addToHistory("🔓 DECRYPT", "Eingabe (c): " + inputVector + "\nErgebnis (m): " + plain);
                }
                inputArea.clear();
            } catch (Exception ex) { addToHistory("❌ FEHLER", ex.getMessage()); }
        });

        // --- LAYOUT ZUSAMMENBAU ---
        // VBox für den zentrierten Content mit maximaler Breite
        VBox contentBox = new VBox(20,
                configTitle, configGrid, btnGen, sep, modeBox,
                createStyledLabel("Eingabe (Vektor):", "16px", true), inputArea,
                actionBtn, historyHeader, outputHistory
        );
        contentBox.setAlignment(Pos.TOP_CENTER);
        contentBox.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(outputHistory, Priority.ALWAYS); // Log wächst mit dem Fenster

        // ScrollPane, die sich ebenfalls streckt
        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true); // Wichtig!
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        this.getChildren().add(scrollPane);
    }

    private Label createStyledLabel(String text, String size, boolean bold) {
        Label lbl = new Label(text);
        String style = "-fx-text-fill: #2c3e50; -fx-font-size: " + size + ";";
        if (bold) style += "-fx-font-weight: bold;";
        lbl.setStyle(style);
        return lbl;
    }

    private void addToHistory(String tag, String message) {
        String timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        outputHistory.appendText("[" + timestamp + "] " + tag + "\n" + message + "\n" + "─".repeat(100) + "\n\n");
        outputHistory.setScrollTop(Double.MAX_VALUE);
    }

    private void updateButtonStyle(String color) {
        actionBtn.setStyle(
                "-fx-background-color: " + color + ";" +
                        "-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; -fx-background-radius: 15; -fx-cursor: hand;"
        );
    }

    private BigIntegerVector parseVector(String input) {
        if (input == null || input.trim().isEmpty()) throw new RuntimeException("Eingabe ist leer!");
        String clean = input.replaceAll("[\\[\\]\\s]", "");
        String[] parts = clean.split(",");
        BigInteger[] vals = new BigInteger[parts.length];
        for(int i=0; i<parts.length; i++) vals[i] = new BigInteger(parts[i]);
        return new BigIntegerVector(vals);
    }
}