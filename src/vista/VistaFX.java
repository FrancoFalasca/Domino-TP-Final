package vista;

import controlador.Controlador;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import modelo.Ficha;
import modelo.Jugador;
import modelo.Mesa;

import java.util.ArrayList;

public class VistaFX implements IVista {
    private Controlador controlador;
    private Stage stage;
    private Scene scene;
    private TextArea consola;

    private BorderPane pantallaJuego;
    private Label turnoLabel;
    private Label extremosLabel;
    private FlowPane mesaBox;
    private Label jugadoresLabel;
    private Label pozoLabel;
    private HBox manoBox;
    private VBox zonaInferior;
    private RadioButton izqRadio;
    private RadioButton derRadio;
    private Button robarButton;
    private Button pasarButton;

    public VistaFX() {
        Platform.startup(() -> {
            stage = new Stage();
            stage.setTitle("Dominó");
            scene = new Scene(new VBox(), 1000, 700);
            stage.setScene(scene);
            stage.setOnCloseRequest(e -> controlador.salir());

            consola = new TextArea();
            consola.setEditable(false);
            consola.setPrefRowCount(6);
        });
    }

    @Override
    public void setControlador(Controlador controlador) {
        this.controlador = controlador;
    }

    @Override
    public void iniciar() {
        Platform.runLater(() -> {
            Label titulo = new Label("Dominó");
            titulo.setFont(Font.font("SansSerif", FontWeight.BOLD, 28));

            TextField nombreText = new TextField();
            Label errorLabel = new Label();
            errorLabel.setTextFill(Color.RED);
            Button entrarButton = new Button("Entrar a la mesa");
            entrarButton.setDefaultButton(true);

            GridPane form = new GridPane();
            form.setHgap(10);
            form.setVgap(10);
            form.setAlignment(Pos.CENTER);
            form.addRow(0, new Label("Tu nombre:"), nombreText);
            form.add(entrarButton, 1, 1);

            entrarButton.setOnAction(e -> {
                String nombre = nombreText.getText().trim();
                if (nombre.isEmpty()) {
                    errorLabel.setText("Escribí tu nombre");
                    return;
                }
                errorLabel.setText("");
                controlador.unirse(nombre);
            });

            VBox pantalla = new VBox(15, titulo, form, errorLabel);
            pantalla.setAlignment(Pos.CENTER);
            scene.setRoot(pantalla);
            stage.show();
        });
    }

    @Override
    public void mostrarSala() {
        Platform.runLater(() -> {
            Label titulo = new Label("Sala de espera");
            titulo.setFont(Font.font("SansSerif", FontWeight.BOLD, 22));

            VBox listaJugadores = new VBox(5);
            for (Jugador j : controlador.getJugadores()) {
                listaJugadores.getChildren().add(new Label("- " + j.getNombre()));
            }

            Button empezarButton = new Button("Empezar partida");
            Button salirButton = new Button("Salir");
            empezarButton.setOnAction(e -> controlador.empezarPartida());
            salirButton.setOnAction(e -> controlador.salir());

            VBox sala = new VBox(10);
            sala.setPadding(new Insets(20));
            sala.getChildren().addAll(titulo, new Label("Jugás como: " + controlador.getNombre()),
                    new Label("Jugadores en la mesa (de 2 a 4):"), listaJugadores,
                    new HBox(10, empezarButton, salirButton), crearRanking(), new Label("Mensajes"), consola);
            scene.setRoot(sala);
        });
    }

    @Override
    public void mostrarPartida() {
        Platform.runLater(() -> {
            if (pantallaJuego == null) {
                crearPantallaJuego();
            }
            if (!zonaInferior.getChildren().contains(consola)) {
                zonaInferior.getChildren().add(consola);
            }
            scene.setRoot(pantallaJuego);
            actualizarPantallaJuego();
        });
    }

