package modelo;

public class Ficha implements java.io.Serializable {
    private int izquierdo;
    private int derecho;

    public Ficha(int izquierdo, int derecho) {
        if(izquierdo < 0 || izquierdo > 6 || derecho < 0 || derecho > 6) {
            throw  new IllegalArgumentException("ERROR: Los valores de las fichas deben estar entre 0 y 6");
        }
        else {
            this.izquierdo = izquierdo;
            this.derecho = derecho;
        }
    }

    public String mostrarFicha  (){
        return "[" + izquierdo + "|" + derecho + "]";
    }

    public boolean sonIguales () {
        return izquierdo == derecho;
    }

    public boolean tieneXnumero(int numero) {
        return (izquierdo == numero || derecho == numero);
    }

    public int getDerecho() {
        return derecho;
    }

    public int getIzquierdo() {
        return izquierdo;
    }
}
