package com.mathdefenders.controlador;

import java.net.URL;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import com.mathdefenders.modelo.GestorPuntajes;
import com.mathdefenders.modelo.Jugador;
import com.mathdefenders.modelo.NivelDificultad;
import com.mathdefenders.modelo.Partida;
import com.mathdefenders.modelo.ResultadoRonda;
import com.mathdefenders.modelo.ResumenPartida;
import com.mathdefenders.vista.VistaMenu;
import com.mathdefenders.vista.VistaPartida;
import com.mathdefenders.vista.VistaRanking;
import com.mathdefenders.vista.VistaResumen;

import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Controlador principal MVC de MathDefenders: Torre de Cálculo. Conecta las
 * vistas JavaFX con las entidades del paquete {@code com.mathdefenders.modelo},
 * administrando perfiles de jugador, inicio de partidas, temporizador por ronda,
 * diálogo de reglas, transiciones de pantalla y tabla histórica de puntajes.
 *
 * @author Javier Buitrago Florez
 * @version 2.0
 */
public class ControladorJuego {

    /**
     * Ancho inicial en píxeles de la ventana principal del juego.
     */
    private static final double ANCHO_VENTANA = 1000;

    /**
     * Alto inicial en píxeles de la ventana principal del juego.
     */
    private static final double ALTO_VENTANA = 640;

    /**
     * Duración en milisegundos de la pausa visual de retroalimentación entre rondas.
     */
    private static final double PAUSA_RETROALIMENTACION_MS = 950;

    /**
     * Alias inicial precargado en el campo de texto del menú principal.
     */
    private static final String ALIAS_INICIAL = "Jugador Nuevo";

    /**
     * Ruta del archivo CSS cargado desde los recursos del proyecto.
     */
    private static final String RUTA_CSS = "/com/mathdefenders/vista/estilos.css";

    /**
     * Ventana principal de JavaFX controlada por esta instancia.
     */
    private final Stage escenario;

    /**
     * Gestor histórico de puntajes compartido durante toda la sesión.
     */
    private final GestorPuntajes gestorPuntajes;

    /**
     * Mapa de jugadores en memoria por alias en minúsculas para conservar sus niveles desbloqueados.
     */
    private final Map<String, Jugador> jugadoresRegistrados;

    /**
     * Vista del menú principal y configuración de partida.
     */
    private final VistaMenu vistaMenu;

    /**
     * Vista interactiva de una partida en curso.
     */
    private final VistaPartida vistaPartida;

    /**
     * Vista de resultados finales y estadísticas.
     */
    private final VistaResumen vistaResumen;

    /**
     * Vista de la tabla histórica de puntajes.
     */
    private final VistaRanking vistaRanking;

    /**
     * Escena principal sobre la cual se intercambian las distintas vistas.
     */
    private Scene escena;

    /**
     * Jugador actualmente activo en la sesión.
     */
    private Jugador jugadorActual;

    /**
     * Partida en curso o recién finalizada.
     */
    private Partida partidaActual;

    /**
     * Temporizador por segundos de la ronda activa.
     */
    private Timeline temporizadorRonda;

    /**
     * Pausa breve para mostrar retroalimentación antes de cargar la siguiente ronda.
     */
    private PauseTransition pausaTransicion;

    /**
     * Segundos restantes en el temporizador de la ronda actual.
     */
    private int segundosRestantes;

    /**
     * Indica si la vista está mostrando retroalimentación y bloqueando entradas.
     */
    private boolean esperandoSiguienteRonda;

