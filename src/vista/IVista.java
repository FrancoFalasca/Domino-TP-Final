package vista;

import controlador.Controlador;

public interface IVista {
    void setControlador(Controlador controlador);

    void iniciar();

    void mostrarSala();

    void mostrarPartida();

    void mostrarFin();

    void mostrarPartidaGuardada();

    void mostrarMensaje(String mensaje);

    void mostrarError(String error);
}
