package main.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import main.ui.pages.*;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.scene.image.Image;

public class kryptoNuggetFrontend extends Application {

    private VBox sidebar;
    private BorderPane root;
    private StackPane mainContent;

    @Override
    public void start(Stage primaryStage) {

        Image icon = new Image(getClass().getResourceAsStream("/main/ui/images/kryptoIcon.png"));
        primaryStage.getIcons().add(icon);

        // --- Root Layout ---
        root = new BorderPane();
        root.getStyleClass().add("root-pane"); // CSS für Hintergrund etc.

        // --- Sidebar ---
        sidebar = new VBox();
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPadding(new Insets(20, 10, 10, 10));
        sidebar.setSpacing(10);

        // --- ToggleGroup für Navigation ---
        ToggleGroup navGroup = new ToggleGroup();

        ToggleButton rsaSidebarBtn = new ToggleButton("RSA-Zahlenmodus");
        rsaSidebarBtn.setId("navRSA");
        ToggleButton rsaChatSidebarBtn = new ToggleButton("RSA-Chat");
        rsaChatSidebarBtn.setId("navChat");
        ToggleButton gghSidebarBtn = new ToggleButton("GGH-Verschlüsselung");
        gghSidebarBtn.setId("navGGH");
        ToggleButton caesarSidebarBtn = new ToggleButton("Caesar-Verschlüsselung");
        caesarSidebarBtn.setId("navCaesar");
        ToggleButton freqAnalysisSidebarBtn = new ToggleButton("Häufigkeitsanalyse");
        freqAnalysisSidebarBtn.setId("navFreqAnalysis");
        ToggleButton millerRabinSidebarBtn = new ToggleButton("Miller-Rabin Test");
        millerRabinSidebarBtn.setId("navMillerRabin");
        ToggleButton fastExponentationSidebarBtn = new ToggleButton("Schnelle Potenzierung");
        fastExponentationSidebarBtn.setId("navFastExponentation");
        ToggleButton randomPrimeGeneratorSidebarBtn = new ToggleButton("Primzahlen generieren");
        randomPrimeGeneratorSidebarBtn.setId("navPrime");
        ToggleButton teamSidebarBtn = new ToggleButton("Team");
        teamSidebarBtn.setId("navTeam");

        ToggleButton[] navButtons = {rsaSidebarBtn, rsaChatSidebarBtn, gghSidebarBtn, caesarSidebarBtn, freqAnalysisSidebarBtn, millerRabinSidebarBtn, fastExponentationSidebarBtn, randomPrimeGeneratorSidebarBtn, teamSidebarBtn};
        for (ToggleButton btn : navButtons) {
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setToggleGroup(navGroup);
            btn.getStyleClass().add("sidebar-nav-button");
        }

        rsaSidebarBtn.setSelected(true);
        sidebar.getChildren().addAll(navButtons);
        root.setLeft(sidebar);

        // --- Main Content ---
        mainContent = new StackPane();
        mainContent.getStyleClass().add("main-content-pane");

        // --- Dashboard: Willkommenstext + Icon ---
        VBox dashboard = new VBox(20);
        dashboard.setAlignment(Pos.CENTER);

        // Icon
        ImageView appIcon = new ImageView(new Image(getClass().getResourceAsStream("/main/ui/images/kryptoIcon.png")));
        appIcon.setFitWidth(128);
        appIcon.setFitHeight(128);

        // Überschrift
        Label welcomeLabel = new Label("Willkommen bei KryptoNugget");
        welcomeLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        dashboard.getChildren().addAll(appIcon, welcomeLabel);

        mainContent.getChildren().add(dashboard);
        root.setCenter(mainContent);

        // --- Button Aktionen ---
        rsaSidebarBtn.setOnAction(e -> mainContent.getChildren().setAll(new rsaNumberPage()));
        rsaChatSidebarBtn.setOnAction(e -> mainContent.getChildren().setAll(new rsaChatPage()));
        gghSidebarBtn.setOnAction(e -> mainContent.getChildren().setAll(new gghPage()));
        caesarSidebarBtn.setOnAction(e -> mainContent.getChildren().setAll(new caesarPage()));
        freqAnalysisSidebarBtn.setOnAction(e -> mainContent.getChildren().setAll(new freqAnalysisPage()));
        millerRabinSidebarBtn.setOnAction(e -> mainContent.getChildren().setAll(new millerRabinPage()));
        fastExponentationSidebarBtn.setOnAction(e -> mainContent.getChildren().setAll(new fastExponentiationPage()));
        randomPrimeGeneratorSidebarBtn.setOnAction(e -> mainContent.getChildren().setAll(new randomPrimeGeneratorPage()));
        teamSidebarBtn.setOnAction(e -> mainContent.getChildren().setAll(new teamPage()));

        // --- Scene & Stage ---
        Scene scene = new Scene(root, 1000, 700);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        // Icon für Taskleiste + Titelleiste
        primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/main/ui/images/kryptoIcon.png")));

        primaryStage.setTitle("KryptoNugget");
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}