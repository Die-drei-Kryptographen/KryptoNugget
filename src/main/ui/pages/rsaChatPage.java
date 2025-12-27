package main.ui.pages;

import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import main.chat.*;
import main.krypto.*;

import java.math.BigInteger;
import java.util.*;
import java.util.stream.Collectors;

public class rsaChatPage extends VBox {

    private RSAChat chat;
    private String currentViewer;
    private String currentReceiver;
    private String activeAlphabetKey;
    private boolean isNumberMode;

    private ListView<String> lvChatPartner;
    private ListView<RSAChatMessage> lvMessages;
    private TextField txtMessage;
    private Button btnSend;
    private ComboBox<String> cbViewer;
    private TextField txtSeed, txtBits, txtRounds;
    private TextArea statusLog;

    private final Map<String, UUID> nameToUUID = new HashMap<>();

    public rsaChatPage() {
        StandardAlphabets.addStandardAlphabets();
        showMenu();
    }

    private void showMenu() {
        this.chat = null;
        this.nameToUUID.clear();
        this.currentViewer = null;
        this.currentReceiver = null;

        this.getChildren().clear();
        this.setSpacing(40);
        this.setAlignment(Pos.CENTER);
        this.setStyle("-fx-background-color: linear-gradient(to bottom right, #eceff1, #cfd8dc);");

        Label title = new Label("RSA Chat Framework");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        VBox btnContainer = new VBox(20,
                createMenuButton("Buchstaben-Modus (ASCII)", "#3498db"),
                createMenuButton("Zahlen-Modus (Dezimal)", "#e67e22")
        );
        btnContainer.setAlignment(Pos.CENTER);

        ((Button)btnContainer.getChildren().get(0)).setOnAction(e -> { isNumberMode = false; setupChat("ascii", "Buchstaben-Modus"); });
        ((Button)btnContainer.getChildren().get(1)).setOnAction(e -> { isNumberMode = true; setupChat("decimal", "Zahlen-Modus"); });

        this.getChildren().addAll(title, btnContainer);
    }

    private void setupChat(String alphabetKey, String modeTitle) {
        this.activeAlphabetKey = alphabetKey;
        this.getChildren().clear();
        this.setSpacing(25);
        this.setPadding(new Insets(30));
        this.setAlignment(Pos.TOP_CENTER);
        this.setStyle("-fx-background-color: #f5f7f9;");

        // --- HEADER ---
        Button btnBack = new Button("← Modus wechseln");
        btnBack.setStyle("-fx-background-color: #607d8b; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand;");
        btnBack.setOnAction(e -> showMenu());

        Label lblTitle = new Label(modeTitle.toUpperCase());
        lblTitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #37474f;");

        Button btnReset = new Button("Reset ↻");
        btnReset.setStyle("-fx-background-color: #ef5350; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand;");
        btnReset.setOnAction(e -> { this.chat = null; this.nameToUUID.clear(); setupChat(activeAlphabetKey, modeTitle); });

        HBox header = new HBox(20, btnBack, new Pane(), lblTitle, new Pane(), btnReset);
        HBox.setHgrow(header.getChildren().get(1), Priority.ALWAYS);
        HBox.setHgrow(header.getChildren().get(3), Priority.ALWAYS);
        header.setAlignment(Pos.CENTER);

        // --- CONFIG PANEL ---
        if (isNumberMode) {
            txtSeed = createTextField("7"); txtBits = createTextField("16"); txtRounds = createTextField("40");
        } else {
            txtSeed = createTextField(""); txtBits = createTextField("2048"); txtRounds = createTextField("40");
        }

        HBox configBox = new HBox(25, createVBox("Seed (Primzahlquelle)", txtSeed), createVBox("Bits (Sicherheit)", txtBits), createVBox("Runden (Prüfung)", txtRounds));
        configBox.setAlignment(Pos.CENTER);
        configBox.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-background-radius: 12; -fx-border-color: #d1d9e0; -fx-border-radius: 12;");

        Button btnCreateChat = createButton("Chat-Instanz initialisieren", "#2980b9");
        btnCreateChat.setPrefWidth(320);

        // --- LOG AREA ---
        statusLog = new TextArea();
        statusLog.setEditable(false);
        statusLog.setPrefHeight(130);
        statusLog.setStyle("-fx-font-family: 'Consolas', 'Monospaced'; -fx-control-inner-background: #263238; -fx-text-fill: #80cbc4; -fx-background-radius: 8;");
        log("System bereit für " + modeTitle);

        // --- PARTICIPANT PANEL ---
        TextField txtParticipant = createTextField("");
        txtParticipant.setPromptText("Name eingeben...");
        Button btnAddParticipant = createButton("+ Teilnehmer", "#27ae60");
        btnAddParticipant.setDisable(true); // Initial aus

        HBox partBox = new HBox(15, createVBox("Neuer User", txtParticipant), btnAddParticipant);
        partBox.setAlignment(Pos.BOTTOM_CENTER);

        // --- MAIN CHAT AREA ---
        cbViewer = new ComboBox<>();
        cbViewer.setPromptText("Identität wählen...");
        cbViewer.setMaxWidth(Double.MAX_VALUE);

        lvChatPartner = new ListView<>();
        setupPartnerCellFactory();

        lvMessages = new ListView<>();
        lvMessages.setStyle("-fx-background-color: #eeeeee; -fx-background-radius: 10;");
        setupMessageCellFactory();

        txtMessage = createTextField("");
        txtMessage.setPromptText(isNumberMode ? "Zahl eingeben..." : "Sichere Nachricht schreiben...");
        btnSend = createButton("Senden", "#d35400");
        btnSend.setDisable(true); // Initial aus

        VBox leftPanel = new VBox(18, new Label("MEINE SICHT:"), cbViewer, new Separator(), new Label("PARTNER:"), lvChatPartner);
        leftPanel.setPrefWidth(250);
        leftPanel.setPadding(new Insets(20));
        leftPanel.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 10, 0, 0, 0);");

