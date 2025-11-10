package main.ui.pages;

import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.control.Label;
import javafx.scene.shape.Circle;

import java.util.ArrayList;
import java.util.List;

public class teamPage extends VBox {

    private static final int IMAGE_SIZE = 150;

    public teamPage() {
        this.getStyleClass().add("page-container");
        this.setAlignment(Pos.TOP_CENTER);
        this.setSpacing(40);
        this.setPadding(new Insets(40));

        // --- Titel ---
        Label titleLabel = new Label("Unser KryptoNugget-Team");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        // --- Teamkarten erstellen ---
        VBox rafCard = createMemberCard("Rafael Ulmer", "Frontend-Experte & UI/UX-Designer",
                "/main/ui/images/SaturnMitarbeiter.png");
        VBox oliCard = createMemberCard("Oliver Knöbl", "Kryptographie-Experte & Backend-Entwicklung",
                "/main/ui/images/OliImage.png");
        VBox darkoCard = createMemberCard("Darko Marjanovic", "Kryptographie-Experte & Mathematische Modelle",
                "/main/ui/images/darkoImage.png");

        List<VBox> cards = new ArrayList<>();
        cards.add(rafCard);
        cards.add(oliCard);
        cards.add(darkoCard);

        // --- Responsive FlowPane ---
        FlowPane flowPane = new FlowPane();
        flowPane.setHgap(40);
        flowPane.setVgap(40);
        flowPane.setAlignment(Pos.CENTER);
        flowPane.getChildren().addAll(cards);
        flowPane.prefWidthProperty().bind(this.widthProperty());

        this.getChildren().addAll(titleLabel, flowPane);
    }

    private VBox createMemberCard(String name, String position, String imagePath) {
        // Bild laden
        Image image;
        try {
            image = new Image(getClass().getResourceAsStream(imagePath));
            if (image.isError()) throw new Exception("Bild konnte nicht geladen werden");
        } catch (Exception e) {
            System.err.println("FEHLER beim Laden von Bild: " + imagePath);
            image = new Image(getClass().getResourceAsStream("/main/ui/images/placeholder.png"));
        }

        // StackPane als runder Hintergrund (kreisförmig)
        StackPane imageWrapper = new StackPane();
        imageWrapper.setPrefSize(IMAGE_SIZE, IMAGE_SIZE);
        imageWrapper.setMaxSize(IMAGE_SIZE, IMAGE_SIZE);
        imageWrapper.setStyle("-fx-background-radius: " + IMAGE_SIZE / 2.0 + "; "
                + "-fx-background-color: #ecf0f1; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 10,0,0,4);");

        // ImageView proportional skalieren
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(IMAGE_SIZE);
        imageView.setPreserveRatio(true); // Höhe wird automatisch angepasst
        imageView.setSmooth(true);

        // Bild zentrieren
        imageWrapper.getChildren().add(imageView);

        // Name & Position
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        Label positionLabel = new Label(position);
        positionLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #34495e;");

        // Karten-Container
        VBox card = new VBox(10);
        card.getChildren().addAll(imageWrapper, nameLabel, positionLabel);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: #ecf0f1; "
                + "-fx-background-radius: 15; "
                + "-fx-border-radius: 15; "
                + "-fx-border-color: #bdc3c7; "
                + "-fx-border-width: 1;");

        return card;
    }
}