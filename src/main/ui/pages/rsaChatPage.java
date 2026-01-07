package main.ui.pages;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import main.RandomnessManager;
import main.chat.RSAChat;
import main.chat.RSAChatMessage;
import main.chat.RSAChatParticipant;
import main.krypto.StandardAlphabets;
import main.krypto.RSAPublicKey;
import main.krypto.RSAPrivateKey;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

//Page für den RSAChat
public class rsaChatPage extends VBox {

    //Hier werden alle UI-Elemente oder Hilfselemente für die Logik initialisiert
    private RSAChat chat;
    private final HashMap<String, RSAChatParticipant> nameToParticipant = new HashMap<>();
    private final HashMap<UUID, String> uuidToName = new HashMap<>();
    private String currentViewer;
    private String currentReceiver;
    private ListView<String> lvChatPartner;
    private ListView<RSAChatMessage> lvMessages;
    private TextField txtMessage;
    private Button btnSend;
    private Button btnShowMyKey;
    private ComboBox<String> cbViewer;
    private TextArea statusLog;
    private TextField txtSeed, txtBits, txtRounds, txtParticipant;

    //Konstruktor der rsaChatPage
    public rsaChatPage() {

        //Hinzufügen der StandardAlhphabets, wichtig für Chat-Initialisierung und die Kommunikation
        StandardAlphabets.addStandardAlphabets();

        setSpacing(25);
        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(20));
        setStyle("-fx-background-color: #f5f7f9;");

        Button btnReset = createButton("Reset 🔄", "#e74c3c");
        btnReset.setStyle(btnReset.getStyle() + "-fx-font-size: 13px; -fx-padding: 8 18;");

        HBox header = new HBox(btnReset);
        header.setAlignment(Pos.TOP_RIGHT);
        header.setMaxWidth(Double.MAX_VALUE);

        //Eingabelemente für die Chatinitalisierung
        txtSeed = createTextFieldWithPrompt("Seed");
        txtSeed.setId("txtSeed");
        txtBits = createTextFieldWithPrompt("Bits");
        txtBits.setText("2048");
        txtBits.setId("txtBits");
        txtRounds = createTextFieldWithPrompt("Runden");
        txtRounds.setText("40");
        txtRounds.setId("txtRounds");

        //Diese werden dann in eine horizontale Box hinzugefügt
        HBox hboxInputs = new HBox(20, createVBox("Seed", txtSeed), createVBox("Bits", txtBits), createVBox("Runden", txtRounds));
        hboxInputs.setAlignment(Pos.BOTTOM_CENTER);

        //Button zum Erstellen des Chats
        Button btnCreateChat = createButton("Chat erstellen", "#3498db");
        btnCreateChat.setDisable(true);
        btnCreateChat.setId("btnCreateChat");

        //Listener, um zu prüfen, ob alle Felder Inhalt besitzen
        Runnable checkChatFields = () -> {
            boolean isReady = !txtSeed.getText().trim().isEmpty() &&
                    !txtBits.getText().trim().isEmpty() &&
                    !txtRounds.getText().trim().isEmpty();
            btnCreateChat.setDisable(!isReady);
        };

        txtSeed.textProperty().addListener((o, v, n) -> checkChatFields.run());
        txtBits.textProperty().addListener((o, v, n) -> {
            if (!n.matches("\\d*")) txtBits.setText(v);
            checkChatFields.run();
        });
        txtRounds.textProperty().addListener((o, v, n) -> {
            if (!n.matches("\\d*")) txtRounds.setText(v);
            checkChatFields.run();
        });

        VBox settingsArea = new VBox(15, hboxInputs, btnCreateChat);
        settingsArea.setAlignment(Pos.CENTER);

        //Hier ist das Eingabefeld und der Button zum Hinzufügen eines Teilnehmers
        txtParticipant = createTextFieldWithPrompt("Name eingeben");
        txtParticipant.setId("txtParticipant");
        Button btnAddParticipant = createButton("Teilnehmer hinzufügen", "#2ecc71");
        btnAddParticipant.setId("btnAddParticipant");
        btnAddParticipant.setDisable(true);

        HBox hboxParticipants = new HBox(20, createVBox("Neuer Teilnehmer", txtParticipant), btnAddParticipant);
        hboxParticipants.setAlignment(Pos.BOTTOM_CENTER);

