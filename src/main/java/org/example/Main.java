package org.example;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.control.Label;

import java.awt.*;
import java.awt.event.KeyEvent;

import static javafx.application.Application.launch;

public class Main extends Application {
    // stage e la classe che rappresenta la scheda
    @Override
    public void start(Stage stagePrimaria) {
        //creo prima un contenuto (nodo)
        Label testo = new Label("Grazie a Solazzo ho conesso un palazzo");

        Button pulsanteEsci = new Button("sexchamber di Lovison!!!"); // creo il pulsante

        //Panel!!
        Pane panel = new Pane();
        panel.setStyle("-fx-background-color: #FF0000");
        panel.setTranslateY(100);
        panel.setPrefSize(50,50);
        panel.setMaxSize(50,50);

        pulsanteEsci.setOnAction(event -> { //set on action e l'evento per fargli fare qualcosina (anche di losco)
            stagePrimaria.close();
                });
        pulsanteEsci.setTranslateY(50); //setTranslateX/Y per spostarvela


        //poi creo il contenitore (layout)
        StackPane root = new StackPane(testo, pulsanteEsci, panel);

        //creo la scena (quello dentro la finestra) con le dimensioni
        Scene scena = new Scene(root);

        //attacco il listener
        IsKeyPressed.registraTasti(scena);

        //inizio il gameloop che controlla 60 timers a second
        AnimationTimer gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (IsKeyPressed.iswPressed()) // ogni tasto ora puo gestire il movement!!!!
                {
                    panel.setTranslateY(panel.getTranslateY() - 5);
                }
                if (IsKeyPressed.isaPressed())
                {
                    panel.setTranslateX(panel.getTranslateX() - 5);
                }
                if (IsKeyPressed.issPressed())
                {
                    panel.setTranslateY(panel.getTranslateY() + 5);
                }
                if (IsKeyPressed.isdPressed())
                {
                    panel.setTranslateX(panel.getTranslateX() + 5);
                }
            }
        };

        //tolgo il focus dal button senno mi si rizza il capezzolo
        pulsanteEsci.setFocusTraversable(false);

        //starto il gamert
        gameLoop.start();

        //configurazione dello stage
        stagePrimaria.setTitle("DEG RACING");
        stagePrimaria.setScene(scena);
        stagePrimaria.setFullScreen(true);
        stagePrimaria.show();
    }


    public static void main(String[] args) {
        launch(args);
    }
}

