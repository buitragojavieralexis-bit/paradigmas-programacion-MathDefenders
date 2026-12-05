package com.mathdefenders.vista;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Consumer;

import com.mathdefenders.modelo.EstadoPartida;
import com.mathdefenders.modelo.NivelDificultad;
import com.mathdefenders.modelo.Partida;
import com.mathdefenders.modelo.ResumenPartida;
import com.mathdefenders.modelo.Torre;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Pantalla de resumen y estadísticas finales de una partida, diseñada según el
 * mockup oficial: tarjeta blanca centrada con encabezado verde (victoria) o
 * rojo (derrota), cinco filas de métricas clave y botones de continuación.
 *
 * @author Diego Bedoya Velásquez
 * @version 2.0
 */
public class VistaResumen extends VBox {

    /**
     * Contenedor superior coloreado según victoria o derrota.
     */
    private final VBox encabezadoResultado;

    /**
     * Título principal del desenlace de la misión.
     */
    private final Label etiquetaTituloResultado;

    /**
     * Subtítulo descriptivo con el nivel y resultado de la partida.
     */
    private final Label etiquetaSubtituloResultado;

    /**
     * Valor de la fila de puntaje total obtenido.
     */
    private final Label valorPuntaje;

    /**
     * Valor de la fila de operaciones resueltas correctamente y precisión.
     */
    private final Label valorOperaciones;

    /**
     * Valor de la fila de mejor racha consecutiva.
     */
    private final Label valorMejorRacha;

    /**
     * Valor de la fila de vidas restantes al finalizar.
     */
    private final Label valorVidas;

    /**
     * Valor de la fila de estado de desbloqueo de niveles.
     */
    private final Label valorDesbloqueo;

    /**
     * Botón principal azul claro para avanzar al siguiente nivel o reintentar.
     */
    private final Button botonAccionPrincipal;

    /**
     * Nivel destino asociado al botón de acción principal.
     */
    private NivelDificultad nivelDestinoPrincipal;

    /**
     * Construye la vista de resumen vinculando las acciones de navegación.
     *
     * @param alJugarNivel acción invocada para jugar el siguiente nivel o reintentar el actual.
     * @param alVerRanking acción invocada para consultar la tabla histórica de puntajes.
     * @param alVolverMenu acción invocada para regresar al menú principal.
     */
    public VistaResumen(
            Consumer<NivelDificultad> alJugarNivel,
            Runnable alVerRanking,
            Runnable alVolverMenu) {
        this.etiquetaTituloResultado = new Label();
        this.etiquetaSubtituloResultado = new Label();
        this.encabezadoResultado = new VBox(6, etiquetaTituloResultado, etiquetaSubtituloResultado);
        this.valorPuntaje = new Label();
        this.valorOperaciones = new Label();
        this.valorMejorRacha = new Label();
        this.valorVidas = new Label();
        this.valorDesbloqueo = new Label();
        this.botonAccionPrincipal = new Button("SIGUIENTE NIVEL");

        setAlignment(Pos.CENTER);
        setPadding(new Insets(28, 40, 28, 40));

        VBox tarjeta = crearTarjetaResumen(alJugarNivel, alVerRanking, alVolverMenu);
        getChildren().add(tarjeta);
    }

    /**
     * Construye la tarjeta principal de resumen con su encabezado, filas y botones.
     *
     * @param alJugarNivel acción para iniciar partida en el nivel destino.
     * @param alVerRanking acción para abrir el ranking.
     * @param alVolverMenu acción para volver al menú principal.
     * @return contenedor vertical estilizado como tarjeta centrada.
     */
    private VBox crearTarjetaResumen(
            Consumer<NivelDificultad> alJugarNivel,
            Runnable alVerRanking,
            Runnable alVolverMenu) {
        etiquetaTituloResultado.getStyleClass().add("titulo-banner");
        etiquetaSubtituloResultado.getStyleClass().add("subtitulo-banner");
        encabezadoResultado.setAlignment(Pos.CENTER);
        encabezadoResultado.getStyleClass().add("encabezado-victoria");

        VBox filas = new VBox(12,
                crearFilaEstadistica("Puntaje Total Obtenido:", valorPuntaje),
                crearFilaEstadistica("Operaciones Resueltas Correctamente:", valorOperaciones),
                crearFilaEstadistica("Mejor Racha Consecutiva:", valorMejorRacha),
                crearFilaEstadistica("Vidas Restantes al Finalizar:", valorVidas),
                crearFilaEstadistica("Estado de Desbloqueo:", valorDesbloqueo));
        filas.setPadding(new Insets(24, 34, 14, 34));

        botonAccionPrincipal.getStyleClass().add("boton-azul-claro");
        botonAccionPrincipal.setPrefWidth(215);
        botonAccionPrincipal.setOnAction(evento -> {
            if (nivelDestinoPrincipal != null) {
                alJugarNivel.accept(nivelDestinoPrincipal);
            }
        });

        Button botonVolverMenu = new Button("VOLVER AL MENÚ");
        botonVolverMenu.getStyleClass().add("boton-azul-oscuro");
        botonVolverMenu.setPrefWidth(215);
        botonVolverMenu.setOnAction(evento -> alVolverMenu.run());

        Button botonRanking = new Button("TABLA DE PUNTAJES");
        botonRanking.getStyleClass().add("boton-azul-suave");
        botonRanking.setPrefWidth(205);
        botonRanking.setOnAction(evento -> alVerRanking.run());

        HBox botones = new HBox(18, botonAccionPrincipal, botonVolverMenu, botonRanking);
        botones.setAlignment(Pos.CENTER);
        botones.setPadding(new Insets(10, 34, 26, 34));

        VBox tarjeta = new VBox(0, encabezadoResultado, filas, botones);
        tarjeta.getStyleClass().add("tarjeta-resumen");
        tarjeta.setMaxWidth(760);
        return tarjeta;
    }

