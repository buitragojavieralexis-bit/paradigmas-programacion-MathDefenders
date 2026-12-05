package com.mathdefenders.vista;

import java.util.function.IntConsumer;

import com.mathdefenders.modelo.NivelDificultad;
import com.mathdefenders.modelo.Partida;
import com.mathdefenders.modelo.ResultadoRonda;
import com.mathdefenders.modelo.RetoMatematico;
import com.mathdefenders.modelo.Torre;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;

/**
 * Pantalla de partida en curso diseñada con {@code BorderPane} y {@code GridPane}
 * siguiendo el mockup oficial: barra HUD superior (vidas, nivel, ronda, racha y
 * puntos), panel izquierdo con la representación visual de la Torre Aliada y la
 * amenaza activa, y panel derecho de resolución con los cuatro botones de respuesta.
 *
 * @author Diego Bedoya Velásquez
 * @version 2.0
 */
public class VistaPartida extends BorderPane {

    /**
     * Etiqueta superior con las vidas (corazones) restantes de la torre.
     */
    private final Label etiquetaVidas;

    /**
     * Etiqueta superior con el nivel de dificultad en curso.
     */
    private final Label etiquetaNivel;

    /**
     * Etiqueta superior con el contador de rondas.
     */
    private final Label etiquetaRonda;

    /**
     * Etiqueta superior con la racha actual y el indicador de bono.
     */
    private final Label etiquetaRacha;

    /**
     * Etiqueta superior con el puntaje total acumulado.
     */
    private final Label etiquetaPuntos;

    /**
     * Barra de progreso que refleja el tiempo restante / energía del escudo en la ronda.
     */
    private final ProgressBar barraEnergia;

    /**
     * Etiqueta superpuesta en la barra de progreso con el porcentaje y segundos restantes.
     */
    private final Label etiquetaPorcentajeBarra;

    /**
     * Línea de enlace energético entre la Torre Aliada y la amenaza entrante.
     */
    private final Line rayoDefensa;

    /**
     * Etiqueta con el número de amenaza correspondiente a la ronda actual.
     */
    private final Label etiquetaTituloAmenaza;

    /**
     * Etiqueta con la expresión matemática dentro de la tarjeta de amenaza.
     */
    private final Label etiquetaExpresionAmenaza;

    /**
     * Barra inferior del panel de torre con mensajes de estado y retroalimentación.
     */
    private final Label etiquetaPieTorre;

    /**
     * Etiqueta principal con la expresión matemática del panel de resolución.
     */
    private final Label etiquetaOperacionActual;

    /**
     * Arreglo con los cuatro botones de opción múltiple (A, B, C y D).
     */
    private final Button[] botonesOpciones;

    /**
     * Construye la pantalla de partida vinculando las respuestas y el retorno al menú.
     *
     * @param alResponderIndice acción invocada con el índice (0 a 3) de la opción elegida.
     * @param alVolverMenu acción invocada al presionar el botón para regresar al menú principal.
     */
    public VistaPartida(IntConsumer alResponderIndice, Runnable alVolverMenu) {
        this.etiquetaVidas = new Label();
        this.etiquetaNivel = new Label();
        this.etiquetaRonda = new Label();
        this.etiquetaRacha = new Label();
        this.etiquetaPuntos = new Label();
        this.barraEnergia = new ProgressBar(1.0);
        this.etiquetaPorcentajeBarra = new Label("100%");
        this.rayoDefensa = new Line(0, 20, 74, 0);
        this.etiquetaTituloAmenaza = new Label();
        this.etiquetaExpresionAmenaza = new Label();
        this.etiquetaPieTorre = new Label();
        this.etiquetaOperacionActual = new Label();
        this.botonesOpciones = new Button[RetoMatematico.CANTIDAD_OPCIONES];

        setPadding(new Insets(18, 26, 22, 26));
        setTop(crearBarraHud(alVolverMenu));
        setCenter(crearContenidoCentral(alResponderIndice));
    }

