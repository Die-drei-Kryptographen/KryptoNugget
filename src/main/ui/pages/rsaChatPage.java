package main.ui.pages;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import main.RandomnessManager;
import main.chat.RSAChat;
import main.chat.RSAChatMessage;
import main.chat.RSAChatParticipant;
import main.krypto.StandardAlphabets;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class rsaChatPage extends VBox {

    private RSAChat chat;
    private final HashMap<String, RSAChatParticipant> nameToParticipant = new HashMap<>();
    private final HashMap<UUID, String> uuidToName = new HashMap<>();

    private String currentViewer;
    private String currentReceiver;

    private ListView<String> lvChatPartner;
    private ListView<RSAChatMessage> lvMessages;
    private TextField txtMessage;
    private Button btnSend;
    private ComboBox<String> cbViewer;
    private TextArea statusLog;

    private TextField txtSeed, txtBits, txtRounds, txtParticipant;

    public rsaChatPage() {

        StandardAlphabets.addStandardAlphabets();

        setSpacing(25);
        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: #f5f7f9;");

        //--------------------------------------------------
        // Header mit Reset Icon Button
        //--------------------------------------------------
        Button btnReset = createButton("Reset 🔄", "#e74c3c");
        btnReset.setStyle(btnReset.getStyle() + "-fx-font-size: 13px; -fx-padding: 8 18;");

        HBox header = new HBox(btnReset);
        header.setAlignment(Pos.TOP_RIGHT);
        header.setMaxWidth(Double.MAX_VALUE);

        //--------------------------------------------------
        // 1) Chat-Einstellungen
        //--------------------------------------------------
        txtSeed = createTextFieldWithPrompt("Seed");
        txtSeed.setId("txtSeed");
        txtBits = createTextFieldWithPrompt("Bits");
        txtBits.setId("txtBits");
        txtBits.setText("2048");
        txtRounds = createTextFieldWithPrompt("Runden");
        txtRounds.setId("txtRounds");
        txtRounds.setText("40");

        HBox hboxInputs = new HBox(20, createVBox("Seed", txtSeed), createVBox("Bits", txtBits), createVBox("Runden", txtRounds));
        hboxInputs.setAlignment(Pos.BOTTOM_CENTER);
        Button btnCreateChat = createButton("Chat erstellen", "#3498db");
        btnCreateChat.setId("btnCreateChat");
        VBox settingsArea = new VBox(15, hboxInputs, btnCreateChat);
        settingsArea.setAlignment(Pos.CENTER);

        //--------------------------------------------------
        // 2) Teilnehmer hinzufügen
        //--------------------------------------------------
        txtParticipant = createTextFieldWithPrompt("Name eingeben");
        txtParticipant.setId("txtParticipant");
        Button btnAddParticipant = createButton("Teilnehmer hinzufügen", "#2ecc71");
        btnAddParticipant.setId("btnAddParticipant");
        btnAddParticipant.setDisable(true);

        HBox hboxParticipants = new HBox(20, createVBox("Neuer Teilnehmer", txtParticipant), btnAddParticipant);
        hboxParticipants.setAlignment(Pos.BOTTOM_CENTER);

        //--------------------------------------------------
        // 3) Status Log
        //--------------------------------------------------
        statusLog = new TextArea();
        statusLog.setId("statusLog");
        statusLog.setEditable(false);
        statusLog.setPrefHeight(100);
        statusLog.setStyle("-fx-control-inner-background: #1a1a1a; -fx-text-fill: #00ff00; " +
                "-fx-font-family: 'Consolas'; -fx-background-radius: 20; -fx-background-insets: 0; " +
                "-fx-border-radius: 20; -fx-border-color: transparent;");

        VBox logContainer = new VBox(5, new Label("System Log:"), statusLog);
        logContainer.setPadding(new Insets(10));
        logContainer.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-border-radius: 25; " +
                "-fx-background-color: white; -fx-background-radius: 25;");

        //--------------------------------------------------
        // 4) Chat-Bereich (Grauer Hintergrund links)
        //--------------------------------------------------
        cbViewer = new ComboBox<>();
        cbViewer.setPromptText("Wer bist du?");
        cbViewer.setId("cbViewer");
        cbViewer.setPrefWidth(220);
        cbViewer.setStyle("-fx-background-radius: 20; -fx-background-insets: 0;");

        lvChatPartner = new ListView<>();
        lvChatPartner.setId("lvChatPartner");
        // CSS-Injektion für die Auswahlfarbe (Selection Color)
        lvChatPartner.setStyle(
                "-fx-background-radius: 20; -fx-background-insets: 0; -fx-background-color: transparent; " +
                        "-fx-control-inner-background: #f0f2f5;"
        );

        lvChatPartner.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    HBox hBox = new HBox(10);
                    hBox.setAlignment(Pos.CENTER_LEFT);
                    Label nameLabel = new Label(item);
                    nameLabel.setMaxWidth(Double.MAX_VALUE);
                    HBox.setHgrow(nameLabel, Priority.ALWAYS);
                    nameLabel.setStyle("-fx-text-fill: black; -fx-font-weight: bold;");

                    Button btnKey = new Button("🔑");
                    btnKey.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand;");
                    btnKey.setOnAction(event -> {
                        RSAChatParticipant p = nameToParticipant.get(item);
                        showPublicKeyPopup(item, p.getPublicKey().getN(), p.getPublicKey().getE());
                        event.consume();
                    });
                    hBox.getChildren().addAll(nameLabel, btnKey);
                    setGraphic(hBox);

                    // Dynamisches Styling basierend auf Selektion
                    selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                        if (isSelected) {
                            setStyle("-fx-background-color: #bbdefb; -fx-background-radius: 10; -fx-text-fill: black;");
                        } else {
                            setStyle("-fx-background-color: transparent; -fx-text-fill: black;");
                        }
                    });

                    // Initialer State
                    if (isSelected()) {
                        setStyle("-fx-background-color: #bbdefb; -fx-background-radius: 10; -fx-text-fill: black;");
                    } else {
                        setStyle("-fx-background-color: transparent; -fx-text-fill: black;");
                    }
                }
            }
        });

        VBox leftPanel = new VBox(15, new Label("Profil:"), cbViewer, new Separator(), new Label("Chats:"), lvChatPartner);
        leftPanel.setPadding(new Insets(15));
        leftPanel.setPrefWidth(250);
        leftPanel.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 30; -fx-border-color: #dfe6e9; -fx-border-radius: 30;");

        lvMessages = new ListView<>();
        lvMessages.setId("lvMessages");
        lvMessages.setStyle("-fx-background-color: #cfd8dc; -fx-control-inner-background: #cfd8dc; " +
                "-fx-background-radius: 30; -fx-background-insets: 0; -fx-border-radius: 30; -fx-border-color: transparent;");

        lvMessages.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(RSAChatMessage msg, boolean empty) {
                super.updateItem(msg, empty);
                setStyle("-fx-background-color: transparent; -fx-text-fill: black;");
                if (empty || msg == null || currentViewer == null) { setGraphic(null); return; }

                RSAChatParticipant viewerPart = nameToParticipant.get(currentViewer);
                String encrypted = msg.getMessageForReceiver(viewerPart.getUUID());
                String decrypted = viewerPart.decryptMessage(encrypted, chat.getAlphabet());
                boolean sentByMe = viewerPart.getUUID().equals(msg.getSender());

                Label lblInfo = new Label(sentByMe ? "Du" : uuidToName.getOrDefault(msg.getSender(), "Unbekannt"));
                lblInfo.setStyle("-fx-font-size: 10px; -fx-text-fill: #636e72; -fx-font-weight: bold;");

                Label lblDec = new Label(decrypted);
                lblDec.setWrapText(true);
                lblDec.setStyle("-fx-font-size: 14px; -fx-text-fill: black;");

                VBox bubble = new VBox(2, lblInfo, lblDec, new Label("Klicken für Code") {{ setStyle("-fx-font-size: 8px; -fx-text-fill: #b2bec3;"); }});
                bubble.setPadding(new Insets(10, 15, 8, 15)); bubble.setMaxWidth(300);
                bubble.setStyle("-fx-background-radius: 20; -fx-cursor: hand; -fx-background-insets: 0; " +
                        (sentByMe ? "-fx-background-color: #dcf8c6; -fx-border-color: #c0dfaf; -fx-border-radius: 20;"
                                : "-fx-background-color: #ffffff; -fx-border-color: #b2bec3; -fx-border-radius: 20;"));

                bubble.setOnMouseClicked(e -> showEncryptedPopup(encrypted));
                HBox align = new HBox(bubble); align.setPadding(new Insets(6, 12, 6, 12)); align.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
                setGraphic(align);
            }
        });

        txtMessage = createTextFieldWithPrompt("Nachricht...");
        txtMessage.setId("txtMessage");
        btnSend = createButton("Senden", "#e67e22");
        btnSend.setId("btnSend");
        btnSend.setDisable(true);
        HBox hboxMsg = new HBox(15, txtMessage, btnSend);
        hboxMsg.setAlignment(Pos.CENTER);
        HBox.setHgrow(txtMessage, Priority.ALWAYS);

        VBox centerArea = new VBox(15, lvMessages, hboxMsg);
        VBox.setVgrow(lvMessages, Priority.ALWAYS);

        BorderPane chatPane = new BorderPane();
        chatPane.setLeft(leftPanel);
        chatPane.setCenter(centerArea);
        BorderPane.setMargin(centerArea, new Insets(0, 0, 0, 20));
        VBox.setVgrow(chatPane, Priority.ALWAYS);

        getChildren().addAll(header, settingsArea, new Separator(), hboxParticipants, logContainer, chatPane);

        //--------------------------------------------------
        // Logik & Event Handler (Reset, Add, Send)
        //--------------------------------------------------
        btnReset.setOnAction(e -> {
            RandomnessManager.resetCentralCounter();
            chat = null;
            nameToParticipant.clear();
            uuidToName.clear();
            cbViewer.getItems().clear();
            lvChatPartner.getItems().clear();
            lvMessages.getItems().clear();
            statusLog.clear();
            txtSeed.clear();
            txtParticipant.clear();
            btnAddParticipant.setDisable(true);
            btnSend.setDisable(true);
            log("System wurde zurückgesetzt 🔄");
        });

        btnCreateChat.setOnAction(e -> {
            BigInteger seedVal = txtSeed.getText().isEmpty() ? BigInteger.valueOf(69) : new BigInteger(txtSeed.getText());
            chat = new RSAChat("utf16", seedVal, Integer.parseInt(txtBits.getText()), Integer.parseInt(txtRounds.getText()));
            log("RSA Chat erstellt.");
            btnAddParticipant.setDisable(false);
        });

        btnAddParticipant.setOnAction(e -> {
            if (chat == null) return;
            String name = txtParticipant.getText().trim();
            if (name.isEmpty() || nameToParticipant.containsKey(name)) return;
            if (getScene() != null) getScene().setCursor(Cursor.WAIT);
            btnAddParticipant.setDisable(true);
            new Thread(() -> {
                RSAChatParticipant p = chat.addParticipant(name);
                Platform.runLater(() -> {
                    nameToParticipant.put(name, p);
                    uuidToName.put(p.getUUID(), name);
                    cbViewer.getItems().add(name);
                    log("Teilnehmer '" + name + "' registriert.");
                    txtParticipant.clear();
                    if (getScene() != null) getScene().setCursor(Cursor.DEFAULT);
                    btnAddParticipant.setDisable(false);
                });
            }).start();
        });

        cbViewer.setOnAction(e -> {
            currentViewer = cbViewer.getValue();
            updatePartnerList();
            lvMessages.getItems().clear();
        });

        lvChatPartner.getSelectionModel().selectedItemProperty().addListener((o, oldV, newV) -> {
            currentReceiver = newV;
            btnSend.setDisable(currentReceiver == null);
            updateMessageView();
        });

        btnSend.setOnAction(e -> {
            String msgText = txtMessage.getText();
            if (msgText.isEmpty()) return;
            if (getScene() != null) getScene().setCursor(Cursor.WAIT);
            btnSend.setDisable(true);
            new Thread(() -> {
                UUID sID = nameToParticipant.get(currentViewer).getUUID();
                UUID rID = nameToParticipant.get(currentReceiver).getUUID();
                chat.sendMessage(sID, msgText, rID);
                Platform.runLater(() -> {
                    txtMessage.clear();
                    updateMessageView();
                    if (getScene() != null) getScene().setCursor(Cursor.DEFAULT);
                    btnSend.setDisable(false);
                });
            }).start();
        });

        txtParticipant.textProperty().addListener((o, a, b) -> btnAddParticipant.setDisable(b.isEmpty() || chat == null));
    }

    private void showPublicKeyPopup(String name, BigInteger n, BigInteger e) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Public Key");
        alert.setHeaderText("Schlüssel von " + name);
        VBox content = new VBox(10, new Label("Modulus (n):"),
                new TextArea(n.toString()){{setEditable(false);setWrapText(true);setPrefHeight(100);setStyle("-fx-background-radius: 10; -fx-text-fill: black;");}},
                new Label("Exponent (e):"),
                new TextField(e.toString()){{setEditable(false);setStyle("-fx-background-radius: 10; -fx-text-fill: black;");}});
        alert.getDialogPane().setContent(content);
        alert.getDialogPane().setStyle("-fx-background-radius: 20; -fx-border-radius: 20;");
        alert.showAndWait();
    }

    private void showEncryptedPopup(String encrypted) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("RSA Ciphertext");
        TextArea area = new TextArea(encrypted);
        area.setEditable(false); area.setWrapText(true);
        area.setStyle("-fx-font-family: 'Courier New'; -fx-background-radius: 10; -fx-text-fill: black;");
        alert.getDialogPane().setContent(area);
        alert.getDialogPane().setStyle("-fx-background-radius: 20; -fx-border-radius: 20;");
        alert.showAndWait();
    }

    private void log(String msg) {
        statusLog.appendText("[" + java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")) + "] " + msg + "\n");
    }

    private void updatePartnerList() {
        List<String> others = nameToParticipant.keySet().stream().filter(n -> !n.equals(currentViewer)).collect(Collectors.toList());
        lvChatPartner.setItems(FXCollections.observableArrayList(others));
    }

    private void updateMessageView() {
        if (chat == null || currentViewer == null || currentReceiver == null) return;
        UUID vID = nameToParticipant.get(currentViewer).getUUID();
        UUID rID = nameToParticipant.get(currentReceiver).getUUID();
        List<RSAChatMessage> relevant = chat.getAllMessages().stream()
                .filter(m -> (m.getSender().equals(vID) && m.containsReceiver(rID)) || (m.getSender().equals(rID) && m.containsReceiver(vID)))
                .collect(Collectors.toList());
        lvMessages.setItems(FXCollections.observableArrayList(relevant));
        if(!relevant.isEmpty()) lvMessages.scrollTo(relevant.size()-1);
    }

    private TextField createTextFieldWithPrompt(String prompt) {
        TextField t = new TextField(); t.setPromptText(prompt); t.setPrefWidth(180); t.setAlignment(Pos.CENTER);
        t.setStyle("-fx-background-radius: 25; -fx-padding: 10; -fx-border-color: #bdc3c7; -fx-border-radius: 25; -fx-background-insets: 0; -fx-text-fill: black;");
        return t;
    }

    private VBox createVBox(String label, Control c) {
        return new VBox(5, new Label(label) {{ setStyle("-fx-font-weight: bold;"); }}, c);
    }

    private Button createButton(String text, String color) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 25; -fx-padding: 10 25; -fx-cursor: hand; -fx-background-insets: 0;");
        return b;
    }
}