        BorderPane chatStage = new BorderPane();
        chatStage.setLeft(leftPanel);
        VBox.setMargin(chatStage, new Insets(10, 0, 0, 0));
        VBox messageArea = new VBox(12, lvMessages, new HBox(12, txtMessage, btnSend));
        messageArea.setPadding(new Insets(0, 0, 0, 20));
        chatStage.setCenter(messageArea);
        VBox.setVgrow(lvMessages, Priority.ALWAYS);
        HBox.setHgrow(txtMessage, Priority.ALWAYS);

        this.getChildren().addAll(header, configBox, btnCreateChat, statusLog, partBox, chatStage);

        // --- VALIDIERUNGS-LOGIK ---

        // 1. Initialisierung prüfen
        Runnable checkInitInput = () -> btnCreateChat.setDisable(txtSeed.getText().trim().isEmpty() || txtBits.getText().trim().isEmpty() || txtRounds.getText().trim().isEmpty());
        txtSeed.textProperty().addListener((o, a, b) -> checkInitInput.run());
        txtBits.textProperty().addListener((o, a, b) -> checkInitInput.run());
        txtRounds.textProperty().addListener((o, a, b) -> checkInitInput.run());
        checkInitInput.run();

        // 2. Teilnehmer-Feld prüfen
        txtParticipant.textProperty().addListener((o, a, b) -> {
            btnAddParticipant.setDisable(b.trim().isEmpty() || chat == null);
        });

        // 3. Nachricht-Feld prüfen (Send-Button)
        Runnable updateSendState = () -> {
            boolean hasViewer = currentViewer != null;
            boolean hasReceiver = currentReceiver != null;
            boolean hasText = !txtMessage.getText().trim().isEmpty();
            btnSend.setDisable(!(hasViewer && hasReceiver && hasText));
        };
        txtMessage.textProperty().addListener((o, a, b) -> updateSendState.run());

        // --- BUTTON ACTIONS ---

        btnCreateChat.setOnAction(e -> {
            try {
                int bVal = Integer.parseInt(txtBits.getText().trim());
                if (bVal < 12) { log("❌ Fehler: Min. 12 Bits nötig."); return; }
                chat = new RSAChat(activeAlphabetKey, new BigInteger(txtSeed.getText().trim()), bVal, Integer.parseInt(txtRounds.getText().trim()));
                log("✅ Chat-Instanz initialisiert.");
                btnCreateChat.setDisable(true);
                // Teilnehmer-Button aktivieren, falls Text schon drin steht
                if (!txtParticipant.getText().trim().isEmpty()) btnAddParticipant.setDisable(false);
            } catch (Exception ex) { log("❌ Init-Fehler: " + ex.getMessage()); }
        });

