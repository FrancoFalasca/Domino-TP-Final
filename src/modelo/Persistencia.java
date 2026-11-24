package modelo;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class Persistencia {
    private static final String ARCHIVO_PARTIDA = "partida.ser";
    private static final String ARCHIVO_RANKING = "ranking.ser";

    public static void guardarPartida(Partida partida) {
        guardar(partida, ARCHIVO_PARTIDA);
    }

    public static Partida cargarPartida() {
        return (Partida) cargar(ARCHIVO_PARTIDA);
    }

    public static boolean hayPartidaGuardada() {
        return new File(ARCHIVO_PARTIDA).exists();
    }

    public static void borrarPartida() {
        new File(ARCHIVO_PARTIDA).delete();
    }

    public static void guardarRanking(Ranking ranking) {
        guardar(ranking, ARCHIVO_RANKING);
    }

    public static Ranking cargarRanking() {
        Ranking ranking = (Ranking) cargar(ARCHIVO_RANKING);
        if (ranking == null) {
            ranking = new Ranking();
        }
        return ranking;
    }

    private static void guardar(Object objeto, String ruta) {
        try {
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ruta));
            oos.writeObject(objeto);
            oos.close();
        } catch (Exception e) {
            System.out.println("No se pudo guardar " + ruta + ": " + e.getMessage());
        }
    }

    private static Object cargar(String ruta) {
        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ruta));
            Object obj = ois.readObject();
            ois.close();
            return obj;
        } catch (Exception e) {
            return null;
        }
    }
}
