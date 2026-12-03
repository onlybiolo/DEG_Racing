package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.control.Label;

import static javafx.application.Application.launch;

public class Main extends Application {
    // stage e la classe che rappresenta la scheda
    @Override
    public void start(Stage stagePrimaria) {
        //creo prima un contenuto (nodo)
        Label testo = new Label("Grazie a Solazzo ho conesso un palazzo");

        //poi creo il contenitore (layout)
        StackPane root = new StackPane(testo);

        //creo la scena (quello dentro la finestra) con le dimensioni
        Scene scena = new Scene(root, 500, 800);

        //configurazione dello stage
        stagePrimaria.setTitle("DEG RACING");
        stagePrimaria.setScene(scena);
        stagePrimaria.show();
    }


    public static void main(String[] args) {
        launch(args);
    }
}