    private void crearPantallaJuego() {
        pantallaJuego = new BorderPane();

        turnoLabel = new Label();
        turnoLabel.setFont(Font.font("SansSerif", FontWeight.BOLD, 18));
        extremosLabel = new Label();
        extremosLabel.setFont(Font.font("SansSerif", FontWeight.NORMAL, 15));
        VBox top = new VBox(4, turnoLabel, extremosLabel);
        top.setPadding(new Insets(8, 12, 8, 12));
        pantallaJuego.setTop(top);

        mesaBox = new FlowPane(8, 12);
        mesaBox.setPadding(new Insets(16));
        mesaBox.setAlignment(Pos.CENTER);
        mesaBox.setStyle("-fx-background-color: #35654d;");
        ScrollPane mesaScroll = new ScrollPane(mesaBox);
        mesaScroll.setFitToWidth(true);
        mesaScroll.setFitToHeight(true);
        BorderPane.setMargin(mesaScroll, new Insets(0, 0, 0, 12));
        pantallaJuego.setCenter(mesaScroll);

        jugadoresLabel = new Label();
        pozoLabel = new Label();
        ToggleGroup ladoGroup = new ToggleGroup();
        izqRadio = new RadioButton("Izquierda");
        derRadio = new RadioButton("Derecha");
        izqRadio.setToggleGroup(ladoGroup);
        derRadio.setToggleGroup(ladoGroup);
        izqRadio.setSelected(true);
        robarButton = new Button("Robar del pozo");
        pasarButton = new Button("Pasar turno");
        Button guardarButton = new Button("Guardar y salir");
        Button salirButton = new Button("Salir");
        robarButton.setOnAction(e -> controlador.robarFicha());
        pasarButton.setOnAction(e -> controlador.pasarTurno());
        guardarButton.setOnAction(e -> controlador.guardarPartida());
        salirButton.setOnAction(e -> controlador.salir());

        Label jugadoresHeader = new Label("Jugadores");
        jugadoresHeader.setFont(Font.font("SansSerif", FontWeight.BOLD, 14));
        Label ladoHeader = new Label("Si la ficha entra de los dos lados:");
        VBox rightBox = new VBox(10, jugadoresHeader, jugadoresLabel, pozoLabel, ladoHeader,
                new HBox(10, izqRadio, derRadio), robarButton, pasarButton, guardarButton, salirButton);
        rightBox.setPadding(new Insets(0, 12, 12, 12));
        rightBox.setPrefWidth(230);
        pantallaJuego.setRight(rightBox);

        Label manoHeader = new Label("Tus fichas (hacé clic en una para jugarla)");
        manoHeader.setFont(Font.font("SansSerif", FontWeight.BOLD, 14));
        manoBox = new HBox(8);
        manoBox.setPadding(new Insets(6));
        ScrollPane manoScroll = new ScrollPane(manoBox);
        manoScroll.setPrefHeight(80);
        zonaInferior = new VBox(6, manoHeader, manoScroll);
        zonaInferior.setPadding(new Insets(8, 12, 12, 12));
        pantallaJuego.setBottom(zonaInferior);
    }

    private void actualizarPantallaJuego() {
        Mesa mesa = controlador.getMesa();
        boolean miTurno = controlador.esMiTurno();

        if (miTurno) {
            turnoLabel.setText("Es tu turno, " + controlador.getNombre());
        } else {
            turnoLabel.setText("Turno de: " + controlador.getNombreTurno());
        }
        if (mesa.mesaVacia()) {
            extremosLabel.setText("La mesa está vacía");
        } else {
            extremosLabel.setText("Extremos: " + mesa.getExtremoIzquierda() + " - " + mesa.getExtremoDerecha());
        }

        mesaBox.getChildren().clear();
        for (Ficha f : mesa.getFichasEnMesa()) {
            mesaBox.getChildren().add(crearFichaNode(f, 80, 44));
        }

        String texto = "";
        for (Jugador j : controlador.getJugadores()) {
            texto += j.getNombre() + ": " + j.cantidadFichasJugador() + " fichas\n";
        }
        jugadoresLabel.setText(texto);
        pozoLabel.setText("Fichas en el pozo: " + controlador.getCantidadPozo());

        manoBox.getChildren().clear();
        ArrayList<Ficha> fichas = controlador.getMisFichas();
        boolean tengoJugadas = false;
        for (int i = 0; i < fichas.size(); i++) {
            Ficha ficha = fichas.get(i);
            int indice = i;
            boolean entra = mesa.puedePonerPorIzquierda(ficha) || mesa.puedePonerPorDerecha(ficha);
            if (entra) tengoJugadas = true;

            Button fichaButton = new Button();
            fichaButton.setGraphic(crearFichaNode(ficha, 70, 38));
            fichaButton.setDisable(!miTurno || !entra);
            fichaButton.setOnAction(e -> jugarFicha(indice, ficha, mesa));
            manoBox.getChildren().add(fichaButton);
        }

        int pozo = controlador.getCantidadPozo();
        robarButton.setDisable(!miTurno || tengoJugadas || pozo == 0);
        pasarButton.setDisable(!miTurno || tengoJugadas || pozo > 0);
    }

    private void jugarFicha(int indice, Ficha ficha, Mesa mesa) {
        boolean izquierda = mesa.puedePonerPorIzquierda(ficha);
        boolean derecha = mesa.puedePonerPorDerecha(ficha);
        if (izquierda && derecha) {
            izquierda = izqRadio.isSelected();
        }
        controlador.jugarFicha(indice, izquierda);
    }

    @Override
    public void mostrarFin() {
        Platform.runLater(() -> {
            String ganador = controlador.getGanador();
            Label titulo = new Label(ganador == null ? "¡Empate!" : "¡Ganó " + ganador + "!");
            titulo.setFont(Font.font("SansSerif", FontWeight.BOLD, 26));

            Button otraButton = new Button("Jugar otra vez");
            Button salirButton = new Button("Salir");
            otraButton.setOnAction(e -> controlador.empezarPartida());
            salirButton.setOnAction(e -> controlador.salir());

            VBox fin = new VBox(12, titulo, crearRanking(), new HBox(10, otraButton, salirButton),
                    new Label("Mensajes"), consola);
            fin.setPadding(new Insets(20));
            scene.setRoot(fin);
        });
    }

