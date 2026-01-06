package main.ui.pages;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import main.krypto.MillerRabinTest;

import java.math.BigInteger;

public class millerRabinPage extends VBox {

    public millerRabinPage() {

        setSpacing(30);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: #ecf0f1; -fx-padding: 50;");

        // --- Eingabe: Zahl ---
        Label lblNumber = new Label("Zahl");
        lblNumber.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextField txtNumber = new TextField();
        txtNumber.setId("txtNumber");
        txtNumber.setPromptText("Zahl eingeben");
        txtNumber.setPrefSize(200, 40);
        txtNumber.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 6 10 6 10;
        """);

        VBox boxNumber = new VBox(5, lblNumber, txtNumber);
        boxNumber.setAlignment(Pos.CENTER);

        // --- Eingabe: Anzahl Runden ---
        Label lblRounds = new Label("Anzahl Runden");
        lblRounds.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

        TextField txtRounds = new TextField();

        txtRounds.setId("txtRounds");
        txtRounds.setPromptText("Anzahl Runden");
        txtRounds.setPrefSize(200, 40);
        txtRounds.setStyle("""
            -fx-font-size: 16px;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #bdc3c7;
            -fx-padding: 6 10 6 10;
        """);

        VBox boxRounds = new VBox(5, lblRounds, txtRounds);
        boxRounds.setAlignment(Pos.CENTER);

        // --- Zusammen nebeneinander ---
        HBox hbox = new HBox(40, boxNumber, boxRounds);
        hbox.setAlignment(Pos.CENTER);

        // --- Button ---
        Button btnTest = new Button("Test starten");
        btnTest.setId("btnTest");
        btnTest.setStyle("""
            -fx-font-size: 16px;
            -fx-background-color: #3498db;
            -fx-text-fill: white;
            -fx-background-radius: 15;
            -fx-padding: 10 20 10 20;
        """);

        // --- Ergebnislabel ---
        Label lblResult = new Label();
        lblResult.setId("lblResult");
        lblResult.setStyle("-fx-font-size: 16px; -fx-text-fill: #2c3e50;");

            // Aktion bei Button-Klick
        btnTest.setOnAction(e -> {
            try {
                BigInteger n = new BigInteger(txtNumber.getText());
                int rounds = Integer.parseInt(txtRounds.getText());

                // Sonderfall 1
                if (n.equals(BigInteger.ONE)) {
                    lblResult.setText("1 ist per Definition keine Primzahl.");
                    lblResult.setStyle("-fx-text-fill: red; -fx-font-size: 16px;");
                    return;
                }

                // Sonderfall 2 (Die einzige gerade Primzahl)
                if (n.equals(BigInteger.valueOf(2))) {
                    lblResult.setText("2 ist die kleinste (und einzige gerade) Primzahl.");
                    lblResult.setStyle("-fx-text-fill: green; -fx-font-size: 16px;");
                    return;
                }

                // Check auf gerade Zahlen (größer als 2)
                if (n.mod(BigInteger.TWO).equals(BigInteger.ZERO)) {
                    lblResult.setText(n + " ist eine gerade Zahl und der Miller-Rabin Test wird nur für ungerade Zahlen ausgeführt!");
                    lblResult.setStyle("-fx-text-fill: red; -fx-font-size: 16px;");
                    return;
                }

                // Eigentlicher Test
                boolean isPrime = MillerRabinTest.executeMillerRabin(n, rounds);

                if (isPrime) {
                    lblResult.setText(n + " ist wahrscheinlich eine Primzahl.");
                    lblResult.setStyle("-fx-text-fill: green; -fx-font-size: 16px;");
                } else {
                    lblResult.setText(n + " ist zusammengesetzt.");
                    lblResult.setStyle("-fx-text-fill: red; -fx-font-size: 16px;");
                }
            } catch (Exception ex) {
                lblResult.setText("Ungültige Eingabe!");
                lblResult.setStyle("-fx-text-fill: orange; -fx-font-size: 16px;");
            }
        });

            getChildren().addAll(hbox, btnTest, lblResult);
        }
    }


