package main.ui.pages;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import main.chat.RSAChat;
import main.chat.RSAChatMessage;
import main.krypto.StandardAlphabets;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class rsaChatPage extends VBox {

    private RSAChat chat;

    // Speichert den aktuell "angemeldeten" Benutzer
    private String currentViewer;
    // Speichert den aktuell ausgewählten Chatpartner (Empfänger)
    private String currentReceiver;

    // Steuerelemente, die wir global benötigen
    private ListView<String> lvChatPartner;
    private ListView<RSAChatMessage> lvMessages;
    private TextField txtMessage;
    private Button btnSend;
    private ComboBox<String> cbViewer; // Neu: Auswahl des angemeldeten Benutzers

    public rsaChatPage() {

        StandardAlphabets.addStandardAlphabets();

        setSpacing(30);
        setAlignment(Pos.TOP_CENTER);
        setStyle("-fx-background-color: #eceff1; -fx-padding: 20;");

        //--------------------------------------------------
        // 1) Chat-Einstellungen (wie bisher)
        //--------------------------------------------------

        TextField txtAlphabet = createTextField("Alphabet eingeben");
        TextField txtSeed = createTextField("Seed eingeben");
        TextField txtBits = createTextField("z. B. 1024 oder 2048");
        TextField txtRounds = createTextField("z. B. 20");

        HBox hboxInputs1 = new HBox(40,
                createVBox("Alphabet", txtAlphabet),
                createVBox("Seed", txtSeed),
                createVBox("Bits", txtBits),
                createVBox("Runden", txtRounds)
        );
        hboxInputs1.setAlignment(Pos.CENTER);

        Button btnCreateChat = createButton("Chat erstellen", "#3498db");
        btnCreateChat.setDisable(true);

        //--------------------------------------------------
        // 2) Teilnehmer hinzufügen
        //--------------------------------------------------

        TextField txtParticipant = createTextField("Teilnehmername");
        Button btnAddParticipant = createButton("Teilnehmer hinzufügen", "#2ecc71");
        btnAddParticipant.setDisable(true);

        HBox hboxParticipants = new HBox(40, createVBox("Neuer Teilnehmer", txtParticipant), btnAddParticipant);
        hboxParticipants.setAlignment(Pos.CENTER);

        //--------------------------------------------------
        // 3) WhatsApp-Stil: Links (Viewer-Auswahl und Chatpartner-Liste)
        //--------------------------------------------------

        cbViewer = new ComboBox<>();
        cbViewer.setPromptText("Aktiver Benutzer (Viewer)");
        cbViewer.setPrefWidth(230);


        lvChatPartner = new ListView<>();
        lvChatPartner.setPrefHeight(300);

        // --- GEÄNDERT: Neue CellFactory für die Nachrichten-Vorschau ---
        lvChatPartner.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(String partnerName, boolean empty) {
                super.updateItem(partnerName, empty);

                String viewer = currentViewer;
                if (empty || partnerName == null || viewer == null || chat == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                // 1. Letzte Nachricht abrufen
                String previewText = getLastMessagePreview(viewer, partnerName);
                if (previewText == null) {
                    previewText = "Keine Nachrichten";
                }

                // 2. UI-Elemente erstellen (Name und Vorschau)
                Label nameLabel = new Label(partnerName);
                nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");

                Label previewLabel = new Label(previewText);
                previewLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: gray;");

                // Sorgen Sie für Ellipsis bei langen Texten und setzen Sie die Breite (muss eventuell angepasst werden)
                previewLabel.setMaxWidth(200);
                previewLabel.setEllipsisString("...");
                previewLabel.setWrapText(true);


                VBox cellContent = new VBox(2, nameLabel, previewLabel);
                cellContent.setPadding(new Insets(5, 10, 5, 10));

                setGraphic(cellContent);
                setText(null);

                // Stil für die Trennlinie
                setStyle("-fx-border-color: #f0f0f0; -fx-border-width: 0 0 1 0;");
            }
        });
        // --- ENDE GEÄNDERT ---


        VBox leftPanel = new VBox(10,
                createVBox("Angemeldet als:", cbViewer),
                new Separator(),
                new Label("Deine Chats:"),
                lvChatPartner
        );
        leftPanel.setPrefWidth(250);
        leftPanel.setPadding(new Insets(10));
        leftPanel.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cfd8dc; -fx-border-width: 0 1 0 0;");
        VBox.setVgrow(lvChatPartner, Priority.ALWAYS); // Liste soll wachsen

        //--------------------------------------------------
        // 4) WhatsApp-Stil: Nachrichtenbereich (Mitte)
        //--------------------------------------------------

        lvMessages = new ListView<>();
        lvMessages.setStyle("-fx-background-color: #e5ddd5;");

        lvMessages.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(RSAChatMessage msg, boolean empty) {
                super.updateItem(msg, empty);

                // Verwende den globalen Viewer
                String viewer = currentViewer;
                if (empty || msg == null || viewer == null || chat == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }

                // --- KORREKTUR: Der doppelte Relevanzfilter wird entfernt! ---
                // Die Liste (lvMessages.getItems()) wurde bereits in updateMessageView() gefiltert.
                // Es muss nur noch die Entschlüsselbarkeit geprüft werden.

                // Wichtig: Wir verwenden den Viewer, um die Nachricht zu entschlüsseln!
                String encrypted = msg.getMessageForReceiver(viewer);

                // Wenn der Viewer die Nachricht nicht entschlüsseln kann (obwohl sie in der gefilterten Liste ist),
                // muss sie trotzdem ausgeblendet werden.
                if (encrypted == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                // --- ENDE KORREKTUR ---

                String decrypted = chat.decryptMessage(viewer, encrypted);

                boolean sentByViewer = viewer.equals(msg.getSender());

                // Nachricht als WhatsApp-Bubble formatieren
                VBox bubble = new VBox(
                        new Label("Verschlüsselt:\n" + encrypted),
                        new Label("Entschlüsselt:\n" + decrypted)
                );

                bubble.setPadding(new Insets(10));
                bubble.setSpacing(5);
                bubble.setMaxWidth(400); // Etwas breiter
                bubble.setStyle(
                        "-fx-background-radius: 15;" +
                                "-fx-border-radius: 15;" +
                                "-fx-font-size: 14px;" +
                                (sentByViewer
                                        ? "-fx-background-color: #dcf8c6;" // Grün für eigene Nachrichten
                                        : "-fx-background-color: #ffffff;" // Weiß für empfangene Nachrichten
                                )
                );

                HBox wrapper = new HBox(bubble);
                wrapper.setPadding(new Insets(5, 10, 5, 10));
                wrapper.setAlignment(sentByViewer ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

                setGraphic(wrapper);
                setText(null);
            }
        });

        //--------------------------------------------------
        // 5) Rechts: Nachricht senden
        //--------------------------------------------------

        txtMessage = createTextField("Nachricht eingeben");
        HBox.setHgrow(txtMessage, Priority.ALWAYS); // Textfeld soll wachsen

        btnSend = createButton("Senden", "#e67e22");
        btnSend.setDisable(true); // Deaktiviert, bis Chatpartner gewählt ist

        HBox hboxMessage = new HBox(20, txtMessage, btnSend);
        hboxMessage.setAlignment(Pos.CENTER);
        hboxMessage.setPadding(new Insets(10, 10, 0, 10));

        //--------------------------------------------------
        // 6) Rechts-Unten: Status-Log
        //--------------------------------------------------

        TextArea statusLog = new TextArea();
        statusLog.setEditable(false);
        statusLog.setPrefHeight(100);
        statusLog.setPrefWidth(300); // Definiert die Breite der Log-Spalte

        VBox rightLog = new VBox(10, new Label("Status Log:"), statusLog);
        rightLog.setPadding(new Insets(10));
        rightLog.setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #cfd8dc; -fx-border-width: 0 0 0 1;");

        //--------------------------------------------------
        // 7) Layout: WhatsApp-Middleware
        //--------------------------------------------------

        VBox centerArea = new VBox(0, lvMessages, hboxMessage);
        VBox.setVgrow(lvMessages, Priority.ALWAYS);

        BorderPane chatPane = new BorderPane();
        chatPane.setLeft(leftPanel);
        chatPane.setCenter(centerArea);
        chatPane.setRight(rightLog); // Log auf der rechten Seite
        VBox.setVgrow(chatPane, Priority.ALWAYS);

        //--------------------------------------------------
        // Root-Layout beibehalten
        //--------------------------------------------------

        getChildren().addAll(
                hboxInputs1,
                btnCreateChat,
                hboxParticipants,
                chatPane
        );
        VBox.setVgrow(chatPane, Priority.ALWAYS); // BorderPane soll wachsen

        //--------------------------------------------------
        // Listener und Aktionen
        //--------------------------------------------------

        txtAlphabet.textProperty().addListener((o, a, b) -> updateCreateChatButton(txtAlphabet, txtSeed, txtBits, txtRounds, btnCreateChat));
        txtSeed.textProperty().addListener((o, a, b) -> updateCreateChatButton(txtAlphabet, txtSeed, txtBits, txtRounds, btnCreateChat));
        txtBits.textProperty().addListener((o, a, b) -> updateCreateChatButton(txtAlphabet, txtSeed, txtBits, txtRounds, btnCreateChat));
        txtRounds.textProperty().addListener((o, a, b) -> updateCreateChatButton(txtAlphabet, txtSeed, txtBits, txtRounds, btnCreateChat));

        txtParticipant.textProperty().addListener((o, a, b) -> btnAddParticipant.setDisable(b.isEmpty()));
        txtMessage.textProperty().addListener((o, a, b) -> updateSendButton(btnSend));

        List<String> participants = new ArrayList<>();

        btnCreateChat.setOnAction(e -> {
            chat = new RSAChat(
                    txtAlphabet.getText(),
                    new BigInteger(txtSeed.getText()),
                    Integer.parseInt(txtBits.getText()),
                    Integer.parseInt(txtRounds.getText())
            );
            statusLog.appendText("Chat erstellt.\n");
        });

        btnAddParticipant.setOnAction(e -> {
            String name = txtParticipant.getText().trim();
            if (!name.isEmpty() && chat.getParticipant(name) == null) {
                chat.addParticipant(name);

                participants.add(name);

                // Aktualisiere alle Listen mit Teilnehmern
                cbViewer.setItems(FXCollections.observableArrayList(participants));

                statusLog.appendText("Teilnehmer hinzugefügt: " + name + "\n");
                txtParticipant.clear();
            }
        });

        // 1. Viewer-Auswahl (Wer ist angemeldet?)
        cbViewer.valueProperty().addListener((obs, oldViewer, newViewer) -> {
            currentViewer = newViewer;
            if (newViewer != null) {
                // Filtere alle anderen Teilnehmer, die nicht der Viewer selbst sind
                List<String> chatPartners = participants.stream()
                        .filter(p -> !p.equals(newViewer))
                        .collect(Collectors.toList());

                lvChatPartner.setItems(FXCollections.observableArrayList(chatPartners));

                // WICHTIG: Die Chatpartner-Liste muss beim Viewer-Wechsel neu gezeichnet werden,
                // damit die Vorschauen aktualisiert werden.
                lvChatPartner.refresh();

                // Setze den Chat-Status zurück, wenn der Viewer wechselt
                lvMessages.getItems().clear();
                currentReceiver = null;
                updateSendButton(btnSend);

                statusLog.appendText("Viewer gewechselt zu: " + newViewer + "\n");
            }
        });

        // 2. Chatpartner-Auswahl (Auf welchen Chat klicke ich?)
        lvChatPartner.getSelectionModel().selectedItemProperty().addListener((obs, oldReceiver, newReceiver) -> {
            currentReceiver = newReceiver;
            if (newReceiver != null && currentViewer != null && chat != null) {
                updateSendButton(btnSend);
                txtMessage.setDisable(false);

                updateMessageView();
                statusLog.appendText("Chat ausgewählt: " + currentViewer + " <-> " + newReceiver + "\n");
            } else {
                btnSend.setDisable(true);
                txtMessage.setDisable(true);
            }
        });

        // 3. Sende-Aktion
        btnSend.setOnAction(e -> {
            String sender = currentViewer;
            String receiver = currentReceiver;
            String msg = txtMessage.getText().trim();

            if (sender != null && receiver != null && !msg.isEmpty()) {
                chat.sendMessage(sender, msg, receiver);

                txtMessage.clear();
                updateMessageView(); // Aktualisiere die Nachrichtenansicht

                // WICHTIG: Aktualisiere die Chatpartner-Liste, um die neue Vorschau anzuzeigen!
                lvChatPartner.refresh();
            }
        });

        // Initialisiere: Deaktiviere das Senden, bis Viewer und Receiver gewählt sind
        txtMessage.setDisable(true);
    }

    // ----------------------------------------------
    // Hilfsfunktionen
    // ----------------------------------------------

    /**
     * Sucht die letzte lesbare Nachricht zwischen zwei Teilnehmern und gibt eine kurze Vorschau zurück.
     */
    private String getLastMessagePreview(String viewer, String partner) {
        if (chat == null || viewer == null || partner == null) return null;

        List<RSAChatMessage> allMessages = chat.getAllMessages();

        // Starte von der neuesten Nachricht
        for (int i = allMessages.size() - 1; i >= 0; i--) {
            RSAChatMessage msg = allMessages.get(i);
            String sender = msg.getSender();

            // Prüfe auf Relevanz: (Viewer -> Partner) ODER (Partner -> Viewer)
            boolean isRelevant = (sender.equals(viewer) && msg.containsReceiver(partner)) ||
                    (sender.equals(partner) && msg.containsReceiver(viewer));

            if (isRelevant) {
                // Wenn die Nachricht relevant ist, entschlüssele sie aus Sicht des Viewers
                String encrypted = msg.getMessageForReceiver(viewer);
                if (encrypted != null) {
                    // Entschlüsseln und den Text als Vorschau zurückgeben
                    String decrypted = chat.decryptMessage(viewer, encrypted);

                    // Füge "Du: " hinzu, wenn es die eigene Nachricht ist
                    String prefix = sender.equals(viewer) ? "Du: " : "";

                    // Begrenze die Länge für die Vorschau
                    int maxLength = 30;
                    if (decrypted.length() > maxLength) {
                        return prefix + decrypted.substring(0, maxLength) + "...";
                    } else {
                        return prefix + decrypted;
                    }
                }
            }
        }
        return null; // Keine relevanten Nachrichten gefunden
    }

    /**
     * Aktualisiert die ListView der Nachrichten basierend auf dem aktuellen Viewer und Receiver.
     */
    private void updateMessageView() {
        if (chat != null && currentViewer != null && currentReceiver != null) {
            // Hole alle Nachrichten, die im gesamten Chat gesendet wurden
            List<RSAChatMessage> allMessages = chat.getAllMessages();

            // Filtere die Nachrichten:
            List<RSAChatMessage> relevantMessages = allMessages.stream()
                    .filter(msg -> {
                        String sender = msg.getSender();

                        // Fall A: Viewer sendet an Receiver
                        boolean isViewerToReceiver = sender.equals(currentViewer) && msg.containsReceiver(currentReceiver);

                        // Fall B: Receiver sendet an Viewer
                        boolean isReceiverToViewer = sender.equals(currentReceiver) && msg.containsReceiver(currentViewer);

                        return isViewerToReceiver || isReceiverToViewer;
                    })
                    .collect(Collectors.toList());

            lvMessages.setItems(FXCollections.observableArrayList(relevantMessages));
            lvMessages.scrollTo(relevantMessages.size() - 1); // Scrolle zur neuesten Nachricht
            lvMessages.refresh();
        }
    }


    private TextField createTextField(String prompt) {
        TextField t = new TextField();
        t.setPromptText(prompt);
        t.setPrefWidth(200);
        t.setStyle("""
                -fx-font-size: 14px;
                -fx-background-radius: 10;
                -fx-border-radius: 10;
                -fx-padding: 6;
                """);
        return t;
    }

    private VBox createVBox(String label, Control c) {
        Label l = new Label(label);
        VBox v = new VBox(5, l, c);
        v.setAlignment(Pos.CENTER);
        return v;
    }

    private Button createButton(String text, String color) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 10;");
        return b;
    }

    private void updateCreateChatButton(TextField a, TextField b, TextField c, TextField d, Button btn) {
        btn.setDisable(a.getText().isEmpty() || b.getText().isEmpty() || c.getText().isEmpty() || d.getText().isEmpty());
    }

    /**
     * Aktiviert den Sende-Button nur, wenn ein Viewer, ein Receiver und eine Nachricht vorhanden sind.
     */
    private void updateSendButton(Button btn) {
        boolean canSend = currentViewer != null &&
                currentReceiver != null &&
                txtMessage != null &&
                !txtMessage.getText().trim().isEmpty();
        btn.setDisable(!canSend);
    }
}