    /**
     * Construye el controlador principal y prepara las cuatro vistas de la aplicación.
     *
     * @param escenario ventana principal provista por JavaFX.
     */
    public ControladorJuego(Stage escenario) {
        this.escenario = escenario;
        this.gestorPuntajes = new GestorPuntajes();
        this.jugadoresRegistrados = new HashMap<>();

        this.jugadorActual = new Jugador(ALIAS_INICIAL);
        this.jugadoresRegistrados.put(ALIAS_INICIAL.toLowerCase(Locale.ROOT), this.jugadorActual);

        this.vistaMenu = new VistaMenu(
                this::cambiarJugador,
                this::iniciarPartidaDesdeMenu,
                this::mostrarReglas,
                this::mostrarRanking,
                this::salirDelJuego);

        this.vistaPartida = new VistaPartida(
                this::responderPorIndice,
                this::volverAlMenu);
        this.vistaResumen = new VistaResumen(
                this::iniciarPartida,
                this::mostrarRanking,
                this::volverAlMenu);
        this.vistaRanking = new VistaRanking(this::volverAlMenu);
    }

    /**
     * Configura la escena, aplica los estilos visuales y abre el menú principal.
     */
    public void iniciar() {
        vistaMenu.actualizar(
                jugadorActual,
                gestorPuntajes.obtenerCantidadRegistros(),
                "Gana el Nivel 1 para desbloquear Intermedio y luego Avanzado.");

        escena = new Scene(vistaMenu, ANCHO_VENTANA, ALTO_VENTANA);
        URL recursoCss = getClass().getResource(RUTA_CSS);
        if (recursoCss != null) {
            escena.getStylesheets().add(recursoCss.toExternalForm());
        }
        escena.addEventFilter(KeyEvent.KEY_PRESSED, this::manejarAtajoTeclado);

        escenario.setTitle("MathDefenders: Torre de Cálculo (Menú Principal)");
        escenario.setMinWidth(940);
        escenario.setMinHeight(600);
        escenario.setScene(escena);
        escenario.setOnCloseRequest(evento -> detenerAnimaciones());
        escenario.show();
    }

    /**
     * Cambia o registra el perfil del jugador correspondiente al alias ingresado.
     *
     * @param aliasIngresado texto ingresado en el campo de nombre del jugador.
     * @return {@code true} si el alias es válido; {@code false} si estaba vacío.
     */
    private boolean actualizarPerfilJugador(String aliasIngresado) {
        if (aliasIngresado == null || aliasIngresado.trim().isEmpty()) {
            vistaMenu.actualizar(
                    jugadorActual,
                    gestorPuntajes.obtenerCantidadRegistros(),
                    "El nombre del jugador no puede estar vacío.");
            return false;
        }
        String aliasLimpio = aliasIngresado.trim();
        String clave = aliasLimpio.toLowerCase(Locale.ROOT);
        Jugador seleccionado = jugadoresRegistrados.computeIfAbsent(clave, ignorada -> new Jugador(aliasLimpio));
        seleccionado.establecerAlias(aliasLimpio);
        this.jugadorActual = seleccionado;
        return true;
    }

    /**
     * Actualiza el jugador activo desde el campo de texto y refresca el menú.
     *
     * @param aliasIngresado alias escrito por el usuario.
     */
    private void cambiarJugador(String aliasIngresado) {
        if (actualizarPerfilJugador(aliasIngresado)) {
            vistaMenu.actualizar(
                    jugadorActual,
                    gestorPuntajes.obtenerCantidadRegistros(),
                    "Perfil activo: " + jugadorActual.obtenerAlias()
                            + " (mejor global: " + jugadorActual.obtenerPuntajeMaximoGlobal() + " pts).");
        }
    }

    /**
     * Valida el nombre del jugador en el menú y arranca una partida en el nivel elegido.
     *
     * @param aliasIngresado nombre actual escrito en el campo de texto.
     * @param nivel nivel de dificultad seleccionado en los botones de radio.
     */
    private void iniciarPartidaDesdeMenu(String aliasIngresado, NivelDificultad nivel) {
        if (!actualizarPerfilJugador(aliasIngresado)) {
            return;
        }
        iniciarPartida(nivel);
    }

