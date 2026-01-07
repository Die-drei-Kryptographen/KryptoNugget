package main.ui.pages;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.control.Label;
import java.util.ArrayList;
import java.util.List;

//Das ist die Page für das Team, eigentlich irrelevant für das Projekt. Einfach ein kleines Nice to have.
public class teamPage extends VBox {

    private static final int IMAGE_SIZE = 150;

    public teamPage() {
        this.getStyleClass().add("page-container");
        this.setAlignment(Pos.TOP_CENTER);
        this.setSpacing(40);
        this.setPadding(new Insets(40));

        Label titleLabel = new Label("Unser KryptoNugget-Team");
        titleLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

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

        FlowPane flowPane = new FlowPane();
        flowPane.setHgap(40);
        flowPane.setVgap(40);
        flowPane.setAlignment(Pos.CENTER);
        flowPane.getChildren().addAll(cards);
        flowPane.prefWidthProperty().bind(this.widthProperty());

        this.getChildren().addAll(titleLabel, flowPane);
    }

    private VBox createMemberCard(String name, String position, String imagePath) {
        Image image;
        try {
            image = new Image(getClass().getResourceAsStream(imagePath));
            if (image.isError()) throw new Exception("Bild konnte nicht geladen werden");
        } catch (Exception e) {
            System.err.println("FEHLER beim Laden von Bild: " + imagePath);
            image = new Image(getClass().getResourceAsStream("/main/ui/images/placeholder.png"));
        }

        StackPane imageWrapper = new StackPane();
        imageWrapper.setPrefSize(IMAGE_SIZE, IMAGE_SIZE);
        imageWrapper.setMaxSize(IMAGE_SIZE, IMAGE_SIZE);
        imageWrapper.setStyle("-fx-background-radius: " + IMAGE_SIZE / 2.0 + "; "
                + "-fx-background-color: #ecf0f1; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 10,0,0,4);");

        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(IMAGE_SIZE);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);

        imageWrapper.getChildren().add(imageView);

        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        Label positionLabel = new Label(position);
        positionLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #34495e;");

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