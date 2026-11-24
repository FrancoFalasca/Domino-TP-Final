import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import controlador.Controlador;
import vista.VistaConsola;

import java.rmi.RemoteException;
import java.util.Scanner;

public class ClienteConsolaMain {
    public static void main(String[] args) {
        String ip = "127.0.0.1";
        int puerto = 9999;
        String ipServidor = "127.0.0.1";
        int puertoServidor = 8888;

        if (args.length == 4) {
            ip = args[0];
            puerto = Integer.parseInt(args[1]);
            ipServidor = args[2];
            puertoServidor = Integer.parseInt(args[3]);
        } else {
            Scanner sc = new Scanner(System.in);
            System.out.print("Tu IP [127.0.0.1]: ");
            String texto = sc.nextLine().trim();
            if (!texto.isEmpty()) ip = texto;

            System.out.print("Tu puerto [9999] (cada jugador en la misma PC usa uno distinto): ");
            texto = sc.nextLine().trim();
            if (!texto.isEmpty()) puerto = Integer.parseInt(texto);

            System.out.print("IP del servidor [127.0.0.1]: ");
            texto = sc.nextLine().trim();
            if (!texto.isEmpty()) ipServidor = texto;

            System.out.print("Puerto del servidor [8888]: ");
            texto = sc.nextLine().trim();
            if (!texto.isEmpty()) puertoServidor = Integer.parseInt(texto);
        }

        VistaConsola vista = new VistaConsola();
        Controlador controlador = new Controlador(vista);
        vista.setControlador(controlador);
        Cliente cliente = new Cliente(ip, puerto, ipServidor, puertoServidor);
        try {
            cliente.iniciar(controlador);
        } catch (RemoteException e) {
            System.out.println("Error de conexión: " + e.getMessage());
            System.exit(1);
        } catch (RMIMVCException e) {
            System.out.println("No se encontró el servidor: " + e.getMessage());
            System.exit(1);
        }
        vista.iniciar();
    }
}