    /**
     * Inicia una nueva partida en el nivel indicado si el jugador lo tiene desbloqueado.
     *
     * @param nivel nivel de dificultad seleccionado.
     */
    private void iniciarPartida(NivelDificultad nivel) {
        detenerAnimaciones();
        if (!jugadorActual.tieneNivelDesbloqueado(nivel)) {
            vistaMenu.actualizar(
                    jugadorActual,
                    gestorPuntajes.obtenerCantidadRegistros(),
                    "Debes completar el nivel anterior para desbloquear " + nivel.obtenerNombreVisible() + ".");
            return;
        }

        this.partidaActual = new Partida(jugadorActual, nivel);
        this.esperandoSiguienteRonda = false;
        escenario.setTitle("MathDefenders: Partida en Curso");
        escena.setRoot(vistaPartida);
        cargarRondaActual();
    }

    /**
     * Muestra en pantalla el reto activo e inicia la cuenta regresiva de la ronda.
     */
    private void cargarRondaActual() {
        esperandoSiguienteRonda = false;
        vistaPartida.mostrarEstadoPartida(partidaActual);
        iniciarTemporizadorRonda();
    }

    /**
     * Inicia el temporizador por segundos de la ronda actual según el nivel.
     */
    private void iniciarTemporizadorRonda() {
        detenerTemporizador();
        int totalSegundos = partidaActual.obtenerNivel().obtenerTiempoSugeridoSegundos();
        segundosRestantes = totalSegundos;
        vistaPartida.actualizarTemporizador(segundosRestantes, totalSegundos);

        temporizadorRonda = new Timeline(new KeyFrame(Duration.seconds(1), evento -> {
            segundosRestantes--;
            vistaPartida.actualizarTemporizador(segundosRestantes, totalSegundos);
            if (segundosRestantes <= 0) {
                manejarTiempoAgotado();
            }
        }));
        temporizadorRonda.setCycleCount(totalSegundos);
        temporizadorRonda.playFromStart();
    }

    /**
     * Evalúa la opción seleccionada por el jugador (índice 0 a 3).
     *
     * @param indiceOpcion índice del botón presionado.
     */
    private void responderPorIndice(int indiceOpcion) {
        if (esperandoSiguienteRonda || partidaActual == null || partidaActual.estaFinalizada()) {
            return;
        }
        esperandoSiguienteRonda = true;
        detenerTemporizador();

        ResultadoRonda resultado = partidaActual.responderPorIndice(indiceOpcion);
        vistaPartida.mostrarResultadoRonda(resultado, partidaActual, indiceOpcion);
        programarAvanceRonda();
    }

    /**
     * Registra en el modelo el vencimiento del tiempo de la ronda actual.
     */
    private void manejarTiempoAgotado() {
        if (esperandoSiguienteRonda || partidaActual == null || partidaActual.estaFinalizada()) {
            return;
        }
        esperandoSiguienteRonda = true;
        detenerTemporizador();

        ResultadoRonda resultado = partidaActual.registrarTiempoAgotado();
        vistaPartida.mostrarResultadoRonda(resultado, partidaActual, -1);
        programarAvanceRonda();
    }

    /**
     * Espera un breve instante de retroalimentación visual y avanza a la siguiente ronda o al resumen.
     */
    private void programarAvanceRonda() {
        detenerPausa();
        pausaTransicion = new PauseTransition(Duration.millis(PAUSA_RETROALIMENTACION_MS));
        pausaTransicion.setOnFinished(evento -> {
            if (partidaActual == null) {
                return;
            }
            if (partidaActual.estaFinalizada()) {
                mostrarResumen();
            } else {
                cargarRondaActual();
            }
        });
        pausaTransicion.play();
    }

    /**
     * Registra el resultado de la partida en el ranking y navega a la pantalla de resumen.
     */
    private void mostrarResumen() {
        detenerAnimaciones();
        ResumenPartida resumen = partidaActual.obtenerResumen();
        gestorPuntajes.registrarDesdeResumen(resumen);
        vistaResumen.mostrarResumen(resumen);
        escenario.setTitle("MathDefenders: Resumen de Partida y Estadísticas");
        escena.setRoot(vistaResumen);
    }

