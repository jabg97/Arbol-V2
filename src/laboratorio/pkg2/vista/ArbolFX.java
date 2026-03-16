package laboratorio.pkg2.vista;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Alert;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import laboratorio.pkg2.modelo.Nodo;

import java.util.Optional;

public class ArbolFX {

    private LienzoFX lienzo;
    private Camino camino;

    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();
        lienzo = new LienzoFX();

        HBox buttonBox = new HBox(10);
        buttonBox.setPadding(new Insets(10));

        Button btnAdd = new Button("Añadir");
        Button btnDelete = new Button("Eliminar");
        Button btnSearch = new Button("Buscar");
        Button btnPath = new Button("Camino");

        btnAdd.setOnAction(e -> handleAñadir());
        btnDelete.setOnAction(e -> handleEliminar());
        btnSearch.setOnAction(e -> handleBuscar());
        btnPath.setOnAction(e -> handleCamino());

        buttonBox.getChildren().addAll(btnAdd, btnDelete, btnSearch, btnPath);

        root.setCenter(lienzo);
        root.setBottom(buttonBox);

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setTitle("Arbol AVL - JavaFX");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Ensure Canvas resizes with window
        lienzo.widthProperty().bind(root.widthProperty());
        lienzo.heightProperty().bind(root.heightProperty().subtract(buttonBox.heightProperty()));
        lienzo.widthProperty().addListener(observable -> lienzo.pintar());
        lienzo.heightProperty().addListener(observable -> lienzo.pintar());

        Platform.runLater(() -> lienzo.pintar());
    }

    private void handleAñadir() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Añadir");
        dialog.setHeaderText("Insertar un número");
        dialog.setContentText("Número:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(val -> {
            try {
                int num = Integer.parseInt(val);
                lienzo.getArbol().añadir(num);
                lienzo.pintar();
            } catch (Exception ex) {
                showAlert("Error al añadir: " + ex.getMessage());
            }
        });
    }

    private void handleEliminar() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Eliminar");
        dialog.setHeaderText("Eliminar un número");
        dialog.setContentText("Número:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(val -> {
            try {
                int num = Integer.parseInt(val);
                lienzo.getArbol().eliminar(num);
                lienzo.pintar();
            } catch (Exception ex) {
                showAlert("Error al eliminar: " + ex.getMessage());
            }
        });
    }

    private void handleBuscar() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Buscar");
        dialog.setHeaderText("Buscar nodo");
        dialog.setContentText("Número:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(val -> {
            try {
                int num = Integer.parseInt(val);
                lienzo.setNodoBusqueda(lienzo.getArbol().buscar(num));
                lienzo.pintar();
            } catch (Exception ex) {
                lienzo.setNodoBusqueda(null);
                lienzo.pintar();
                showAlert("Error al buscar: " + ex.getMessage());
            }
        });
    }

    private void handleCamino() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>("PreOrden", "PreOrden", "InOrden", "PostOrden");
        dialog.setTitle("Recorrido");
        dialog.setHeaderText("Recorrer árbol");
        dialog.setContentText("Seleccione el tipo de recorrido:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(opcion -> {
            if (this.camino != null && this.camino.isAlive()) {
                this.camino.interrupt();
            }
            this.lienzo.setnodoCamino(null);
            this.lienzo.setLista("| ");
            this.lienzo.pintar();

            this.camino = new Camino(opcion);
            this.camino.start();
        });
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Alerta");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private class Camino extends Thread {

        private String opcion;
        private final int TIME = 600;

        public Camino(String opcion) {
            this.opcion = opcion;
        }

        @Override
        public void run() {
            try {
                if (this.opcion.equals("PreOrden")) {
                    preorden(lienzo.getArbol().getRaiz());
                } else if (this.opcion.equals("InOrden")) {
                    inorden(lienzo.getArbol().getRaiz());
                } else {
                    postorden(lienzo.getArbol().getRaiz());
                }
            } catch (Exception ex) {
                Platform.runLater(() -> showAlert("Recorrido interrumpido."));
            }
        }

        private void sleepSafe() throws InterruptedException {
            Thread.sleep(TIME);
        }

        public void inorden(Nodo nodo) throws InterruptedException {
            if (nodo != null) {
                inorden(nodo.getIzquierda());
                updateUI(nodo);
                sleepSafe();
                inorden(nodo.getDerecha());
            }
        }

        public void preorden(Nodo nodo) throws InterruptedException {
            if (nodo != null) {
                updateUI(nodo);
                sleepSafe();
                preorden(nodo.getIzquierda());
                preorden(nodo.getDerecha());
            }
        }

        public void postorden(Nodo nodo) throws InterruptedException {
            if (nodo != null) {
                postorden(nodo.getIzquierda());
                postorden(nodo.getDerecha());
                updateUI(nodo);
                sleepSafe();
            }
        }

        private void updateUI(Nodo nodo) {
            Platform.runLater(() -> {
                lienzo.setnodoCamino(nodo);
                lienzo.addLista(nodo.getValor());
                lienzo.pintar();
            });
        }
    }
}