    /**
     * Crea una fila horizontal de estadística con etiqueta a la izquierda y valor a la derecha.
     *
     * @param nombre texto descriptivo de la métrica.
     * @param etiquetaValor etiqueta donde se muestra el resultado calculado.
     * @return contenedor horizontal estilizado.
     */
    private HBox crearFilaEstadistica(String nombre, Label etiquetaValor) {
        Label etiquetaNombre = new Label(nombre);
        etiquetaNombre.getStyleClass().add("etiqueta-stat-nombre");

        etiquetaValor.getStyleClass().add("etiqueta-stat-valor");

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        HBox fila = new HBox(12, etiquetaNombre, espaciador, etiquetaValor);
        fila.setAlignment(Pos.CENTER_LEFT);
        fila.getStyleClass().add("fila-estadistica");
        return fila;
    }

    /**
     * Carga en la pantalla los datos provenientes de un {@link ResumenPartida}.
     *
     * @param resumen resumen estadístico inmutable de la partida finalizada.
     */
    public void mostrarResumen(ResumenPartida resumen) {
        boolean victoria = resumen.obtenerEstadoFinal() == EstadoPartida.VICTORIA;
        encabezadoResultado.getStyleClass().setAll(victoria ? "encabezado-victoria" : "encabezado-derrota");

        if (victoria) {
            etiquetaTituloResultado.setText("¡MISIÓN CUMPLIDA! TORRE DEFENDIDA");
            etiquetaSubtituloResultado.setText("Has completado las " + Partida.TOTAL_RONDAS
                    + " rondas del " + resumen.obtenerNivel().obtenerNombreVisible()
                    + " (" + resumen.obtenerAliasJugador() + ")");
        } else {
            etiquetaTituloResultado.setText("TORRE DESTRUIDA — MISIÓN FALLIDA");
            etiquetaSubtituloResultado.setText("La torre perdió sus escudos en la ronda "
                    + resumen.obtenerRondasJugadas() + " del " + resumen.obtenerNivel().obtenerNombreVisible()
                    + " (" + resumen.obtenerAliasJugador() + ")");
        }

        NumberFormat formatoMiles = NumberFormat.getIntegerInstance(Locale.US);
        valorPuntaje.setText(formatoMiles.format(resumen.obtenerPuntajeTotal()) + " Puntos");

        int precisionEntera = (int) Math.round(resumen.obtenerPorcentajePrecision());
        valorOperaciones.setText(resumen.obtenerAciertos() + " de " + resumen.obtenerRondasJugadas()
                + " (" + precisionEntera + "% de precisión)");
        valorMejorRacha.setText(resumen.obtenerMejorRacha() + " aciertos seguidos");
        valorVidas.setText(resumen.obtenerVidasRestantes() + " / " + Torre.VIDAS_INICIALES + " Corazones");

        if (resumen.obtenerNivelDesbloqueado().isPresent()) {
            NivelDificultad nuevoNivel = resumen.obtenerNivelDesbloqueado().get();
            valorDesbloqueo.setText(formatearDesbloqueo(nuevoNivel));
        } else if (victoria && resumen.obtenerNivel().obtenerSiguienteNivel().isPresent()) {
            valorDesbloqueo.setText(formatearDesbloqueo(resumen.obtenerNivel().obtenerSiguienteNivel().get()));
        } else if (victoria) {
            valorDesbloqueo.setText("¡Todos los niveles completados!");
        } else {
            valorDesbloqueo.setText("Completa las 10 rondas para avanzar");
        }

        if (victoria && resumen.obtenerNivel().obtenerSiguienteNivel().isPresent()) {
            nivelDestinoPrincipal = resumen.obtenerNivel().obtenerSiguienteNivel().get();
            botonAccionPrincipal.setText("SIGUIENTE NIVEL");
        } else {
            nivelDestinoPrincipal = resumen.obtenerNivel();
            botonAccionPrincipal.setText("REINTENTAR NIVEL");
        }
    }

    /**
     * Formatea el texto del estado de desbloqueo acorde al estilo del mockup.
     *
     * @param nivel nivel desbloqueado.
     * @return texto descriptivo del nivel desbloqueado.
     */
    private static String formatearDesbloqueo(NivelDificultad nivel) {
        return switch (nivel) {
            case BASICO -> "Nivel 1 (Básico) Desbloqueado";
            case INTERMEDIO -> "Nivel 2 (Intermedio) Desbloqueado";
            case AVANZADO -> "Nivel 3 (Avanzado) Desbloqueado";
        };
    }
}
