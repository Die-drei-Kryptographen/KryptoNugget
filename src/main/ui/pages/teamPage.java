package main.ui.pages;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.control.Label;
import javafx.scene.shape.Circle;

public class teamPage extends VBox {

    private static final int IMAGE_SIZE = 200; // Einheitliche Bildgröße

    public teamPage() {
        // 1. Layout-Einstellungen
        this.getStyleClass().add("page-container");
        this.setAlignment(Pos.CENTER); // Inhalt zentrieren
        this.setSpacing(40);

        // 2. Titel
        Label titleLabel = new Label("Unser KryptoNugget-Team");
        titleLabel.getStyleClass().add("page-title");

        // 3. Team-Mitglieder erstellen

        // **WICHTIG:** Bildpfade müssen relativ zur Klasse oder zum Classpath sein.
        // Falls die Bilder im Ordner `main/ui/images` liegen:
        VBox rafCard = createMemberCard(
                "Rafael Ulmer",
                "Frontend-Experte & UI/UX-Designer",
                "/main/ui/images/SaturnMitarbeiter.png"
        );

        VBox oliCard = createMemberCard(
                "Oliver Knöbl",
                "Kryptographie-Experte & Backendentwicklung",
                "/main/ui/images/OliImage.png"
        );

        VBox darkoCard = createMemberCard(
                "Darko Marjanovic",
                "Kryptographie-Experte & Mathematische Modelle",
                "/main/ui/images/darkoImage.png"
        );

        // 4. Team-HBox
        HBox hboxTeam = new HBox(40); // Größerer Abstand zwischen den Karten
        hboxTeam.setAlignment(Pos.CENTER);
        hboxTeam.getChildren().addAll(rafCard, oliCard, darkoCard);

        // 5. Komponenten zur VBox hinzufügen
        this.getChildren().addAll(
                titleLabel,
                hboxTeam
        );
    }

    /**
     * Erstellt eine moderne VBox (Karte) für ein Teammitglied.
     */
    private VBox createMemberCard(String name, String position, String imagePath) {
        // Bild laden
        Image image = null;
        try {
            image = new Image(getClass().getResourceAsStream(imagePath));
        } catch (Exception e) {
            System.err.println("FEHLER beim Laden von Bild: " + imagePath);
            // Nutze ein Platzhalter-Bild, falls das Laden fehlschlägt
            image = new Image(getClass().getResourceAsStream("/main/ui/images/placeholder.png"));
        }

        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(IMAGE_SIZE);
        imageView.setFitHeight(IMAGE_SIZE);

        // WICHTIG: Das Bild zuschneiden und als Kreis darstellen (mit einem Clip)
        Circle clip = new Circle(IMAGE_SIZE / 2, IMAGE_SIZE / 2, IMAGE_SIZE / 2);
        imageView.setClip(clip);

        // Container für das Bild (um Schatten hinzuzufügen)
        StackPane imageWrapper = new StackPane(imageView);
        imageWrapper.setPrefSize(IMAGE_SIZE, IMAGE_SIZE);
        imageWrapper.getStyleClass().add("member-image-wrapper");


        // Name und Position
        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("member-name");

        Label positionLabel = new Label(position);
        positionLabel.getStyleClass().add("member-position");

        // Karten-Container
        VBox card = new VBox(10); // Abstand 10 zwischen Elementen
        card.getChildren().addAll(imageWrapper, nameLabel, positionLabel);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("member-card");

        return card;
    }
}