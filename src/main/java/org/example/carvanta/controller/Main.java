package org.example.carvanta.controller;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        new RentalAppController().start(primaryStage);
    }
}
