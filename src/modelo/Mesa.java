package modelo;

import java.util.ArrayList;

public class Mesa implements java.io.Serializable {
    private ArrayList<Ficha> fichasEnMesa;
    private Integer extremoIzquierda;
    private Integer extremoDerecha;

    public Mesa() {
        fichasEnMesa = new ArrayList<>();
        extremoDerecha = null;
        extremoIzquierda = null;
    }
    public boolean mesaVacia() {
        return fichasEnMesa.isEmpty();
    }

    public void iniciarMesa(Ficha ficha) {
        if (mesaVacia()) {
            fichasEnMesa.add(ficha);
        }
        else {
            throw new IllegalStateException("La mesa ya fue iniciada.");
        }
        extremoIzquierda = ficha.getIzquierdo();
        extremoDerecha = ficha.getDerecho();
    }

    public boolean puedePonerPorDerecha(Ficha ficha) {
        if (mesaVacia()) {
            return true;
        }
        return ficha.tieneXnumero(extremoDerecha);
    }

    public boolean puedePonerPorIzquierda(Ficha ficha) {
        if (mesaVacia()) {
            return true;
        }
        return ficha.tieneXnumero(extremoIzquierda);
    }

    public boolean colocarIzquierda(Ficha ficha) {
        if (mesaVacia()) {
            iniciarMesa(ficha);
            return true;
        }

        if (!puedePonerPorIzquierda(ficha)) {
            return false;
        }

        if (ficha.getDerecho() == extremoIzquierda) {
            fichasEnMesa.add(0,ficha);
            extremoIzquierda = ficha.getIzquierdo();
            return true;
        }
        else if (ficha.getIzquierdo() == extremoIzquierda) { //suponiendo que el lado izquierdo coincide, la rotamos
            Ficha rotada = new Ficha(ficha.getDerecho(), ficha.getIzquierdo());
            fichasEnMesa.add(0,rotada);
            extremoIzquierda = rotada.getIzquierdo();
            return true;
        }

        return false;
    }

    public boolean colocarDerecha(Ficha ficha) {
        if (!puedePonerPorDerecha(ficha)) {
            return false;
        }
        if (mesaVacia()) {
            iniciarMesa(ficha);
            return true;
        }
        if (ficha.getIzquierdo() == extremoDerecha) {
            fichasEnMesa.add(ficha);
            extremoDerecha = ficha.getDerecho();
            return true;
        }
        else if (ficha.getDerecho() == extremoDerecha) {
            Ficha rotada = new Ficha(ficha.getDerecho(), ficha.getIzquierdo());
            fichasEnMesa.add(rotada);
            extremoDerecha = rotada.getDerecho();
            return true;
        }
        return false;
    }


    public Integer getExtremoIzquierda() {
        return extremoIzquierda;
    }

    public Integer getExtremoDerecha() {
        return extremoDerecha;
    }

    public String mostrarMesa() {
        StringBuilder sb = new StringBuilder();
        for (Ficha ficha : fichasEnMesa) {
            sb.append(ficha.mostrarFicha());
        }
        return sb.toString();
    }

    public ArrayList<Ficha> getFichasEnMesa() {
        return new ArrayList<>(fichasEnMesa);
    }

}
