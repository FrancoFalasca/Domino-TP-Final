package modelo;

import java.util.ArrayList;
import java.util.Collections;

public class Pozo implements java.io.Serializable {
    private ArrayList<Ficha> fichas;

    public Pozo() {
        fichas = new ArrayList<>();

        for (int i = 0; i <= 6; i++) {
            for (int j = i; j <= 6; j++) {
                fichas.add(new Ficha(i, j));
            }
        }
        Collections.shuffle(fichas);
    }

    public Ficha robarFicha() {
        if (fichas.isEmpty()) {
            return null;
        } else {
            Ficha robada = fichas.get(0);
            fichas.remove(0);
            return robada;
        }
    }

    public int fichasPozo() {
        return fichas.size();
    }

}
