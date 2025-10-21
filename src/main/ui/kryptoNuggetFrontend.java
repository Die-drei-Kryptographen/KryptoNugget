package main.ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import main.ui.pages.homePage;
import main.ui.pages.rsaPage;

public class kryptoNuggetFrontend extends Application {

    private VBox sidebar;
    private BorderPane root;
    private StackPane mainContent;

    @Override
    public void start(Stage primaryStage) {
        // Root Layout
        root = new BorderPane();

        // Sidebar
        sidebar = new VBox();
        sidebar.setPadding(new Insets(10));
        sidebar.setSpacing(10);
        sidebar.setStyle("-fx-background-color: #2c3e50;");

        // Buttons in Sidebar
        Button homeBtn = new Button("Home");
        Button rsaSidebarBtn = new Button("RSA-Verschlüsselung");
        Button CaesarSidebarBtn = new Button("Caesar-Verschlüsselung");
        Button haufigkeitsanalyseSidebarBtn = new Button("Haufigkeitsanalyse");

        homeBtn.setMaxWidth(Double.MAX_VALUE);
        rsaSidebarBtn.setMaxWidth(Double.MAX_VALUE);
        CaesarSidebarBtn.setMaxWidth(Double.MAX_VALUE);
        haufigkeitsanalyseSidebarBtn.setMaxWidth(Double.MAX_VALUE);

        sidebar.getChildren().addAll(homeBtn, rsaSidebarBtn, CaesarSidebarBtn, haufigkeitsanalyseSidebarBtn);

        // Toggle Sidebar Expand/Collapse
        ToggleButton toggleSidebar = new ToggleButton("<<");
        toggleSidebar.setOnAction(e -> {
            if(toggleSidebar.isSelected()) {
                sidebar.setPrefWidth(60);
                toggleSidebar.setText(">>");
            } else {
                sidebar.setPrefWidth(200);
                toggleSidebar.setText("<<");
            }
        });
        sidebar.getChildren().add(toggleSidebar);

        // main.Main content
        mainContent = new StackPane();
        mainContent.setStyle("-fx-background-color: #ecf0f1;");

        // Initial content
        mainContent.getChildren().add(new Text("Home Page"));

        // Button actions
        homeBtn.setOnAction(e -> root.setCenter(new homePage()));

        rsaSidebarBtn.setOnAction(e -> root.setCenter(new rsaPage()));


        CaesarSidebarBtn.setOnAction(e -> {
            mainContent.getChildren().clear();
            mainContent.getChildren().add(new Text("Info Page"));
        });

        haufigkeitsanalyseSidebarBtn.setOnAction(e -> {
            mainContent.getChildren().clear();
            mainContent.getChildren().add(new Text("Info Page"));
        });

        root.setLeft(sidebar);
        root.setCenter(mainContent);

        // Scene & Stage
        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("Kryptonugget");
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true); // Vollbild
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}



