package com.mathdefenders.vista;

import com.mathdefenders.modelo.Jugador;
import com.mathdefenders.modelo.NivelDificultad;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Pantalla del menú principal de MathDefenders: Torre de Cálculo diseñada según
 * los mockups oficiales del proyecto. Presenta el banner institucional, la
 * configuración de jugador y nivel mediante botones de radio, y el panel de
 * acciones principales.
 *
 * @author Javier Buitrago Flórez
 * @version 2.0
 */
public class VistaMenu extends VBox {

    /**
     * Campo de texto para ingresar o modificar el nombre del jugador.
     */
    private final TextField campoNombreJugador;

    /**
     * Grupo exclusivo de selección para los tres niveles de dificultad.
     */
    private final ToggleGroup grupoNiveles;

    /**
     * Mapa de botones de radio asociados a cada constante de {@link NivelDificultad}.
     */
    private final Map<NivelDificultad, RadioButton> botonesNivel;

    /**
     * Etiqueta informativa para mensajes de validación o estado del jugador.
     */
    private final Label etiquetaEstado;

    /**
     * Botón para abrir la tabla histórica de puntajes.
     */
    private final Button botonTablaPuntajes;

    /**
     * Nivel de dificultad seleccionado actualmente en los controles de radio.
     */
    private NivelDificultad nivelSeleccionado;

    /**
     * Construye la pantalla del menú principal vinculando las acciones al controlador.
     *
     * @param alActualizarAlias acción invocada cuando el usuario confirma o cambia el nombre del jugador.
     * @param alIniciarPartida acción invocada con el nombre actual y el nivel seleccionado al iniciar partida.
     * @param alVerReglas acción invocada al pulsar el botón de cómo jugar y reglas.
     * @param alVerPuntajes acción invocada al abrir la tabla histórica de puntajes.
     * @param alSalirJuego acción invocada al presionar el botón para cerrar la aplicación.
     */
    public VistaMenu(
            Consumer<String> alActualizarAlias,
            BiConsumer<String, NivelDificultad> alIniciarPartida,
            Runnable alVerReglas,
            Runnable alVerPuntajes,
            Runnable alSalirJuego) {
        this.campoNombreJugador = new TextField();
        this.grupoNiveles = new ToggleGroup();
        this.botonesNivel = new EnumMap<>(NivelDificultad.class);
        this.etiquetaEstado = new Label();
        this.botonTablaPuntajes = new Button("TABLA DE PUNTAJES");
        this.nivelSeleccionado = NivelDificultad.BASICO;

        setSpacing(24);
        setPadding(new Insets(26, 40, 28, 40));
        setAlignment(Pos.TOP_CENTER);

        VBox banner = crearBannerPrincipal();
        HBox cuerpo = crearPanelesPrincipales(
                alActualizarAlias,
                alIniciarPartida,
                alVerReglas,
                alVerPuntajes,
                alSalirJuego);

        getChildren().addAll(banner, cuerpo);
    }

    /**
     * Construye el encabezado azul marino superior con el título y subtítulo del juego.
     *
     * @return contenedor vertical del banner principal.
     */
    private VBox crearBannerPrincipal() {
        Label titulo = new Label("MATHDEFENDERS: TORRE DE CÁLCULO");
        titulo.getStyleClass().add("titulo-banner");

        Label subtitulo = new Label("Defiende la base resolviendo desafíos matemáticos");
        subtitulo.getStyleClass().add("subtitulo-banner");

        VBox banner = new VBox(8, titulo, subtitulo);
        banner.setAlignment(Pos.CENTER);
        banner.setMaxWidth(920);
        banner.getStyleClass().add("banner-menu");
        return banner;
    }

