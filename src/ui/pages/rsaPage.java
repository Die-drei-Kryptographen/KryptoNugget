package ui.pages;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class rsaPage extends VBox {

    public rsaPage() {
        setSpacing(10);
        setStyle("-fx-background-color: #ecf0f1;");

        TextField txt1 = new TextField();
        txt1.setPrefWidth(100.0);
        txt1.setPrefHeight(50.0);
        TextField txt2 = new TextField();
        txt2.setPrefWidth(100.0);
        txt2.setPrefHeight(50.0);
        getChildren().addAll(txt1, txt2);
    }
}

