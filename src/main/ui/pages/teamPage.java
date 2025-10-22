package main.ui.pages;

import javafx.geometry.Insets;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

public class teamPage extends VBox {

    public teamPage() {
        // 1. Layout-Einstellungen
        this.setPadding(new Insets(20));
        this.setSpacing(15);

        // 2. Das Image-Objekt laden (Annahme: Bild liegt im Ressourcen-Ordner)
        // **WICHTIG:** Nutze getClass().getResourceAsStream() für verpackte Anwendungen.
        // Gehe davon aus, dass der Ordner 'images' direkt unter 'resources' liegt.
        Image rafImage;
        Image oliImage = null;
        Image darkoImage = null;
        try {
            // Passt den Pfad an: Wenn das Bild im Order /resources/images liegt.
            rafImage = new Image(getClass().getResourceAsStream("/main/ui/images/SaturnMitarbeiter.png"));
            oliImage = new Image(getClass().getResourceAsStream("/main/ui/images/OliImage.png"));
            darkoImage = new Image(getClass().getResourceAsStream("/main/ui/images/darkoImage.png"));
        } catch (Exception e) {
            System.err.println("FEHLER: Bild konnte nicht geladen werden! Pfad prüfen.");
            e.printStackTrace();
            // Erstelle ein leeres Image, um Absturz zu verhindern
            rafImage = null;
        }

        // 3. Das ImageView-Objekt erstellen
        ImageView rafImageView = new ImageView( rafImage);
        ImageView oliImageView = new ImageView(oliImage);
        ImageView darkoImageView = new ImageView(darkoImage);

        // Optional: Größe anpassen (damit das Bild nicht zu groß wird)
        rafImageView.setFitWidth(400);
        rafImageView.setFitHeight(400);
        rafImageView.setPreserveRatio(true);

        oliImageView.setFitWidth(400);
        oliImageView.setFitHeight(400);
        oliImageView.setPreserveRatio(true);

        darkoImageView.setFitWidth(400);
        darkoImageView.setFitHeight(400);
        darkoImageView.setPreserveRatio(true);

        // 4. Weitere Elemente (z.B. ein Titel)
        Label titleLabel = new Label("Unser Team");
        titleLabel.setFont(new Font(24));

        Label rafLabel = new Label("Rafael Ulmer - Position: Frontend-Experte");
        rafLabel.setFont(new Font(14));
        rafLabel.setTextAlignment(TextAlignment.CENTER);
        VBox vboxRaf = new VBox();
        vboxRaf.getChildren().addAll(rafImageView, rafLabel);

        Label oliLabel = new Label("Oliver Knöbl - Position : Kryptographie-Experte");
        oliLabel.setFont(new Font(14));
        oliLabel.setTextAlignment(TextAlignment.CENTER);
        VBox vboxOli = new VBox();
        vboxOli.getChildren().addAll(oliImageView, oliLabel);

        Label darkoLabel = new Label("Darko Marjanovic - Position : Kryptographie-Experte");
        darkoLabel.setFont(new Font(14));
        darkoLabel.setTextAlignment(TextAlignment.CENTER);
        VBox vboxDarko = new VBox();
        vboxDarko.getChildren().addAll(darkoImageView, darkoLabel);

        HBox hboxTeam = new HBox();
        hboxTeam.setSpacing(20.0);
        hboxTeam.getChildren().addAll(vboxRaf,vboxOli,vboxDarko);

        // 5. Komponenten zur VBox hinzufügen
        this.getChildren().addAll(
                titleLabel,
                hboxTeam
        );
    }
}

