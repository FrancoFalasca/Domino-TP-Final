package vista;

import controlador.Controlador;
import modelo.Ficha;
import modelo.Jugador;
import modelo.Mesa;

import java.util.ArrayList;
import java.util.Scanner;

public class VistaConsola implements IVista {
    private Scanner sc = new Scanner(System.in);
    private Controlador controlador;

    @Override
    public void setControlador(Controlador controlador) {
        this.controlador = controlador;
    }

    @Override
    public void iniciar() {
        System.out.println("========== DOMINÓ ==========");
        String nombre;
        do {
            System.out.print("Tu nombre: ");
            nombre = sc.nextLine().trim();
        } while (nombre.isEmpty() || !controlador.unirse(nombre));
        leerOpciones();
    }

    private void leerOpciones() {
        while (true) {
            String opcion = sc.nextLine().trim().toUpperCase();
            if (opcion.equals("E")) {
                controlador.empezarPartida();
            } else if (opcion.equals("R")) {
                controlador.robarFicha();
            } else if (opcion.equals("P")) {
                controlador.pasarTurno();
            } else if (opcion.equals("G")) {
                controlador.guardarPartida();
            } else if (opcion.equals("S")) {
                controlador.salir();
            } else if (esNumero(opcion)) {
                jugarFicha(Integer.parseInt(opcion));
            } else if (!opcion.isEmpty()) {
                System.out.println("Opción inválida");
            }
        }
    }

    private void jugarFicha(int numero) {
        if (!controlador.esMiTurno()) {
            System.out.println("Todavía no es tu turno.");
            return;
        }
        ArrayList<Ficha> fichas = controlador.getMisFichas();
        if (numero < 1 || numero > fichas.size()) {
            System.out.println("Elegí un número entre 1 y " + fichas.size());
            return;
        }
        Ficha ficha = fichas.get(numero - 1);
        Mesa mesa = controlador.getMesa();

        boolean izquierda = mesa.puedePonerPorIzquierda(ficha);
        boolean derecha = mesa.puedePonerPorDerecha(ficha);
        if (izquierda && derecha && !mesa.mesaVacia()) {
            izquierda = pedirLado();
        }
        controlador.jugarFicha(numero - 1, izquierda);
    }

    public boolean pedirLado() {
        String s;
        do {
            System.out.print("¿Izquierda (I) o Derecha (D)? ");
            s = sc.nextLine().trim().toUpperCase();
        } while (!s.equals("I") && !s.equals("D"));
        return s.equals("I");
    }

    @Override
    public void mostrarSala() {
        System.out.println("\n== SALA DE ESPERA ==");
        for (Jugador j : controlador.getJugadores()) {
            System.out.println("- " + j.getNombre());
        }
        mostrarRanking();
        System.out.println("Escribí E para empezar la partida o S para salir.");
    }

    @Override
    public void mostrarPartida() {
        Mesa mesa = controlador.getMesa();

        System.out.println("\n== MESA ==");
        if (mesa.mesaVacia()) {
            System.out.println("(vacía)");
        } else {
            System.out.println(mesa.mostrarMesa());
            System.out.println("Extremos: " + mesa.getExtremoIzquierda() + " - " + mesa.getExtremoDerecha());
        }

        System.out.println("\n== Fichas restantes ==");
        for (Jugador j : controlador.getJugadores()) {
            System.out.println(j.getNombre() + " - " + j.cantidadFichasJugador() + " fichas");
        }
        System.out.println("Pozo - " + controlador.getCantidadPozo() + " fichas");

        System.out.println("\nTus fichas:");
        ArrayList<Ficha> fichas = controlador.getMisFichas();
        for (int i = 0; i < fichas.size(); i++) {
            System.out.print((i + 1) + ") " + fichas.get(i).mostrarFicha() + "   ");
        }
        System.out.println();

        if (controlador.esMiTurno()) {
            System.out.println("\nEs tu turno: escribí el número de la ficha, R para robar o P para pasar.");
        } else {
            System.out.println("\nTurno de " + controlador.getNombreTurno() + ". Esperá...");
        }
        System.out.println("(G para guardar la partida, S para salir)");
    }

    @Override
    public void mostrarFin() {
        String ganador = controlador.getGanador();
        System.out.println("\n========== FIN DE LA PARTIDA ==========");
        if (ganador == null) {
            System.out.println("Empate!");
        } else {
            System.out.println("Ganó " + ganador + "!");
        }
        mostrarRanking();
        System.out.println("Escribí E para jugar otra vez o S para salir.");
    }

    @Override
    public void mostrarPartidaGuardada() {
        System.out.println("\nLa partida se guardó. Para seguirla, volvé a entrar con el mismo nombre.");
        System.out.println("Escribí S para salir.");
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        System.out.println(">> " + mensaje);
    }

    @Override
    public void mostrarError(String error) {
        System.out.println("ERROR: " + error);
    }

    private void mostrarRanking() {
        System.out.println("\n== Mejores jugadores ==");
        ArrayList<String> ranking = controlador.getRanking();
        if (ranking.isEmpty()) {
            System.out.println("Todavía no terminó ninguna partida.");
        }
        for (String linea : ranking) {
            System.out.println(linea);
        }
        System.out.println();
    }

    private boolean esNumero(String texto) {
        if (texto.isEmpty() || texto.length() > 4) return false;
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) return false;
        }
        return true;
    }
}
