package main.ui.pages;

import main.krypto.caesar;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class caesarPage extends VBox {
    //Hier werden die Komponenenten des Frontends erstellt
    private final TextArea txt1 = new TextArea();
    private final TextArea txt2 = new TextArea();
    private final TextField txt3 = new TextField();
    private final Button encryptBtn = new Button("Verschlüsseln");
    private final Button decryptBtn = new Button("Entschlüsseln");
    private final HBox buttonBox = new HBox();
    private final Label placeHolder1 = new Label();

    public caesarPage() {
        this.setSpacing(10);
        this.setPadding(new Insets(20));
        this.setMaxWidth(500);

        setStyle("-fx-background-color: #ecf0f1;");

        txt1.setPrefWidth(500);
        txt1.setPrefHeight(100.0);
        txt2.setPrefWidth(500);
        txt2.setPrefHeight(100.0);
        txt3.setPrefWidth(50.0);
        txt3.setPrefHeight(50.0);

        placeHolder1.setPrefWidth(50);

        decryptBtn.setOnAction(e->{
            txt1.clear();
            txt1.setText(caesar.decrypt(txt2.getText(), Integer.parseInt(txt3.getText())));
        });

        encryptBtn.setOnAction(e->{
            txt2.clear();
            txt2.setText(caesar.encrypt(txt1.getText(), Integer.parseInt(txt3.getText())));
        });

        buttonBox.getChildren().addAll(encryptBtn, placeHolder1, decryptBtn);

        this.getChildren().addAll(
                new Label("Klartext"),
                txt1,
                new Label("Geheimtext"),
                txt2,
                new Label("Schlüssel"),
                txt3,
                buttonBox
        );
    }
}

