import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.Util;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import controlador.Controlador;
import vista.VistaFX;

import javax.swing.JOptionPane;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class ClienteFXMain {
    public static void main(String[] args) {
        String ip;
        int puerto;
        String ipServidor;
        int puertoServidor;

        if (args.length == 4) {
            ip = args[0];
            puerto = Integer.parseInt(args[1]);
            ipServidor = args[2];
            puertoServidor = Integer.parseInt(args[3]);
        } else {
            ArrayList<String> ips = Util.getIpDisponibles();
            ip = (String) JOptionPane.showInputDialog(null,
                    "Seleccione la IP en la que escuchará peticiones el cliente", "IP del cliente",
                    JOptionPane.QUESTION_MESSAGE, null, ips.toArray(), null);
            puerto = Integer.parseInt((String) JOptionPane.showInputDialog(null,
                    "Seleccione el puerto en el que escuchará peticiones el cliente\n(cada jugador en la misma PC usa uno distinto)",
                    "Puerto del cliente", JOptionPane.QUESTION_MESSAGE, null, null, 9999));
            ipServidor = (String) JOptionPane.showInputDialog(null,
                    "Seleccione la IP en la que corre el servidor", "IP del servidor",
                    JOptionPane.QUESTION_MESSAGE, null, null, "127.0.0.1");
            puertoServidor = Integer.parseInt((String) JOptionPane.showInputDialog(null,
                    "Seleccione el puerto en el que corre el servidor", "Puerto del servidor",
                    JOptionPane.QUESTION_MESSAGE, null, null, 8888));
        }

        VistaFX vista = new VistaFX();
        Controlador controlador = new Controlador(vista);
        vista.setControlador(controlador);
        Cliente cliente = new Cliente(ip, puerto, ipServidor, puertoServidor);
        try {
            cliente.iniciar(controlador);
        } catch (RemoteException e) {
            JOptionPane.showMessageDialog(null, "Error de conexión: " + e.getMessage());
            System.exit(1);
        } catch (RMIMVCException e) {
            JOptionPane.showMessageDialog(null, "No se encontró el servidor: " + e.getMessage());
            System.exit(1);
        }
        vista.iniciar();
    }
}