    /**
     * Construye las dos tarjetas principales: Configuración de la Partida y Acciones.
     *
     * @param alActualizarAlias acción al confirmar un cambio de alias.
     * @param alIniciarPartida acción al presionar el botón de iniciar partida.
     * @param alVerReglas acción al consultar las reglas del juego.
     * @param alVerPuntajes acción al abrir el ranking histórico.
     * @param alSalirJuego acción al salir de la aplicación.
     * @return contenedor horizontal con ambas tarjetas.
     */
    private HBox crearPanelesPrincipales(
            Consumer<String> alActualizarAlias,
            BiConsumer<String, NivelDificultad> alIniciarPartida,
            Runnable alVerReglas,
            Runnable alVerPuntajes,
            Runnable alSalirJuego) {
        VBox tarjetaConfiguracion = crearTarjetaConfiguracion(alActualizarAlias);
        VBox tarjetaAcciones = crearTarjetaAcciones(
                alIniciarPartida,
                alVerReglas,
                alVerPuntajes,
                alSalirJuego);

        HBox.setHgrow(tarjetaConfiguracion, Priority.ALWAYS);

        HBox cuerpo = new HBox(24, tarjetaConfiguracion, tarjetaAcciones);
        cuerpo.setAlignment(Pos.TOP_CENTER);
        cuerpo.setMaxWidth(920);
        return cuerpo;
    }

    /**
     * Construye la tarjeta izquierda de configuración del jugador y dificultad.
     *
     * @param alActualizarAlias acción invocada al confirmar el alias con Enter o al perder el foco.
     * @return tarjeta vertical de configuración.
     */
    private VBox crearTarjetaConfiguracion(Consumer<String> alActualizarAlias) {
        Label titulo = new Label("Configuración de la Partida");
        titulo.getStyleClass().add("titulo-panel");

        Label etiquetaNombre = new Label("Nombre del Jugador:");
        etiquetaNombre.getStyleClass().add("etiqueta-campo");

        campoNombreJugador.setPromptText("Escribe tu nombre...");
        campoNombreJugador.getStyleClass().add("campo-jugador");
        campoNombreJugador.setOnAction(evento -> alActualizarAlias.accept(campoNombreJugador.getText()));
        campoNombreJugador.focusedProperty().addListener((obs, teniaFoco, tieneFoco) -> {
            if (!tieneFoco && campoNombreJugador.getText() != null && !campoNombreJugador.getText().trim().isEmpty()) {
                alActualizarAlias.accept(campoNombreJugador.getText());
            }
        });

        Label etiquetaNivel = new Label("Nivel de Dificultad:");
        etiquetaNivel.getStyleClass().add("etiqueta-campo");
        VBox.setMargin(etiquetaNivel, new Insets(8, 0, 0, 0));

        VBox listaNiveles = new VBox(10);
        for (NivelDificultad nivel : NivelDificultad.values()) {
            RadioButton radio = new RadioButton(obtenerEtiquetaNivel(nivel, true));
            radio.setToggleGroup(grupoNiveles);
            radio.setMaxWidth(Double.MAX_VALUE);
            radio.getStyleClass().add("opcion-nivel");
            radio.setOnAction(evento -> {
                nivelSeleccionado = nivel;
                actualizarEstilosRadios();
            });
            botonesNivel.put(nivel, radio);
            listaNiveles.getChildren().add(radio);
        }

        etiquetaEstado.getStyleClass().add("texto-secundario");
        etiquetaEstado.setWrapText(true);

        VBox tarjeta = new VBox(12,
                titulo,
                etiquetaNombre,
                campoNombreJugador,
                etiquetaNivel,
                listaNiveles,
                etiquetaEstado);
        tarjeta.getStyleClass().add("tarjeta-blanca");
        tarjeta.setPrefWidth(540);
        return tarjeta;
    }