    /**
     * Regresa al menú principal deteniendo cualquier temporizador activo.
     */
    private void volverAlMenu() {
        detenerAnimaciones();
        vistaMenu.actualizar(
                jugadorActual,
                gestorPuntajes.obtenerCantidadRegistros(),
                "Perfil activo: " + jugadorActual.obtenerAlias()
                        + " (mejor global: " + jugadorActual.obtenerPuntajeMaximoGlobal() + " pts).");
        escenario.setTitle("MathDefenders: Torre de Cálculo (Menú Principal)");
        escena.setRoot(vistaMenu);
    }

    /**
     * Muestra la vista de la tabla histórica de puntajes.
     */
    private void mostrarRanking() {
        detenerAnimaciones();
        vistaRanking.actualizar(gestorPuntajes);
        escenario.setTitle("MathDefenders: Tabla de Puntajes");
        escena.setRoot(vistaRanking);
    }

    /**
     * Despliega un cuadro de diálogo informativo con las reglas oficiales del juego.
     */
    private void mostrarReglas() {
        Alert dialogo = new Alert(Alert.AlertType.INFORMATION);
        dialogo.initOwner(escenario);
        dialogo.setTitle("Cómo Jugar — Reglas de MathDefenders");
        dialogo.setHeaderText("MathDefenders: Torre de Cálculo");
        dialogo.setContentText("""
                Objetivo: Defiende la Torre Aliada superando 10 rondas matemáticas en cada nivel.

                • Vidas: Comienzas cada partida con 3 corazones (escudos). Cada error o tiempo agotado resta 1 vida.
                • Niveles y progresión:
                   - Nivel 1 (Básico): sumas y restas (1 a 50) — 100 pts base, 30 s por ronda.
                   - Nivel 2 (Intermedio): multiplicación, división exacta y combinadas (2 a 20) — 150 pts base, 25 s.
                   - Nivel 3 (Avanzado): jerarquía combinada con y sin paréntesis (2 a 30) — 200 pts base, 20 s.
                • Bono por racha: A partir de 3 aciertos seguidos recibes +50 puntos extra en cada acierto.
                • Controles: Haz clic en las opciones A-D o presiona las teclas A, B, C, D (o 1, 2, 3, 4).""");
        dialogo.showAndWait();
    }

    /**
     * Detiene animaciones activas y cierra la aplicación de forma ordenada.
     */
    private void salirDelJuego() {
        detenerAnimaciones();
        escenario.close();
        Platform.exit();
    }

    /**
     * Captura los atajos de teclado (A-D o 1-4) durante una partida en curso.
     *
     * @param evento evento de teclado recibido por la escena.
     */
    private void manejarAtajoTeclado(KeyEvent evento) {
        if (escena == null || escena.getRoot() != vistaPartida || esperandoSiguienteRonda) {
            return;
        }
        KeyCode codigo = evento.getCode();
        if (codigo == null) {
            return;
        }
        switch (codigo) {
            case A, DIGIT1, NUMPAD1 -> {
                responderPorIndice(0);
                evento.consume();
            }
            case B, DIGIT2, NUMPAD2 -> {
                responderPorIndice(1);
                evento.consume();
            }
            case C, DIGIT3, NUMPAD3 -> {
                responderPorIndice(2);
                evento.consume();
            }
            case D, DIGIT4, NUMPAD4 -> {
                responderPorIndice(3);
                evento.consume();
            }
            default -> {
            }
        }
    }

    /**
     * Detiene tanto el temporizador de ronda como cualquier pausa de transición activa.
     */
    private void detenerAnimaciones() {
        detenerTemporizador();
        detenerPausa();
    }

    /**
     * Detiene el temporizador de ronda si está en ejecución.
     */
    private void detenerTemporizador() {
        if (temporizadorRonda != null) {
            temporizadorRonda.stop();
            temporizadorRonda = null;
        }
    }

    /**
     * Detiene la pausa de retroalimentación si está en ejecución.
     */
    private void detenerPausa() {
        if (pausaTransicion != null) {
            pausaTransicion.stop();
            pausaTransicion = null;
        }
    }
}
