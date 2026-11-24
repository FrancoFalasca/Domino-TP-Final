package modelo;

import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import ar.edu.unlu.rmimvc.observer.IObservadorRemoto;

import java.rmi.RemoteException;
import java.util.ArrayList;

public interface IRemotePartida extends IObservableRemoto {
    boolean agregarJugador(String nombre) throws RemoteException;
    void cerrar(IObservadorRemoto controlador, String nombre) throws RemoteException;
    boolean iniciarPartida() throws RemoteException;
    boolean jugarFicha(String nombre, int indiceFicha, boolean izquierda) throws RemoteException;
    boolean robarFicha(String nombre) throws RemoteException;
    boolean pasarTurno(String nombre) throws RemoteException;
    void guardarPartida(String nombre) throws RemoteException;

    Mesa getMesa() throws RemoteException;
    ArrayList<Jugador> getJugadores() throws RemoteException;
    String getNombreTurno() throws RemoteException;
    int getCantidadPozo() throws RemoteException;
    boolean isIniciada() throws RemoteException;
    boolean isTerminada() throws RemoteException;
    String getGanador() throws RemoteException;
    String getUltimoMensaje() throws RemoteException;
    ArrayList<String> getRanking() throws RemoteException;
}