    /**
     * Construye la barra HUD superior con vidas, nivel, ronda, racha, puntos y botón de menú.
     *
     * @param alVolverMenu acción ejecutada al abandonar la partida actual.
     * @return contenedor horizontal del HUD.
     */
    private HBox crearBarraHud(Runnable alVolverMenu) {
        etiquetaVidas.getStyleClass().add("hud-vidas");
        etiquetaNivel.getStyleClass().add("hud-nivel");
        etiquetaRonda.getStyleClass().add("hud-ronda");
        etiquetaRacha.getStyleClass().add("hud-racha");
        etiquetaPuntos.getStyleClass().add("hud-puntos");

        Region espacio1 = crearEspaciador();
        Region espacio2 = crearEspaciador();
        Region espacio3 = crearEspaciador();
        Region espacio4 = crearEspaciador();
        Region espacio5 = crearEspaciador();

        Button botonMenu = new Button("Menú");
        botonMenu.getStyleClass().add("boton-menu-compacto");
        botonMenu.setOnAction(evento -> alVolverMenu.run());

        HBox hud = new HBox(10,
                etiquetaVidas, espacio1,
                etiquetaNivel, espacio2,
                etiquetaRonda, espacio3,
                etiquetaRacha, espacio4,
                etiquetaPuntos, espacio5,
                botonMenu);
        hud.setAlignment(Pos.CENTER_LEFT);
        hud.getStyleClass().add("barra-hud");
        BorderPane.setMargin(hud, new Insets(0, 0, 18, 0));
        return hud;
    }

