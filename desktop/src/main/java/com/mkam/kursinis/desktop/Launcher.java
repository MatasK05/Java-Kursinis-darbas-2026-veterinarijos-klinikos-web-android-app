package com.mkam.kursinis.desktop;

import javafx.application.Application;

//separate main class, so JavaFX starts without module-info
public class Launcher {
    public static void main(String[] args) {
        Application.launch(MainApplication.class, args);
    }
}
