package main.ui;

import main.ui.pages.*;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class kryptoNuggetFrontend extends Application {

    private VBox sidebar;
    private BorderPane root;
    private StackPane mainContent;

    @Override
    public void start(Stage primaryStage) {
        // Root Layout
        root = new BorderPane();
        root.getStyleClass().add("root-pane"); // CSS-Klasse für das gesamte Fenster

        // Sidebar
        sidebar = new VBox();
        sidebar.getStyleClass().add("sidebar"); // CSS-Klasse für die Sidebar
        sidebar.setPadding(new Insets(20, 10, 10, 10)); // Mehr Padding oben
        sidebar.setSpacing(10);

        // ToggleGroup für die Navigation, damit nur ein Button aktiv ist
        ToggleGroup navGroup = new ToggleGroup();

        // Buttons in Sidebar
        ToggleButton homeBtn = new ToggleButton("Home");
        ToggleButton rsaSidebarBtn = new ToggleButton("RSA-Verschlüsselung");
        ToggleButton CaesarSidebarBtn = new ToggleButton("Caesar-Verschlüsselung");
        ToggleButton freqAnalysisBtn = new ToggleButton("Haufigkeitsanalyse");
        ToggleButton teamBtn = new ToggleButton("Team");

        // Alle Buttons der ToggleGroup hinzufügen und CSS-Klasse zuweisen
        ToggleButton[] navButtons = {homeBtn, rsaSidebarBtn, CaesarSidebarBtn, freqAnalysisBtn, teamBtn};
        for (ToggleButton btn : navButtons) {
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setToggleGroup(navGroup);
            btn.getStyleClass().add("sidebar-nav-button");
        }

        // Den ersten Button standardmäßig als ausgewählt festlegen
        homeBtn.setSelected(true);

        sidebar.getChildren().addAll(homeBtn, rsaSidebarBtn, CaesarSidebarBtn, freqAnalysisBtn, teamBtn);

        // Toggle Sidebar Expand/Collapse
        ToggleButton toggleSidebar = new ToggleButton("<<");
        toggleSidebar.getStyleClass().add("sidebar-toggle-button");

        // Ein vertikaler Abstandshalter, um den Toggle-Button nach unten zu verschieben
        VBox.setVgrow(toggleSidebar, Priority.ALWAYS); // Lässt das Element den verfügbaren Platz einnehmen

        toggleSidebar.setOnAction(e -> {
            if(toggleSidebar.isSelected()) {
                sidebar.setPrefWidth(60);
                toggleSidebar.setText(">>");
                sidebar.getChildren().forEach(node -> {
                    if (node instanceof ToggleButton && node != toggleSidebar) {
                        ((ToggleButton) node).setText(""); // Text der Buttons ausblenden
                    }
                });
            } else {
                sidebar.setPrefWidth(200);
                toggleSidebar.setText("<<");
                sidebar.getChildren().forEach(node -> {
                    if (node instanceof ToggleButton && node != toggleSidebar) {
                        // Text der Buttons wieder anzeigen (muss mit dem Originaltext ersetzt werden)
                        if (node == homeBtn) ((ToggleButton) node).setText("Home");
                        if (node == rsaSidebarBtn) ((ToggleButton) node).setText("RSA-Verschlüsselung");
                        if (node == CaesarSidebarBtn) ((ToggleButton) node).setText("Caesar-Verschlüsselung");
                        if (node == freqAnalysisBtn) ((ToggleButton) node).setText("Haufigkeitsanalyse");
                        if (node == teamBtn) ((ToggleButton) node).setText("Team");
                    }
                });
            }
        });
        sidebar.getChildren().add(toggleSidebar);


        // Main content
        mainContent = new StackPane();
        mainContent.getStyleClass().add("main-content-pane");

        // Initial content
        Text welcomeText = new Text("Willkommen bei KryptoNugget");
        welcomeText.getStyleClass().add("main-title"); // CSS-Klasse für den Titel
        mainContent.getChildren().add(welcomeText);

        // Button actions (verwenden Sie hier ein switch/case oder eine Map, um es übersichtlicher zu gestalten)
        homeBtn.setOnAction(e -> mainContent.getChildren().setAll(new homePage()));
        rsaSidebarBtn.setOnAction(e -> mainContent.getChildren().setAll(new rsaPage()));
        CaesarSidebarBtn.setOnAction(e -> mainContent.getChildren().setAll(new caesarPage()));
        freqAnalysisBtn.setOnAction(e -> mainContent.getChildren().setAll(new freqAnalysisPage()));
        teamBtn.setOnAction(e -> mainContent.getChildren().setAll(new teamPage()));

        // Beim Start die Home-Seite laden
        mainContent.getChildren().setAll(new homePage());

        root.setLeft(sidebar);
        root.setCenter(mainContent);

        // Scene & Stage
        Scene scene = new Scene(root, 1000, 700); // Größeres Startfenster
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm()); // WICHTIG: CSS einbinden

        primaryStage.setTitle("Kryptonugget");
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}