    /**
     * Crea un espaciador horizontal flexible para distribuir uniformemente el HUD.
     *
     * @return nodo espaciador con crecimiento horizontal.
     */
    private static Region crearEspaciador() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }

    /**
     * Construye el área central dividida en Estado de la Torre y Panel de Resolución.
     *
     * @param alResponderIndice acción invocada al pulsar cualquiera de los cuatro botones.
     * @return contenedor horizontal con ambos paneles.
     */
    private HBox crearContenidoCentral(IntConsumer alResponderIndice) {
        VBox panelTorre = crearPanelTorre();
        VBox panelResolucion = crearPanelResolucion(alResponderIndice);

        HBox.setHgrow(panelResolucion, Priority.ALWAYS);

        HBox centro = new HBox(20, panelTorre, panelResolucion);
        centro.setAlignment(Pos.CENTER);
        return centro;
    }

    /**
     * Construye el panel izquierdo con la barra de escudo/tiempo, el dibujo de la
     * Torre Aliada, el rayo de defensa, la tarjeta de amenaza y el mensaje inferior.
     *
     * @return tarjeta vertical del estado de la torre.
     */
    private VBox crearPanelTorre() {
        Label titulo = new Label("Estado de la Torre de Cálculo");
        titulo.getStyleClass().add("titulo-panel");

        Label etiquetaBarra = new Label("Energía del Escudo / Turno:");
        etiquetaBarra.getStyleClass().add("etiqueta-campo");

        barraEnergia.setMaxWidth(Double.MAX_VALUE);
        barraEnergia.setPrefHeight(24);
        barraEnergia.getStyleClass().add("barra-escudo-alta");

        etiquetaPorcentajeBarra.getStyleClass().add("texto-porcentaje-barra");
        StackPane contenedorBarra = new StackPane(barraEnergia, etiquetaPorcentajeBarra);

        HBox escenaTorre = crearEscenaVisualTorre();
        VBox.setVgrow(escenaTorre, Priority.ALWAYS);

        etiquetaPieTorre.setMaxWidth(Double.MAX_VALUE);
        etiquetaPieTorre.setAlignment(Pos.CENTER);
        etiquetaPieTorre.setWrapText(true);
        etiquetaPieTorre.getStyleClass().add("pie-torre-neutro");

        VBox panel = new VBox(14, titulo, etiquetaBarra, contenedorBarra, escenaTorre, etiquetaPieTorre);
        panel.getStyleClass().add("tarjeta-torre");
        panel.setPrefWidth(420);
        panel.setMinWidth(390);
        return panel;
    }

    /**
     * Dibuja la Torre Aliada con figuras vectoriales de JavaFX conectada mediante
     * un rayo energético hacia la tarjeta de amenaza de la ronda actual.
     *
     * @return contenedor horizontal con la torre, el rayo y la tarjeta de amenaza.
     */
    private HBox crearEscenaVisualTorre() {
        Polygon techo = new Polygon(52.0, 0.0, 0.0, 44.0, 104.0, 44.0);
        techo.setFill(Color.web("#1084c4"));
        techo.setStroke(Color.web("#0f2942"));
        techo.setStrokeWidth(1.5);

        Rectangle cuerpoRect = new Rectangle(84, 152);
        cuerpoRect.setFill(Color.web("#124276"));
        cuerpoRect.setStroke(Color.web("#0f2942"));
        cuerpoRect.setStrokeWidth(1.5);

        Label textoTorre = new Label("TORRE");
        textoTorre.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-font-size: 14px;");
        Label textoAliada = new Label("ALIADA");
        textoAliada.setStyle("-fx-text-fill: #bfdbfe; -fx-font-size: 12px;");

        VBox etiquetasTorre = new VBox(4, textoTorre, textoAliada);
        etiquetasTorre.setAlignment(Pos.CENTER);
        StackPane cuerpoTorre = new StackPane(cuerpoRect, etiquetasTorre);

        VBox torreGrafica = new VBox(0, techo, cuerpoTorre);
        torreGrafica.setAlignment(Pos.BOTTOM_CENTER);

        rayoDefensa.setStroke(Color.web("#1cb5f8"));
        rayoDefensa.setStrokeWidth(3.0);

        etiquetaTituloAmenaza.getStyleClass().add("titulo-amenaza");
        etiquetaExpresionAmenaza.getStyleClass().add("expresion-amenaza");
        etiquetaExpresionAmenaza.setWrapText(true);

        VBox tarjetaAmenaza = new VBox(8, etiquetaTituloAmenaza, etiquetaExpresionAmenaza);
        tarjetaAmenaza.setAlignment(Pos.CENTER_LEFT);
        tarjetaAmenaza.getStyleClass().add("caja-amenaza");
        tarjetaAmenaza.setMinWidth(150);
        tarjetaAmenaza.setMaxHeight(98);

        HBox escena = new HBox(12, torreGrafica, rayoDefensa, tarjetaAmenaza);
        escena.setAlignment(Pos.CENTER);
        escena.setPadding(new Insets(16, 4, 8, 4));
        return escena;
    }

    /**
     * Construye el panel derecho de resolución con el bloque azul marino de la
     * operación matemática y la cuadrícula 2x2 de botones de respuesta.
     *
     * @param alResponderIndice acción invocada al pulsar cualquiera de las cuatro opciones.
     * @return tarjeta vertical del panel de resolución.
     */
    private VBox crearPanelResolucion(IntConsumer alResponderIndice) {
        Label titulo = new Label("Panel de Resolución");
        titulo.getStyleClass().add("titulo-panel");

        Label encabezadoOperacion = new Label("OPERACIÓN MATEMÁTICA ACTUAL:");
        encabezadoOperacion.getStyleClass().add("titulo-operacion");

        etiquetaOperacionActual.getStyleClass().add("expresion-grande");
        etiquetaOperacionActual.setWrapText(true);

        VBox bloqueOperacion = new VBox(12, encabezadoOperacion, etiquetaOperacionActual);
        bloqueOperacion.setAlignment(Pos.CENTER);
        bloqueOperacion.setMinHeight(136);
        bloqueOperacion.getStyleClass().add("panel-operacion");

        Label etiquetaInstruccion = new Label("Selecciona la respuesta correcta (o usa teclas A-D / 1-4):");
        etiquetaInstruccion.getStyleClass().add("etiqueta-campo");

        GridPane grillaOpciones = new GridPane();
        grillaOpciones.setHgap(14);
        grillaOpciones.setVgap(14);

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        grillaOpciones.getColumnConstraints().addAll(col1, col2);

        for (int i = 0; i < RetoMatematico.CANTIDAD_OPCIONES; i++) {
            int indice = i;
            Button boton = new Button();
            boton.getStyleClass().add("boton-opcion");
            boton.setMaxWidth(Double.MAX_VALUE);
            boton.setPrefHeight(72);
            boton.setOnAction(evento -> alResponderIndice.accept(indice));
            botonesOpciones[i] = boton;
            grillaOpciones.add(boton, i % 2, i / 2);
        }

        VBox panel = new VBox(18, titulo, bloqueOperacion, etiquetaInstruccion, grillaOpciones);
        panel.getStyleClass().add("tarjeta-blanca");
        return panel;
    }

    /**
     * Renderiza el estado actual de la partida y carga las opciones de la ronda activa.
     *
     * @param partida instancia activa de {@link Partida}.
     */
    public void mostrarEstadoPartida(Partida partida) {
        actualizarHud(partida);

        RetoMatematico reto = partida.obtenerRetoActual();
        etiquetaTituloAmenaza.setText("AMENAZA #" + partida.obtenerRondaActual());
        etiquetaExpresionAmenaza.setText(reto.obtenerExpresion());
        etiquetaOperacionActual.setText(reto.obtenerExpresion() + " = ?");

        rayoDefensa.setStroke(Color.web("#1cb5f8"));
        etiquetaPieTorre.getStyleClass().setAll("pie-torre-neutro");
        etiquetaPieTorre.setText("¡Resuelve la ecuación para activar el escudo!");

        for (int i = 0; i < RetoMatematico.CANTIDAD_OPCIONES; i++) {
            Button boton = botonesOpciones[i];
            boton.getStyleClass().setAll("boton-opcion");
            boton.setDisable(false);
            boton.setText(reto.obtenerLetraOpcion(i) + ")   " + reto.obtenerOpcion(i));
        }
    }

    /**
     * Actualiza la barra de energía/tiempo restante de la ronda activa.
     *
     * @param segundosRestantes segundos restantes para responder.
     * @param segundosTotales tiempo total asignado al nivel actual.
     */
    public void actualizarTemporizador(int segundosRestantes, int segundosTotales) {
        double fraccion = segundosTotales <= 0 ? 0.0 : (double) segundosRestantes / segundosTotales;
        double acotada = Math.max(0.0, Math.min(1.0, fraccion));
        int porcentaje = (int) Math.round(acotada * 100.0);

        barraEnergia.setProgress(acotada);
        etiquetaPorcentajeBarra.setText(porcentaje + "% (" + segundosRestantes + " s)");

        barraEnergia.getStyleClass().removeAll(
                "barra-escudo-alta", "barra-escudo-media", "barra-escudo-baja");
        if (acotada > 0.50) {
            barraEnergia.getStyleClass().add("barra-escudo-alta");
        } else if (acotada > 0.25) {
            barraEnergia.getStyleClass().add("barra-escudo-media");
        } else {
            barraEnergia.getStyleClass().add("barra-escudo-baja");
        }
    }

    /**
     * Muestra la retroalimentación inmediata al responder o agotar el tiempo de una ronda.
     *
     * @param resultado desenlace inmutable de la ronda evaluada.
     * @param partida partida actualizada tras evaluar la ronda.
     * @param indiceElegido índice del botón elegido por el usuario, o {@code -1} si expiró el tiempo.
     */
    public void mostrarResultadoRonda(ResultadoRonda resultado, Partida partida, int indiceElegido) {
        actualizarHud(partida);

        RetoMatematico reto = resultado.obtenerReto();
        int indiceCorrecto = reto.obtenerIndiceRespuestaCorrecta();
        for (int i = 0; i < botonesOpciones.length; i++) {
            botonesOpciones[i].setDisable(true);
            String textoBase = reto.obtenerLetraOpcion(i) + ")   " + reto.obtenerOpcion(i);
            if (i == indiceCorrecto) {
                botonesOpciones[i].getStyleClass().setAll("boton-opcion-correcta");
                botonesOpciones[i].setText(textoBase + "  [Correcta]");
            } else if (i == indiceElegido && !resultado.esAcierto()) {
                botonesOpciones[i].getStyleClass().setAll("boton-opcion-incorrecta");
                botonesOpciones[i].setText(textoBase + "  [Incorrecta]");
            }
        }

        if (resultado.esAcierto()) {
            rayoDefensa.setStroke(Color.web("#16a34a"));
            etiquetaPieTorre.getStyleClass().setAll("pie-torre-acierto");
            String bono = resultado.obtenerBonoRachaObtenido() > 0
                    ? " (+" + resultado.obtenerBonoRachaObtenido() + " Bonus)"
                    : "";
            etiquetaPieTorre.setText("¡Escudo activado! +" + resultado.obtenerPuntosTotalesRonda() + " puntos" + bono);
        } else if (resultado.esTiempoAgotado()) {
            rayoDefensa.setStroke(Color.web("#dc2626"));
            etiquetaPieTorre.getStyleClass().setAll("pie-torre-error");
            etiquetaPieTorre.setText("¡Tiempo agotado! Impacto recibido. Respuesta correcta: "
                    + reto.obtenerRespuestaCorrecta());
        } else {
            rayoDefensa.setStroke(Color.web("#dc2626"));
            etiquetaPieTorre.getStyleClass().setAll("pie-torre-error");
            etiquetaPieTorre.setText("¡Impacto en la torre! Respuesta correcta: "
                    + reto.obtenerRespuestaCorrecta());
        }
    }

    /**
     * Actualiza las etiquetas del HUD superior (vidas, nivel, ronda, racha y puntos).
     *
     * @param partida partida en curso.
     */
    private void actualizarHud(Partida partida) {
        Torre torre = partida.obtenerTorre();
        etiquetaVidas.setText("Vidas: " + formatearCorazones(torre.obtenerVidasActuales(), torre.obtenerVidasMaximas()));
        etiquetaNivel.setText(formatearNivelCorto(partida.obtenerNivel()));
        etiquetaRonda.setText("Ronda: " + partida.obtenerRondaActual() + " / " + Partida.TOTAL_RONDAS);

        int racha = partida.obtenerRachaActual();
        String sufijoBonus = racha >= Partida.RACHA_MINIMA_BONO ? " (+Bonus)" : "";
        etiquetaRacha.setText("Racha: x" + racha + sufijoBonus);
        etiquetaPuntos.setText("Puntos: " + partida.obtenerPuntajeTotal());
    }

    /**
     * Construye la cadena visual de corazones en el formato {@code [♥] [♥] [♡]}.
     *
     * @param actuales vidas activas restantes.
     * @param maximas vidas máximas de la torre.
     * @return representación textual de las vidas.
     */
    private static String formatearCorazones(int actuales, int maximas) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < maximas; i++) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(i < actuales ? "[♥]" : "[♡]");
        }
        return sb.toString();
    }

    /**
     * Formatea el nivel en el estilo compacto del mockup superior.
     *
     * @param nivel nivel de dificultad de la partida.
     * @return texto compacto del nivel.
     */
    private static String formatearNivelCorto(NivelDificultad nivel) {
        return switch (nivel) {
            case BASICO -> "Nivel: 1 (Básico)";
            case INTERMEDIO -> "Nivel: 2 (Intermedio)";
            case AVANZADO -> "Nivel: 3 (Avanzado)";
        };
    }
}
