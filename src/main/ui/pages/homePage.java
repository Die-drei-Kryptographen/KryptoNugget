package main.ui.pages;

import javafx.scene.layout.VBox;
import javafx.scene.control.Button;

public class homePage extends VBox {

    public homePage() {
        setSpacing(10);
        setStyle("-fx-background-color: #ecf0f1;");

        Button b1 = new Button("Home Button 1");
        Button b2 = new Button("Home Button 2");

        getChildren().addAll(b1, b2);
    }
}

