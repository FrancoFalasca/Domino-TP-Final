package controlador;

import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import modelo.Evento;
import modelo.Ficha;
import modelo.IRemotePartida;
import modelo.Jugador;
import modelo.Mesa;
import vista.IVista;

import java.rmi.RemoteException;
import java.util.ArrayList;

public class Controlador implements IControladorRemoto {
    private IRemotePartida partida;
    private IVista vista;
    private String nombre;

    public Controlador(IVista vista) {
        this.vista = vista;
    }

    @Override
    public <T extends IObservableRemoto> void setModeloRemoto(T modeloRemoto) throws RemoteException {
        this.partida = (IRemotePartida) modeloRemoto;
    }

    public boolean unirse(String nombre) {
        this.nombre = nombre;
        try {
            if (partida.agregarJugador(nombre)) {
                return true;
            }
            vista.mostrarError("No pudiste entrar: el nombre ya está usado, la mesa está llena o hay una partida en curso.");
        } catch (RemoteException e) {
            errorDeConexion();
        }
        this.nombre = null;
        return false;
    }

    public void salir() {
        try {
            partida.cerrar(this, nombre);
        } catch (RemoteException e) {
            System.out.println("No se pudo avisar al servidor");
        }
        System.exit(0);
    }

    public void empezarPartida() {
        try {
            if (!partida.iniciarPartida()) {
                vista.mostrarError("Hacen falta al menos 2 jugadores para empezar.");
            }
        } catch (RemoteException e) {
            errorDeConexion();
        }
    }

    public void jugarFicha(int indiceFicha, boolean izquierda) {
        try {
            if (!partida.jugarFicha(nombre, indiceFicha, izquierda)) {
                vista.mostrarError("Esa ficha no se puede poner ahí.");
            }
        } catch (RemoteException e) {
            errorDeConexion();
        }
    }

    public void robarFicha() {
        try {
            if (!partida.robarFicha(nombre)) {
                vista.mostrarError("No podés robar: tenés fichas para jugar o el pozo está vacío.");
            }
        } catch (RemoteException e) {
            errorDeConexion();
        }
    }

    public void pasarTurno() {
        try {
            if (!partida.pasarTurno(nombre)) {
                vista.mostrarError("No podés pasar: tenés fichas para jugar o todavía quedan fichas en el pozo.");
            }
        } catch (RemoteException e) {
            errorDeConexion();
        }
    }

    public void guardarPartida() {
        try {
            partida.guardarPartida(nombre);
        } catch (RemoteException e) {
            errorDeConexion();
        }
    }

    public String getNombre() {
        return nombre;
    }

    public Mesa getMesa() {
        try {
            return partida.getMesa();
        } catch (RemoteException e) {
            return new Mesa();
        }
    }

    public ArrayList<Jugador> getJugadores() {
        try {
            return partida.getJugadores();
        } catch (RemoteException e) {
            return new ArrayList<>();
        }
    }

    public ArrayList<Ficha> getMisFichas() {
        for (Jugador j : getJugadores()) {
            if (j.getNombre().equalsIgnoreCase(nombre)) {
                return j.getFichasJugador();
            }
        }
        return new ArrayList<>();
    }

    public String getNombreTurno() {
        try {
            return partida.getNombreTurno();
        } catch (RemoteException e) {
            return "";
        }
    }

    public boolean esMiTurno() {
        return getNombreTurno().equalsIgnoreCase(nombre);
    }

    public int getCantidadPozo() {
        try {
            return partida.getCantidadPozo();
        } catch (RemoteException e) {
            return 0;
        }
    }

    public String getGanador() {
        try {
            return partida.getGanador();
        } catch (RemoteException e) {
            return null;
        }
    }

    public ArrayList<String> getRanking() {
        try {
            return partida.getRanking();
        } catch (RemoteException e) {
            return new ArrayList<>();
        }
    }

    @Override
    public void actualizar(IObservableRemoto modelo, Object cambio) throws RemoteException {
        if (nombre == null || !(cambio instanceof Evento)) {
            return;
        }
        vista.mostrarMensaje(partida.getUltimoMensaje());
        switch ((Evento) cambio) {
            case CAMBIO_JUGADORES:
                if (partida.isIniciada() && !partida.isTerminada()) {
                    vista.mostrarPartida();
                } else {
                    vista.mostrarSala();
                }
                break;
            case INICIO_PARTIDA:
            case CAMBIO_TURNO:
                vista.mostrarPartida();
                break;
            case FIN_PARTIDA:
                vista.mostrarFin();
                break;
            case PARTIDA_GUARDADA:
                vista.mostrarPartidaGuardada();
                break;
        }
    }

    private void errorDeConexion() {
        vista.mostrarError("Se perdió la conexión con el servidor.");
    }
}
