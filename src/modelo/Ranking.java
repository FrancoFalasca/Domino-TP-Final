package modelo;

import java.util.ArrayList;
import java.util.HashMap;

public class Ranking implements java.io.Serializable {
    private HashMap<String, Integer> victorias;

    public Ranking() {
        victorias = new HashMap<>();
    }

    public void sumarVictoria(String nombre) {
        if (victorias.containsKey(nombre)) {
            victorias.put(nombre, victorias.get(nombre) + 1);
        } else {
            victorias.put(nombre, 1);
        }
    }

    public ArrayList<String> getTop5() {
        ArrayList<String> nombres = new ArrayList<>(victorias.keySet());
        ArrayList<String> top = new ArrayList<>();

        while (top.size() < 5 && !nombres.isEmpty()) {
            String mejor = nombres.get(0);
            for (String nombre : nombres) {
                if (victorias.get(nombre) > victorias.get(mejor)) {
                    mejor = nombre;
                }
            }
            nombres.remove(mejor);
            int cantidad = victorias.get(mejor);
            top.add((top.size() + 1) + ". " + mejor + " - " + cantidad + (cantidad == 1 ? " victoria" : " victorias"));
        }
        return top;
    }
}