        //Hier ist der StatusLog, welcher jegliche Events, die im UI passieren ausgibt
        statusLog = new TextArea();
        statusLog.setId("statusLog");
        statusLog.setEditable(false);
        statusLog.setPrefHeight(150);
        statusLog.setStyle("-fx-control-inner-background: #1a1a1a; -fx-text-fill: #00ff00; -fx-font-family: 'Consolas'; " +
                "-fx-background-color: #1a1a1a; -fx-background-radius: 35; -fx-border-radius: 35; -fx-padding: 10;");

        VBox logContainer = new VBox(5, new Label("System Log:"), statusLog);
        logContainer.setPadding(new Insets(10));
        logContainer.setStyle("-fx-border-color: #bdc3c7; -fx-border-width: 1; -fx-border-radius: 40; -fx-background-color: white; -fx-background-radius: 40;");
        VBox.setVgrow(logContainer, Priority.ALWAYS);

        //Hier started schon der Chatbereich
        //Zuerst die Combobox für die Auswahl aus welcher Sicht man gerade schreibt
        cbViewer = new ComboBox<>();
        cbViewer.setPromptText("Wer bist du?");
        cbViewer.setPrefWidth(220);
        cbViewer.setStyle("-fx-background-radius: 20;");
        cbViewer.setId("cbViewer");

        //Button zum Anzeigen des eigenenen Schlüssels
        btnShowMyKey = new Button("Mein Schlüssel 🔑");
        btnShowMyKey.setDisable(true);
        btnShowMyKey.setMaxWidth(Double.MAX_VALUE);
        btnShowMyKey.setStyle("-fx-background-color: #34495e; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 20;");
        btnShowMyKey.setId("btnShowMyKey");

        //Liste der Chats/Chatpartner
        lvChatPartner = new ListView<>();
        lvChatPartner.setId("lvChatPartner");
        lvChatPartner.setStyle("-fx-background-radius: 20; -fx-background-color: transparent; -fx-control-inner-background: #f0f2f5;");

