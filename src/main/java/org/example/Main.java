package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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

        Button pulsanteEsci = new Button("sexchamber di Lovison!!!"); // creo il pulsante

        pulsanteEsci.setOnAction(event -> { //set on action e l'evento per fargli fare qualcosina (anche di losco)
            stagePrimaria.close();
                });
        pulsanteEsci.setTranslateY(50); //setTranslateX/Y per spostarvela


        //poi creo il contenitore (layout)
        StackPane root = new StackPane(testo, pulsanteEsci);

        //creo la scena (quello dentro la finestra) con le dimensioni
        Scene scena = new Scene(root);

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