        btnAddParticipant.setOnAction(e -> {
            String name = txtParticipant.getText().trim();
            if (!name.isEmpty() && chat != null) {
                this.getScene().setCursor(Cursor.WAIT);
                btnAddParticipant.setDisable(true);
                log("⏳ Generiere RSA-Keys für '" + name + "'...");
                Task<RSAChatParticipant> task = new Task<>() { @Override protected RSAChatParticipant call() { return chat.addParticipant(name); } };
                task.setOnSucceeded(ev -> {
                    RSAChatParticipant p = task.getValue();
                    nameToUUID.put(name, p.getUUID());
                    cbViewer.getItems().add(name);
                    log("✅ Teilnehmer '" + name + "' bereit.");
                    this.getScene().setCursor(Cursor.DEFAULT);
                    txtParticipant.clear();
                });
                new Thread(task).start();
            }
        });

        cbViewer.setOnAction(e -> { currentViewer = cbViewer.getValue(); updatePartnerList(); updateMessageView(); updateSendState.run(); });
        lvChatPartner.getSelectionModel().selectedItemProperty().addListener((o, a, n) -> { currentReceiver = n; updateMessageView(); updateSendState.run(); });

        btnSend.setOnAction(e -> {
            try {
                String input = txtMessage.getText();
                if (isNumberMode) new BigInteger(input);
                chat.sendMessage(nameToUUID.get(currentViewer), input, nameToUUID.get(currentReceiver));
                txtMessage.clear();
                updateMessageView();
            } catch (Exception ex) { log("❌ Fehler: Nur Zahlen erlaubt!"); }
        });
    }

    private void setupPartnerCellFactory() {
        lvChatPartner.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String name, boolean empty) {
                super.updateItem(name, empty);
                if (empty || name == null) { setGraphic(null); setText(null); }
                else {
                    Label lblName = new Label(name); lblName.setStyle("-fx-font-weight: bold;");
                    Button btnInfo = new Button("Key"); btnInfo.setStyle("-fx-font-size: 10px; -fx-cursor: hand;");
                    btnInfo.setOnAction(e -> {
                        RSAChatParticipant p = chat.getParticipant(nameToUUID.get(name));
                        log("🔑 " + name.toUpperCase() + ": e=" + p.getPublicKey().getE() + ", n=" + p.getPublicKey().getN());
                    });
                    HBox box = new HBox(10, lblName, new Pane(), btnInfo);
                    HBox.setHgrow(box.getChildren().get(1), Priority.ALWAYS);
                    box.setAlignment(Pos.CENTER_LEFT);
                    setGraphic(box);
                }
            }
        });
    }

    private void setupMessageCellFactory() {
        lvMessages.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(RSAChatMessage msg, boolean empty) {
                super.updateItem(msg, empty);
                setStyle("-fx-background-color: transparent; -fx-padding: 8;");
                if (empty || msg == null || currentViewer == null) { setGraphic(null); return; }

                UUID vId = nameToUUID.get(currentViewer);
                String rawData = msg.getMessageForReceiver(vId);
                String decrypted = chat.getParticipant(vId).decryptMessage(rawData, activeAlphabetKey);
                boolean mine = msg.getSender().equals(vId);

                VBox bubble = new VBox(3);
                Label lblStatus = new Label(mine ? "An " + currentReceiver + ":" : "Von " + chat.getParticipant(msg.getSender()).getName() + ":");
                lblStatus.setStyle("-fx-font-size: 10px; -fx-text-fill: #95a5a6; -fx-font-weight: bold;");

                Label lblPlain = new Label(decrypted);
                lblPlain.setStyle("-fx-font-size: 15px; -fx-text-fill: #2c3e50;");
                lblPlain.setWrapText(true);

                Label lblHint = new Label("🔒 Verschlüsselt (Klick für Ciphertext)");
                lblHint.setStyle("-fx-font-size: 9px; -fx-text-fill: #bdc3c7; -fx-font-style: italic;");

                bubble.getChildren().addAll(lblStatus, lblPlain, lblHint);
                bubble.setPadding(new Insets(12));
                bubble.setMaxWidth(400);

                String color = mine ? "#dcf8c6" : "#ffffff";
                bubble.setStyle("-fx-background-radius: 18; -fx-background-color: " + color + "; -fx-border-color: #dee2e6; -fx-border-radius: 18; -fx-cursor: hand;");
                bubble.setEffect(new DropShadow(4, Color.color(0, 0, 0, 0.08)));

                bubble.setOnMouseClicked(e -> showDetailDialog(rawData, decrypted, mine ? "Eigene Nachricht" : "Empfangene Nachricht"));

                HBox wrapper = new HBox(bubble);
                wrapper.setAlignment(mine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
                setGraphic(wrapper);
            }
        });
    }

    private void showDetailDialog(String cipher, String plain, String title) {
        Alert alert = new Alert(Alert.AlertType.NONE);
        alert.setTitle("Kryptografie-Inspektor");
        alert.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setPrefWidth(550);

        Label lblHeader = new Label(title);
        lblHeader.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        VBox plainBox = new VBox(5, new Label("🔓 Klartext:"), new Label(plain));
        plainBox.getChildren().get(1).setStyle("-fx-font-size: 16px; -fx-padding: 10; -fx-background-color: #e8f5e9; -fx-background-radius: 8; -fx-font-weight: bold;");

        VBox cipherBox = new VBox(5, new Label("📦 Ciphertext (Transportweg):"));
        TextArea areaCipher = new TextArea(cipher);
        areaCipher.setWrapText(true); areaCipher.setEditable(false); areaCipher.setPrefHeight(200);
        areaCipher.setStyle("-fx-font-family: 'Consolas'; -fx-control-inner-background: #fafafa;");
        cipherBox.getChildren().add(areaCipher);

        content.getChildren().addAll(lblHeader, new Separator(), plainBox, cipherBox);
        alert.getDialogPane().setContent(content);
        alert.showAndWait();
    }

    private void log(String msg) {
        if (statusLog != null) statusLog.appendText("[" + new java.util.Date().toString().substring(11, 19) + "] " + msg + "\n");
    }

    private void updatePartnerList() {
        if (currentViewer == null) return;
        List<String> others = nameToUUID.keySet().stream().filter(n -> !n.equals(currentViewer)).collect(Collectors.toList());
        lvChatPartner.setItems(FXCollections.observableArrayList(others));
    }

    private void updateMessageView() {
        if (chat == null || currentViewer == null || currentReceiver == null) return;
        UUID v = nameToUUID.get(currentViewer);
        UUID r = nameToUUID.get(currentReceiver);
        lvMessages.setItems(FXCollections.observableArrayList(chat.getAllMessages().stream()
                .filter(m -> (m.getSender().equals(v) && m.containsReceiver(r)) || (m.getSender().equals(r) && m.containsReceiver(v)))
                .collect(Collectors.toList())));
        lvMessages.scrollTo(lvMessages.getItems().size() - 1);
    }

    private TextField createTextField(String text) {
        TextField t = new TextField(text);
        t.setStyle("-fx-background-radius: 6; -fx-padding: 10; -fx-border-color: #cfd8dc; -fx-border-radius: 6; -fx-background-color: white;");
        return t;
    }

    private VBox createVBox(String l, Control c) {
        Label lbl = new Label(l); lbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #546e7a; -fx-font-size: 11px;");
        return new VBox(6, lbl, c);
    }

    private Button createButton(String t, String c) {
        Button b = new Button(t);
        b.setStyle("-fx-background-color: " + c + "; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 10 22; -fx-font-weight: bold; -fx-cursor: hand;");
        // Optische Rückmeldung bei Deaktivierung
        b.opacityProperty().bind(javafx.beans.binding.Bindings.when(b.disabledProperty()).then(0.5).otherwise(1.0));
        return b;
    }

    private Button createMenuButton(String text, String color) {
        Button b = new Button(text);
        b.setPrefSize(400, 100);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 20px; -fx-background-radius: 15; -fx-font-weight: bold; -fx-cursor: hand;");
        b.setEffect(new DropShadow(10, Color.color(0, 0, 0, 0.2)));
        return b;
    }
}