        //Hier wird diese Liste konfiguriert
        lvChatPartner.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); setText(null); setStyle("-fx-background-color: transparent;"); }
                else {
                    HBox hBox = new HBox(10); hBox.setAlignment(Pos.CENTER_LEFT);
                    Label nl = new Label(item); nl.setMaxWidth(Double.MAX_VALUE); HBox.setHgrow(nl, Priority.ALWAYS);
                    nl.setStyle("-fx-text-fill: black; -fx-font-weight: bold;");
                    Button bk = new Button("🔑"); bk.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white; -fx-background-radius: 8;");
                    bk.setOnAction(event -> {
                        RSAChatParticipant p = nameToParticipant.get(item);
                        showKeyDetailsPopup(item, p.getPublicKey(), p.getPrivateKey());
                        event.consume();
                    });
                    hBox.getChildren().addAll(nl, bk); setGraphic(hBox);
                    setStyle(isSelected() ? "-fx-background-color: #bbdefb; -fx-background-radius: 10;" : "-fx-background-color: transparent;");
                }
            }
        });

        VBox leftPanel = new VBox(15, new VBox(10, new Label("Profil:"), cbViewer, btnShowMyKey), new Separator(), new Label("Chats:"), lvChatPartner);
        leftPanel.setPadding(new Insets(15)); leftPanel.setPrefWidth(250);
        leftPanel.setStyle("-fx-background-color: #f0f2f5; -fx-background-radius: 30; -fx-border-color: #dfe6e9; -fx-border-radius: 30;");

        //Das ist die Liste der ChatMessage für den jeweiligen Chat
        lvMessages = new ListView<>();
        lvMessages.setId("lvMessages");
        lvMessages.setStyle("-fx-background-color: #cfd8dc; -fx-control-inner-background: #cfd8dc; -fx-background-radius: 30; -fx-selection-bar: transparent; -fx-selection-bar-non-focused: transparent;");

        //Hier wird diese Liste konfiguriert
        lvMessages.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(RSAChatMessage msg, boolean empty) {
                super.updateItem(msg, empty);
                setStyle("-fx-background-color: transparent; -fx-text-fill: black;");
                if (empty || msg == null || currentViewer == null) { setGraphic(null); return; }

                RSAChatParticipant viewerPart = nameToParticipant.get(currentViewer);
                String dec = viewerPart.decryptMessage(msg.getMessageForReceiver(viewerPart.getUUID()), chat.getAlphabet());
                boolean sentByMe = viewerPart.getUUID().equals(msg.getSender());

                String status = "";
                try {
                    RSAChatParticipant s = nameToParticipant.get(uuidToName.get(msg.getSender()));
                    // Wir nutzen hier eine Hilfsmethode, um die Validität zu prüfen
                    status = isMessageValid(msg) ? " ✅" : " ❌";
                } catch (Exception e) { status = " ⚠️"; }

                Label li = new Label((sentByMe ? "Du" : uuidToName.getOrDefault(msg.getSender(), "Unbekannt")) + status);
                li.setStyle("-fx-font-size: 10px; -fx-text-fill: #636e72; -fx-font-weight: bold;");
                Label ld = new Label(dec); ld.setWrapText(true); ld.setStyle("-fx-font-size: 14px; -fx-text-fill: black;");

                VBox bubble = new VBox(2, li, ld, new Label("Details...") {{ setStyle("-fx-font-size: 8px; -fx-text-fill: #b2bec3;"); }});
                bubble.setPadding(new Insets(10, 15, 8, 15)); bubble.setMaxWidth(300);
                bubble.setStyle("-fx-background-radius: 20; -fx-cursor: hand; " + (sentByMe ? "-fx-background-color: #dcf8c6;" : "-fx-background-color: #ffffff;"));
                bubble.setOnMouseClicked(e -> showEncryptedPopup(msg));

                HBox al = new HBox(bubble); al.setPadding(new Insets(6, 12, 6, 12)); al.setAlignment(sentByMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
                setGraphic(al);
            }
        });

        //Hier ist das Eingabefeld für die Nachricht, die man verschicken möchte
        txtMessage = createTextFieldWithPrompt("Nachricht...");
        txtMessage.setId("txtMessage");
        //Und das ist der Button zum Versenden einer Nachricht
        btnSend = createButton("Senden", "#e67e22");
        btnSend.setId("btnSend");
        btnSend.setDisable(true);

        Runnable checkSendEnable = () -> btnSend.setDisable(currentReceiver == null || txtMessage.getText().trim().isEmpty());
        txtMessage.textProperty().addListener((o, v, n) -> checkSendEnable.run());

        HBox hboxMsg = new HBox(15, txtMessage, btnSend);
        hboxMsg.setAlignment(Pos.CENTER); HBox.setHgrow(txtMessage, Priority.ALWAYS);

        VBox centerArea = new VBox(15, lvMessages, hboxMsg); VBox.setVgrow(lvMessages, Priority.ALWAYS);
        BorderPane chatPane = new BorderPane(); chatPane.setLeft(leftPanel); chatPane.setCenter(centerArea);
        BorderPane.setMargin(centerArea, new Insets(0, 0, 0, 20)); VBox.setVgrow(chatPane, Priority.ALWAYS);

        getChildren().addAll(header, settingsArea, new Separator(), hboxParticipants, logContainer, chatPane);

        //Hier sind die ganzen EventHandler der Buttons und die Logik, die ausgeführt werden soll, wenn diese geklickt werden
        btnReset.setOnAction(e -> {
            RandomnessManager.resetCentralCounter(); chat = null; nameToParticipant.clear(); uuidToName.clear();
            cbViewer.getItems().clear(); lvChatPartner.getItems().clear(); lvMessages.getItems().clear();
            statusLog.clear(); txtSeed.clear(); txtParticipant.clear();
            btnShowMyKey.setDisable(true); btnAddParticipant.setDisable(true); btnSend.setDisable(true); btnCreateChat.setDisable(true);
            log("System wurde zurückgesetzt 🔄");
        });

        btnCreateChat.setOnAction(e -> {
            BigInteger seedVal = txtSeed.getText().isEmpty() ? BigInteger.valueOf(69) : new BigInteger(txtSeed.getText());
            chat = new RSAChat("utf16", seedVal, Integer.parseInt(txtBits.getText()), Integer.parseInt(txtRounds.getText()));
            log("RSA Chat erstellt."); btnAddParticipant.setDisable(false);
        });

        btnAddParticipant.setOnAction(e -> {
            String name = txtParticipant.getText().trim();
            if (name.isEmpty()) return;
            if (nameToParticipant.containsKey(name)) { log("❌ FEHLER: Teilnehmer '" + name + "' existiert bereits!"); return; }
            btnAddParticipant.setDisable(true);
            new Thread(() -> {
                RSAChatParticipant p = chat.addParticipant(name);
                Platform.runLater(() -> {
                    nameToParticipant.put(name, p); uuidToName.put(p.getUUID(), name);
                    cbViewer.getItems().add(name); log("👤 Teilnehmer '" + name + "' registriert.");
                    txtParticipant.clear(); btnAddParticipant.setDisable(false);
                });
            }).start();
        });

        cbViewer.setOnAction(e -> {
            currentViewer = cbViewer.getValue();
            btnShowMyKey.setDisable(currentViewer == null);
            updatePartnerList(); lvMessages.getItems().clear(); checkSendEnable.run();
        });

        btnShowMyKey.setOnAction(e -> {
            RSAChatParticipant p = nameToParticipant.get(currentViewer);
            showKeyDetailsPopup(currentViewer, p.getPublicKey(), p.getPrivateKey());
        });

        lvChatPartner.getSelectionModel().selectedItemProperty().addListener((o, oldV, newV) -> {
            currentReceiver = newV; checkSendEnable.run(); updateMessageView();
        });

        btnSend.setOnAction(e -> {
            String mt = txtMessage.getText(); if (mt.isEmpty()) return;
            btnSend.setDisable(true);
            new Thread(() -> {
                chat.sendMessage(nameToParticipant.get(currentViewer).getUUID(), mt, nameToParticipant.get(currentReceiver).getUUID());
                Platform.runLater(() -> { txtMessage.clear(); updateMessageView(); btnSend.setDisable(false); });
            }).start();
        });

        txtParticipant.textProperty().addListener((o, a, b) -> btnAddParticipant.setDisable(b.isEmpty() || chat == null));
    }

    //Popup, um die Keys anzuzeigen. Sowohl für Chatpartner, als auch für einen selber
    private void showKeyDetailsPopup(String name, RSAPublicKey pub, RSAPrivateKey priv) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Schlüssel-Details"); alert.setHeaderText("Schlüsselpaar für " + name);
        String base = "-fx-font-family: 'Consolas'; -fx-font-size: 13px; -fx-background-radius: 10;";
        String ps = base + "-fx-control-inner-background: #ffffff; -fx-border-color: #3498db; -fx-border-radius: 10; -fx-text-fill: black;";
        String rs = base + "-fx-control-inner-background: #fff5f5; -fx-border-color: #e74c3c; -fx-border-radius: 10; -fx-text-fill: black;";

        VBox content = new VBox(10,
                new Label("🌐 PUBLIC KEY (n, e)") {{ setStyle("-fx-font-weight: bold; -fx-text-fill: #2980b9;"); }},
                new Label("n:"), createArea(pub.getN().toString(), ps, 100),
                new Label("e:"), createArea(pub.getE().toString(), ps, 100),
                new Separator() {{ setPadding(new Insets(10, 0, 10, 0)); }},
                new Label("🔐 PRIVATE KEY (n, d)") {{ setStyle("-fx-font-weight: bold; -fx-text-fill: #c0392b;"); }},
                new Label("n:"), createArea(priv.getN().toString(), rs, 100),
                new Label("d:"), createArea(priv.getD().toString(), rs, 100)
        );
        content.setPadding(new Insets(15));
        ScrollPane sp = new ScrollPane(content); sp.setFitToWidth(true); sp.setPrefHeight(500);
        alert.getDialogPane().setContent(sp); alert.getDialogPane().setPrefWidth(650);
        alert.showAndWait();
    }

    private final HashMap<RSAChatMessage, String> manipulatedSignatures = new HashMap<>();

    //Hier wird mithilfe der RSASignature Klasse überprüft, ob die Signatur für die Nachricht korrekt ist oder nicht
    private boolean isMessageValid(RSAChatMessage msg) {
        try {
            RSAChatParticipant s = nameToParticipant.get(uuidToName.get(msg.getSender()));
            String originalData = msg.toString();

            if (manipulatedSignatures.containsKey(msg)) {
                BigInteger tamperedSig = new BigInteger(manipulatedSignatures.get(msg), 16);
                return main.krypto.RSASignature.verify(originalData, tamperedSig, s.getPublicKey());
            }

            BigInteger correctSig = main.krypto.RSASignature.sign(originalData, s.getPrivateKey());
            return main.krypto.RSASignature.verify(originalData, correctSig, s.getPublicKey());
        } catch (Exception e) {
            return false;
        }
    }

    //Das ist die Methode, die ausgeführt wird, wenn man auf eine MessageBubble klickt, um sich die Details anzeigen zu lassen
    private void showEncryptedPopup(RSAChatMessage msg) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION); // Confirmation für OK/Abbrechen
        alert.setTitle("Kryptographie-Details & Signatur-Manipulation");
        alert.setHeaderText("Hier kannst du die Signatur ändern, um die Verifizierung zu testen.");

        String enc = msg.getMessageForReceiver(nameToParticipant.get(currentViewer).getUUID());

        String currentSigHex;
        try {
            if (manipulatedSignatures.containsKey(msg)) {
                currentSigHex = manipulatedSignatures.get(msg);
            } else {
                RSAChatParticipant s = nameToParticipant.get(uuidToName.get(msg.getSender()));
                currentSigHex = main.krypto.RSASignature.sign(msg.toString(), s.getPrivateKey()).toString(16).toUpperCase();
            }
        } catch (Exception e) { currentSigHex = "0"; }

        String st = "-fx-font-family: 'Consolas'; -fx-background-radius: 15; -fx-control-inner-background: #ffffff; -fx-border-color: #bdc3c7; -fx-padding: 5; -fx-text-fill: black;";

        TextArea areaSig = new TextArea(currentSigHex);
        areaSig.setId("areaSigTamper");
        areaSig.setEditable(true);
        areaSig.setWrapText(true);
        areaSig.setPrefHeight(150);
        areaSig.setStyle(st + "-fx-text-fill: black;");
        VBox content = new VBox(10,
                new Label("Verschlüsselter Text:"),
                createArea(enc, st, 150),
                new Separator(),
                new Label("RSA-Signatur:"),
                areaSig
        );

        content.setPadding(new Insets(10));
        alert.getDialogPane().setContent(content);

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Speichere die (eventuell geänderte) Signatur
                manipulatedSignatures.put(msg, areaSig.getText().trim());
                lvMessages.refresh(); // UI aktualisieren, damit Icon neu berechnet wird
                log("Signatur für Nachricht von " + uuidToName.get(msg.getSender()) + " wurde angepasst.");
            }
        });
    }

    //Update Methoden für das Frontend des Chats/Chatpartner/Log
    private void log(String msg) {
        statusLog.appendText("[" + java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")) + "] " + msg + "\n");
    }

    private void updatePartnerList() {
        lvChatPartner.setItems(FXCollections.observableArrayList(nameToParticipant.keySet().stream().filter(n -> !n.equals(currentViewer)).collect(Collectors.toList())));
    }

    private void updateMessageView() {
        if (chat == null || currentViewer == null || currentReceiver == null) return;
        UUID vID = nameToParticipant.get(currentViewer).getUUID(), rID = nameToParticipant.get(currentReceiver).getUUID();
        List<RSAChatMessage> rel = chat.getAllMessages().stream().filter(m -> (m.getSender().equals(vID) && m.containsReceiver(rID)) || (m.getSender().equals(rID) && m.containsReceiver(vID))).collect(Collectors.toList());
        lvMessages.setItems(FXCollections.observableArrayList(rel));
        if(!rel.isEmpty()) lvMessages.scrollTo(rel.size()-1);
    }

    //Hilfsmethoden für die Erstellung gewisser UI-Elemente, um Code zu sparen
    private TextArea createArea(String text, String style, double h) {
        TextArea a = new TextArea(text); a.setEditable(false); a.setWrapText(true); a.setPrefHeight(h); a.setMinHeight(h); a.setStyle(style); return a;
    }

    private TextField createTextFieldWithPrompt(String p) {
        TextField t = new TextField();
        t.setPromptText(p);
        t.setPrefWidth(180);
        t.setAlignment(Pos.CENTER);
        t.setStyle("-fx-background-radius: 25; " +
                "-fx-border-radius: 25; " +
                "-fx-border-color: #bdc3c7; " +
                "-fx-padding: 10; " +
                "-fx-background-insets: 0; " +
                "-fx-text-fill: black; " +
                "-fx-background-color: white;");
        return t;
    }

    private VBox createVBox(String l, Control c) { return new VBox(5, new Label(l) {{ setStyle("-fx-font-weight: bold;"); }}, c); }

    private Button createButton(String t, String c) {
        Button b = new Button(t); b.setStyle("-fx-background-color: " + c + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 25; -fx-padding: 10 25; -fx-cursor: hand;");
        return b;
    }
}