    @Override
    public void mostrarPartidaGuardada() {
        Platform.runLater(() -> {
            Label titulo = new Label("Partida guardada");
            titulo.setFont(Font.font("SansSerif", FontWeight.BOLD, 22));
            Label explicacion = new Label("Para seguirla, abrí el juego otra vez y entrá con el mismo nombre.");
            Button salirButton = new Button("Salir");
            salirButton.setOnAction(e -> controlador.salir());

            VBox pantalla = new VBox(15, titulo, explicacion, salirButton);
            pantalla.setAlignment(Pos.CENTER);
            scene.setRoot(pantalla);
        });
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Platform.runLater(() -> consola.appendText(mensaje + "\n"));
    }

    @Override
    public void mostrarError(String error) {
        Platform.runLater(() -> {
            Alert a = new Alert(Alert.AlertType.WARNING);
            a.setTitle("Dominó");
            a.setHeaderText(null);
            a.setContentText(error);
            a.initOwner(stage);
            a.show();
        });
    }

    private VBox crearRanking() {
        Label header = new Label("Mejores jugadores");
        header.setFont(Font.font("SansSerif", FontWeight.BOLD, 14));
        VBox box = new VBox(4, header);
        ArrayList<String> ranking = controlador.getRanking();
        if (ranking.isEmpty()) {
            box.getChildren().add(new Label("Todavía no terminó ninguna partida."));
        }
        for (String linea : ranking) {
            box.getChildren().add(new Label(linea));
        }
        return box;
    }

    private Pane crearFichaNode(Ficha f, double w, double h) {
        double halfW = w / 2.0;
        Pane tile = new Pane();
        tile.setMinSize(w, h);
        tile.setPrefSize(w, h);
        tile.setMaxSize(w, h);
        Rectangle bg = new Rectangle(0, 0, w, h);
        bg.setFill(Color.WHITE);
        bg.setStroke(Color.web("#222"));
        bg.setStrokeWidth(Math.max(1.2, 1.8 * (h / 70.0)));
        bg.setStrokeType(StrokeType.INSIDE);
        bg.setArcWidth(Math.max(8, 12 * (h / 70.0)));
        bg.setArcHeight(Math.max(8, 12 * (h / 70.0)));
        Line mid = new Line(halfW, 4 * (h / 70.0), halfW, h - 4 * (h / 70.0));
        mid.setStroke(Color.web("#999"));
        mid.setStrokeWidth(Math.max(1.0, 1.4 * (h / 70.0)));
        Pane left = crearPips(f.getIzquierdo(), 0, halfW, h);
        Pane right = crearPips(f.getDerecho(), halfW, halfW, h);
        tile.getChildren().addAll(bg);
        tile.getChildren().addAll(left.getChildren());
        tile.getChildren().addAll(right.getChildren());
        tile.getChildren().addAll(mid);
        tile.setClip(new Rectangle(0, 0, w, h));
        tile.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.18), 4, 0.22, 0, 1);");
        return tile;
    }

    private Pane crearPips(int n, double ox, double w, double h) {
        Pane pane = new Pane();
        double r = Math.max(3.2, 5.5 * (h / 70.0));
        double x1 = ox + w * 0.25;
        double x2 = ox + w * 0.5;
        double x3 = ox + w * 0.75;
        double y1 = h * 0.25;
        double y2 = h * 0.5;
        double y3 = h * 0.75;
        ArrayList<Circle> cs = new ArrayList<>();
        switch (n) {
            case 0:
                break;
            case 1:
                cs.add(new Circle(x2, y2, r));
                break;
            case 2:
                cs.add(new Circle(x1, y1, r));
                cs.add(new Circle(x3, y3, r));
                break;
            case 3:
                cs.add(new Circle(x1, y1, r));
                cs.add(new Circle(x2, y2, r));
                cs.add(new Circle(x3, y3, r));
                break;
            case 4:
                cs.add(new Circle(x1, y1, r));
                cs.add(new Circle(x3, y1, r));
                cs.add(new Circle(x1, y3, r));
                cs.add(new Circle(x3, y3, r));
                break;
            case 5:
                cs.add(new Circle(x1, y1, r));
                cs.add(new Circle(x3, y1, r));
                cs.add(new Circle(x2, y2, r));
                cs.add(new Circle(x1, y3, r));
                cs.add(new Circle(x3, y3, r));
                break;
            case 6:
                cs.add(new Circle(x1, y1, r));
                cs.add(new Circle(x1, y2, r));
                cs.add(new Circle(x1, y3, r));
                cs.add(new Circle(x3, y1, r));
                cs.add(new Circle(x3, y2, r));
                cs.add(new Circle(x3, y3, r));
                break;
            default:
                cs.add(new Circle(x2, y2, r));
                break;
        }
        for (Circle c : cs) {
            c.setFill(Color.web("#111"));
        }
        pane.getChildren().addAll(cs);
        return pane;
    }
}
