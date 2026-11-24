import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.servidor.Servidor;
import modelo.Partida;
import modelo.Persistencia;

import java.rmi.RemoteException;
import java.util.Scanner;

public class ServidorMain {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("===== SERVIDOR DE DOMINÓ =====");

        String ip = "127.0.0.1";
        int puerto = 8888;

        if (args.length == 2) {
            ip = args[0];
            puerto = Integer.parseInt(args[1]);
        } else {
            System.out.print("IP del servidor [127.0.0.1]: ");
            String textoIp = sc.nextLine().trim();
            if (!textoIp.isEmpty()) ip = textoIp;

            System.out.print("Puerto del servidor [8888]: ");
            String textoPuerto = sc.nextLine().trim();
            if (!textoPuerto.isEmpty()) puerto = Integer.parseInt(textoPuerto);
        }

        Partida partida = null;
        if (Persistencia.hayPartidaGuardada()) {
            System.out.print("Hay una partida guardada. ¿Cargarla? (S/N): ");
            if (sc.nextLine().trim().equalsIgnoreCase("S")) {
                partida = Persistencia.cargarPartida();
                if (partida == null) {
                    System.out.println("No se pudo cargar la partida guardada. Se empieza una nueva.");
                }
            }
        }
        if (partida == null) {
            partida = new Partida();
        }
        sc.close();

        Servidor servidor = new Servidor(ip, puerto);
        try {
            servidor.iniciar(partida);
            System.out.println("Servidor iniciado en " + ip + ":" + puerto);
        } catch (RemoteException e) {
            System.out.println("Error de conexión: " + e.getMessage());
        } catch (RMIMVCException e) {
            System.out.println("No se pudo publicar la partida: " + e.getMessage());
        }
    }
}
