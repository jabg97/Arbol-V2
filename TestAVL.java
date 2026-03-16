import laboratorio.pkg2.modelo.ABB;

public class TestAVL {
    public static void main(String[] args) throws Exception {
        ABB arbol = new ABB();
        arbol.añadir(10);
        arbol.añadir(20);
        arbol.añadir(30); // Debería forzar una rotación a la izquierda

        int raizVal = arbol.getRaiz().getValor();
        if (raizVal != 20) {
            System.out.println("Error: Raiz esperada 20, pero fue " + raizVal);
            System.exit(1);
        }
        System.out.println("Test de insercion y balanceo (AVL) paso con exito.");
    }
}