    /**
     * Construye la tarjeta derecha con los cuatro botones principales de acción.
     *
     * @param alIniciarPartida acción para comenzar el juego.
     * @param alVerReglas acción para mostrar las reglas.
     * @param alVerPuntajes acción para ver la tabla de puntajes.
     * @param alSalirJuego acción para cerrar la ventana.
     * @return tarjeta vertical de acciones.
     */
    private VBox crearTarjetaAcciones(
            BiConsumer<String, NivelDificultad> alIniciarPartida,
            Runnable alVerReglas,
            Runnable alVerPuntajes,
            Runnable alSalirJuego) {
        Label titulo = new Label("Acciones");
        titulo.getStyleClass().add("titulo-panel");

        Button botonIniciar = new Button("INICIAR PARTIDA");
        botonIniciar.getStyleClass().add("boton-azul-claro");
        botonIniciar.setMaxWidth(Double.MAX_VALUE);
        botonIniciar.setOnAction(evento -> alIniciarPartida.accept(
                campoNombreJugador.getText(),
                nivelSeleccionado));

        Button botonReglas = new Button("CÓMO JUGAR / REGLAS");
        botonReglas.getStyleClass().add("boton-azul-oscuro");
        botonReglas.setMaxWidth(Double.MAX_VALUE);
        botonReglas.setOnAction(evento -> alVerReglas.run());

        botonTablaPuntajes.getStyleClass().add("boton-azul-suave");
        botonTablaPuntajes.setMaxWidth(Double.MAX_VALUE);
        botonTablaPuntajes.setOnAction(evento -> alVerPuntajes.run());

        Button botonSalir = new Button("SALIR DEL JUEGO");
        botonSalir.getStyleClass().add("boton-salir");
        botonSalir.setMaxWidth(Double.MAX_VALUE);
        botonSalir.setOnAction(evento -> alSalirJuego.run());

        VBox tarjeta = new VBox(14, titulo, botonIniciar, botonReglas, botonTablaPuntajes, botonSalir);
        tarjeta.setAlignment(Pos.TOP_CENTER);
        tarjeta.getStyleClass().add("tarjeta-blanca");
        tarjeta.setPrefWidth(340);
        return tarjeta;
    }

    /**
     * Refresca la pantalla del menú con el perfil del jugador, niveles desbloqueados
     * y cantidad de registros disponibles en la tabla de puntajes.
     *
     * @param jugador jugador actualmente seleccionado.
     * @param cantidadRegistros cantidad de puntajes almacenados en el ranking.
     * @param mensaje texto informativo u observación de validación para el usuario.
     */
    public void actualizar(Jugador jugador, int cantidadRegistros, String mensaje) {
        campoNombreJugador.setText(jugador.obtenerAlias());
        botonTablaPuntajes.setText(cantidadRegistros > 0
                ? "TABLA DE PUNTAJES (" + cantidadRegistros + ")"
                : "TABLA DE PUNTAJES");
        etiquetaEstado.setText(mensaje == null ? "" : mensaje);

        if (!jugador.tieneNivelDesbloqueado(nivelSeleccionado)) {
            nivelSeleccionado = NivelDificultad.BASICO;
        }

        for (NivelDificultad nivel : NivelDificultad.values()) {
            boolean desbloqueado = jugador.tieneNivelDesbloqueado(nivel);
            RadioButton radio = botonesNivel.get(nivel);
            radio.setText(obtenerEtiquetaNivel(nivel, desbloqueado));
            radio.setDisable(!desbloqueado);
            radio.setSelected(nivel == nivelSeleccionado && desbloqueado);
        }
        actualizarEstilosRadios();
    }

    /**
     * Actualiza las clases CSS de los tres botones de radio según su estado de selección y bloqueo.
     */
    private void actualizarEstilosRadios() {
        for (Map.Entry<NivelDificultad, RadioButton> entrada : botonesNivel.entrySet()) {
            RadioButton radio = entrada.getValue();
            radio.getStyleClass().removeAll(
                    "opcion-nivel",
                    "opcion-nivel-seleccionada",
                    "opcion-nivel-bloqueada");
            if (radio.isDisabled()) {
                radio.getStyleClass().add("opcion-nivel-bloqueada");
            } else if (radio.isSelected()) {
                radio.getStyleClass().add("opcion-nivel-seleccionada");
            } else {
                radio.getStyleClass().add("opcion-nivel");
            }
        }
    }

    /**
     * Construye el texto descriptivo mostrado en cada botón de radio de dificultad.
     *
     * @param nivel nivel de dificultad correspondiente.
     * @param desbloqueado {@code true} si el jugador puede jugar este nivel.
     * @return etiqueta legible del nivel.
     */
    private static String obtenerEtiquetaNivel(NivelDificultad nivel, boolean desbloqueado) {
        String base = switch (nivel) {
            case BASICO -> "Nivel 1: Básico (Sumas y Restas)";
            case INTERMEDIO -> "Nivel 2: Intermedio (Multiplicación y División)";
            case AVANZADO -> "Nivel 3: Avanzado (Jerarquía Combinada)";
        };
        return desbloqueado ? base : base + " — Bloqueado";
    }
}
