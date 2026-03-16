/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package laboratorio.pkg2;

import javafx.application.Application;
import javafx.stage.Stage;
import laboratorio.pkg2.vista.ArbolFX;

/**
 *
 * @author JAIVE
 */
public class Laboratorio2 extends Application {

    @Override
    public void start(Stage primaryStage) {
        ArbolFX app = new ArbolFX();
        app.start(primaryStage);
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
