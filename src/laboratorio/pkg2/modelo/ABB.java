/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package laboratorio.pkg2.modelo;

/**
 *
 * @author JAIVE
 */
public class ABB {

    private Nodo raiz;

    public ABB() {
        this.raiz = null;
    }

    public ABB(Nodo raiz) {
        this.raiz = raiz;
    }

    public Nodo getRaiz() {
        return raiz;
    }

    private void setRaiz(Nodo raiz) {
        this.raiz = raiz;
    }

    public static int getAltura(Nodo nodo) {
        if (nodo == null) {
            return -1;
        }
        return Math.max(getAltura(nodo.getIzquierda()), getAltura(nodo.getDerecha())) + 1;
    }

    public int contar() {
        return this.raiz.contar();
    }

    public Nodo buscar(int buscar) throws Exception {

        Nodo nodo = this.raiz;
        while (nodo != null && buscar != nodo.getValor()) {

            if (buscar < nodo.getValor()) {
                nodo = nodo.getIzquierda();
            } else {
                nodo = nodo.getDerecha();
            }
        }

        if (nodo == null) {
            throw new Exception("No existe el nodo");
        }
        return nodo;
    }

    private int getAlturaNodo(Nodo n) {
        if (n == null) {
            return 0;
        }
        return n.getAltura();
    }

    private int getBalance(Nodo n) {
        if (n == null) {
            return 0;
        }
        return getAlturaNodo(n.getIzquierda()) - getAlturaNodo(n.getDerecha());
    }

    private Nodo rotacionDerecha(Nodo y) {
        Nodo x = y.getIzquierda();
        Nodo T2 = x.getDerecha();

        // Perform rotation
        x.setDerecha(y);
        y.setIzquierda(T2);

        // Update parents
        x.setPadre(y.getPadre());
        y.setPadre(x);
        if (T2 != null) {
            T2.setPadre(y);
        }

        // Update heights
        y.setAltura(Math.max(getAlturaNodo(y.getIzquierda()), getAlturaNodo(y.getDerecha())) + 1);
        x.setAltura(Math.max(getAlturaNodo(x.getIzquierda()), getAlturaNodo(x.getDerecha())) + 1);

        // Return new root
        return x;
    }

    private Nodo rotacionIzquierda(Nodo x) {
        Nodo y = x.getDerecha();
        Nodo T2 = y.getIzquierda();

        // Perform rotation
        y.setIzquierda(x);
        x.setDerecha(T2);

        // Update parents
        y.setPadre(x.getPadre());
        x.setPadre(y);
        if (T2 != null) {
            T2.setPadre(x);
        }

        // Update heights
        x.setAltura(Math.max(getAlturaNodo(x.getIzquierda()), getAlturaNodo(x.getDerecha())) + 1);
        y.setAltura(Math.max(getAlturaNodo(y.getIzquierda()), getAlturaNodo(y.getDerecha())) + 1);

        // Return new root
        return y;
    }

    public void añadir(int valor) {
        this.raiz = añadirRecursivo(this.raiz, valor, null);
    }

    private Nodo añadirRecursivo(Nodo nodo, int valor, Nodo padre) {
        /* 1. Perform the normal BST insertion */
        if (nodo == null) {
            Nodo nuevo = new Nodo(valor);
            nuevo.setPadre(padre);
            return nuevo;
        }

        if (valor < nodo.getValor()) {
            nodo.setIzquierda(añadirRecursivo(nodo.getIzquierda(), valor, nodo));
        } else if (valor > nodo.getValor()) {
            nodo.setDerecha(añadirRecursivo(nodo.getDerecha(), valor, nodo));
        } else { // Equal keys are not allowed in BST
            return nodo;
        }

        /* 2. Update height of this ancestor node */
        nodo.setAltura(1 + Math.max(getAlturaNodo(nodo.getIzquierda()), getAlturaNodo(nodo.getDerecha())));

        /* 3. Get the balance factor of this ancestor node to check whether this node became unbalanced */
        int balance = getBalance(nodo);

        // If this node becomes unbalanced, then there are 4 cases

        // Left Left Case
        if (balance > 1 && valor < nodo.getIzquierda().getValor()) {
            return rotacionDerecha(nodo);
        }

        // Right Right Case
        if (balance < -1 && valor > nodo.getDerecha().getValor()) {
            return rotacionIzquierda(nodo);
        }

        // Left Right Case
        if (balance > 1 && valor > nodo.getIzquierda().getValor()) {
            nodo.setIzquierda(rotacionIzquierda(nodo.getIzquierda()));
            return rotacionDerecha(nodo);
        }

        // Right Left Case
        if (balance < -1 && valor < nodo.getDerecha().getValor()) {
            nodo.setDerecha(rotacionDerecha(nodo.getDerecha()));
            return rotacionIzquierda(nodo);
        }

        /* return the (unchanged) node pointer */
        return nodo;
    }

