package laboratorio.pkg2.vista;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import laboratorio.pkg2.modelo.ABB;
import laboratorio.pkg2.modelo.Nodo;

public class LienzoFX extends Canvas {

    private double zoom = 0.5;
    private int gx = 0;
    private int gy = 0;
    private String lista = "| ";
    private ABB arbol;
    private Nodo nodoBusqueda;
    private Nodo nodoCamino;

    private double previousX;
    private double previousY;

    public LienzoFX() {
        this.arbol = new ABB();
        this.arbol.añadir(4);
        this.arbol.añadir(6);
        this.arbol.añadir(2);

        // Add mouse events
        setOnMousePressed(this::handleMousePressed);
        setOnMouseDragged(this::handleMouseDragged);
        setOnScroll(this::handleScroll);
    }

    private void handleMousePressed(MouseEvent e) {
        this.previousX = e.getX();
        this.previousY = e.getY();
        pintar();
    }

    private void handleMouseDragged(MouseEvent e) {
        double y = e.getY();
        double x = e.getX();

        if (x < this.previousX) {
            gx -= 5;
        } else if (x > this.previousX) {
            gx += 5;
        }

        if (y < this.previousY) {
            gy -= 5;
        } else if (y > this.previousY) {
            gy += 5;
        }

        this.previousX = x;
        this.previousY = y;
        pintar();
    }

    private void handleScroll(ScrollEvent e) {
        if (e.getDeltaY() < 0) {
            this.zoom += 0.1;
        } else {
            this.zoom -= 0.1;
        }

        if (this.zoom < 0.01) {
            this.zoom = 0.01;
        }
        pintar();
    }

    public ABB getArbol() {
        return arbol;
    }

    public void setNodoBusqueda(Nodo nodoBusqueda) {
        this.nodoBusqueda = nodoBusqueda;
    }

    public void setnodoCamino(Nodo nodoCamino) {
        this.nodoCamino = nodoCamino;
    }

    public void setLista(String lista) {
        this.lista = lista;
    }

    public void addLista(int data) {
        this.lista += data + " | ";
    }

    public void pintar() {
        GraphicsContext gc = getGraphicsContext2D();
        double width = getWidth();
        double height = getHeight();

        // Limpiar lienzo
        gc.clearRect(0, 0, width, height);
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, width, height);

        if (this.arbol.getRaiz() != null) {
            gc.save();

            double zoomWidth = width * this.zoom;
            double zoomHeight = height * this.zoom;

            double anchorx = (width - zoomWidth) / 2;
            double anchory = (height - zoomHeight) / 2;

            gc.translate(anchorx, anchory);
            gc.scale(this.zoom, this.zoom);
            gc.translate(-100, -100);

            int altura = ABB.getAltura(this.arbol.getRaiz());

            gc.setFont(Font.font("Roman", FontWeight.BOLD, 14));
            gc.setFill(Color.RED);
            gc.fillText(this.lista, this.gx, this.gy - 20);

            dibujoRecursivo(gc, 0, (int) width, 0, (int) (height / (altura + 1)), 0, this.arbol.getRaiz());

            gc.restore();
        }
    }

    private void dibujoRecursivo(GraphicsContext gc, int minX, int maxX, int y, int Saltoy, int altura, Nodo nodo) {
        String valor = String.valueOf(nodo.getValor());

        // Approximate string width
        double stringWidth = valor.length() * 8;
        double stringHeight = 12;

        int xSep = Math.min((maxX - minX) / 8, 10);

        if (nodo == nodoCamino) {
            gc.setFill(Color.RED);
            gc.setStroke(Color.RED);
        } else if (nodo == nodoBusqueda) {
            gc.setFill(Color.BLUE);
            gc.setStroke(Color.BLUE);
        } else {
            gc.setFill(Color.BLACK);
            gc.setStroke(Color.BLACK);
        }

        if (altura < 5) {
            gc.fillOval(this.gx + ((minX + maxX) / 2) - 15,
                    this.gy + (y + Saltoy / 2) - 20, 30, 30);
            gc.setFill(Color.WHITE);
        }

        gc.fillText(valor, this.gx + ((minX + maxX) / 2 - stringWidth / 2),
                this.gy + (y + Saltoy / 2) + 5);

        gc.setStroke(Color.BLACK);

        if (nodo.getIzquierda() != null) {
            gc.strokeLine(this.gx + ((minX + maxX) / 2 - xSep),
                    this.gy + (y + Saltoy / 2 + 5),
                    this.gx + ((minX + (minX + maxX) / 2) / 2),
                    this.gy + (y + Saltoy + Saltoy / 2 - stringHeight));
            dibujoRecursivo(gc, minX, (minX + maxX) / 2, y + Saltoy, Saltoy, altura + 1, nodo.getIzquierda());
        }
        if (nodo.getDerecha() != null) {
            gc.strokeLine(this.gx + ((minX + maxX) / 2 + xSep),
                    this.gy + (y + Saltoy / 2 + 5),
                    this.gx + ((maxX + (minX + maxX) / 2) / 2),
                    this.gy + (y + Saltoy + Saltoy / 2 - stringHeight));
            dibujoRecursivo(gc, (minX + maxX) / 2, maxX, y + Saltoy, Saltoy, altura + 1, nodo.getDerecha());
        }
    }
}