    public void inorden(Nodo nodo) {
        if (nodo != null) {
            inorden(nodo.getIzquierda());
            System.out.println(nodo.getValor());
            inorden(nodo.getDerecha());
        }
    }

    public void preorden(Nodo nodo) {
        if (nodo != null) {
            System.out.println(nodo.getValor());
            preorden(nodo.getIzquierda());
            preorden(nodo.getDerecha());
        }
    }

    public void postorden(Nodo nodo) {
        if (nodo != null) {
            postorden(nodo.getIzquierda());
            postorden(nodo.getDerecha());
            System.out.println(nodo.getValor());
        }
    }

    private Nodo nodoAnterior(Nodo nodo) {

        if (nodo.getIzquierda() != null) {
            nodo = nodo.getIzquierda();
            //Se busca el nodo maximo o que este mas a la derecha
            while (nodo.getDerecha() != null) {

                nodo = nodo.getDerecha();
            }

            return nodo;
        }

        Nodo padre = nodo.getPadre();

        while (padre != null && padre.getValor() > nodo.getValor()) {

            padre = padre.getPadre();
        }

        return padre;
    }

    private void reemplazar(Nodo nodo, Nodo nodo2) {

        if (nodo.getPadre() == null) {

            this.raiz = nodo2;
        } else if (nodo.getPadre().getIzquierda() == nodo) {

            nodo.getPadre().setIzquierda(nodo2);
        } else {

            nodo.getPadre().setDerecha(nodo2);
        }

        if (nodo2 != null) {

            nodo2.setPadre(nodo.getPadre());
        }
    }

    public void eliminar(int valor) throws Exception {
        this.raiz = eliminarRecursivo(this.raiz, valor);
    }

    private Nodo eliminarRecursivo(Nodo root, int valor) throws Exception {
        // STEP 1: PERFORM STANDARD BST DELETE
        if (root == null) {
            throw new Exception("No existe el nodo");
        }

        // If the value to be deleted is smaller than
        // the root's value, then it lies in left subtree
        if (valor < root.getValor()) {
            root.setIzquierda(eliminarRecursivo(root.getIzquierda(), valor));
        }
        // If the value to be deleted is greater than the
        // root's value, then it lies in right subtree
        else if (valor > root.getValor()) {
            root.setDerecha(eliminarRecursivo(root.getDerecha(), valor));
        }
        // if value is same as root's value, then this is the node
        // to be deleted
        else {
            // node with only one child or no child
            if ((root.getIzquierda() == null) || (root.getDerecha() == null)) {
                Nodo temp = null;
                if (temp == root.getIzquierda()) {
                    temp = root.getDerecha();
                } else {
                    temp = root.getIzquierda();
                }

                // No child case
                if (temp == null) {
                    temp = root;
                    root = null;
                } else { // One child case
                    // update parent of the child before replacing
                    temp.setPadre(root.getPadre());
                    root = temp; // Copy the contents of the non-empty child
                }
            } else {
                // node with two children: Get the inorder
                // predecessor (largest in the left subtree)
                // (using nodeAnterior logic equivalently)
                Nodo temp = root.getIzquierda();
                while (temp.getDerecha() != null) {
                    temp = temp.getDerecha();
                }

                // Copy the inorder predecessor's data to this node
                root.setValor(temp.getValor());

                // Delete the inorder predecessor
                root.setIzquierda(eliminarRecursivo(root.getIzquierda(), temp.getValor()));
            }
        }

        // If the tree had only one node then return
        if (root == null) {
            return root;
        }

        // STEP 2: UPDATE HEIGHT OF THE CURRENT NODE
        root.setAltura(Math.max(getAlturaNodo(root.getIzquierda()), getAlturaNodo(root.getDerecha())) + 1);

        // STEP 3: GET THE BALANCE FACTOR OF THIS NODE (to check whether
        // this node became unbalanced)
        int balance = getBalance(root);

        // If this node becomes unbalanced, then there are 4 cases
        // Left Left Case
        if (balance > 1 && getBalance(root.getIzquierda()) >= 0) {
            return rotacionDerecha(root);
        }

        // Left Right Case
        if (balance > 1 && getBalance(root.getIzquierda()) < 0) {
            root.setIzquierda(rotacionIzquierda(root.getIzquierda()));
            return rotacionDerecha(root);
        }

        // Right Right Case
        if (balance < -1 && getBalance(root.getDerecha()) <= 0) {
            return rotacionIzquierda(root);
        }

        // Right Left Case
        if (balance < -1 && getBalance(root.getDerecha()) > 0) {
            root.setDerecha(rotacionDerecha(root.getDerecha()));
            return rotacionIzquierda(root);
        }

        return root;
    }

}
