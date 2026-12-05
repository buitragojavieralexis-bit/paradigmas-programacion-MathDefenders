package com.mathdefenders.vista;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.mathdefenders.modelo.GestorPuntajes;
import com.mathdefenders.modelo.NivelDificultad;
import com.mathdefenders.modelo.RegistroPuntaje;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Pantalla de la tabla histórica local de puntajes diseñada con la misma
 * paleta clara y azul institucional de los mockups oficiales. Permite filtrar
 * por nivel y ordenar usando los comparadores de {@link RegistroPuntaje}.
 *
 * @author Diego Bedoya Velásquez
 * @version 2.0
 */
public class VistaRanking extends VBox {

    /**
     * Formato de fecha y hora mostrado en la columna de fecha.
     */
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Opción del selector para mostrar todos los niveles sin filtro.
     */
    private static final String FILTRO_TODOS = "Todos los niveles";

    /**
     * Opción de ordenamiento natural por mayor puntaje.
     */
    private static final String ORDEN_PUNTAJE = "Mayor puntaje";

    /**
     * Opción de ordenamiento por mayor porcentaje de precisión.
     */
    private static final String ORDEN_PRECISION = "Mayor precisión";

    /**
     * Opción de ordenamiento desde las partidas más recientes.
     */
    private static final String ORDEN_RECIENTE = "Más recientes";

    /**
     * Opción de ordenamiento alfabético por alias del jugador.
     */
    private static final String ORDEN_ALIAS = "Alfabético (alias)";

    /**
     * Selector desplegable para filtrar los registros por nivel.
     */
    private final ComboBox<String> comboNivel;

    /**
     * Selector desplegable para escoger el criterio de ordenamiento.
     */
    private final ComboBox<String> comboOrden;

    /**
     * Tabla visual de puntajes históricos.
     */
    private final TableView<RegistroPuntaje> tablaRanking;

    /**
     * Gestor de puntajes activo en la sesión actual.
     */
    private GestorPuntajes gestorActual;

    /**
     * Construye la pantalla de tabla de puntajes vinculando el retorno al menú.
     *
     * @param alVolverMenu acción invocada al presionar el botón de volver al menú.
     */
    public VistaRanking(Runnable alVolverMenu) {
        this.comboNivel = new ComboBox<>();
        this.comboOrden = new ComboBox<>();
        this.tablaRanking = new TableView<>();

        setSpacing(18);
        setPadding(new Insets(24, 36, 26, 36));
        setAlignment(Pos.TOP_CENTER);

        VBox banner = crearBanner();
        VBox tarjetaTabla = crearTarjetaTabla(alVolverMenu);
        VBox.setVgrow(tarjetaTabla, Priority.ALWAYS);

        getChildren().addAll(banner, tarjetaTabla);
    }

    /**
     * Construye el encabezado azul marino superior de la tabla de puntajes.
     *
     * @return contenedor vertical del banner.
     */
    private VBox crearBanner() {
        Label titulo = new Label("TABLA DE PUNTAJES — RANKING HISTÓRICO");
        titulo.getStyleClass().add("titulo-banner");

        Label subtitulo = new Label("Clasificación ordenada de las partidas registradas en esta sesión");
        subtitulo.getStyleClass().add("subtitulo-banner");

        VBox banner = new VBox(6, titulo, subtitulo);
        banner.setAlignment(Pos.CENTER);
        banner.setMaxWidth(920);
        banner.getStyleClass().add("banner-menu");
        return banner;
    }

    /**
     * Construye la tarjeta blanca que contiene los controles de filtro y la tabla.
     *
     * @param alVolverMenu acción para regresar al menú principal.
     * @return tarjeta vertical con filtros y tabla.
     */
    private VBox crearTarjetaTabla(Runnable alVolverMenu) {
        Label etiquetaNivel = new Label("Nivel:");
        etiquetaNivel.getStyleClass().add("etiqueta-campo");

        comboNivel.getItems().add(FILTRO_TODOS);
        for (NivelDificultad nivel : NivelDificultad.values()) {
            comboNivel.getItems().add(nivel.obtenerNombreVisible());
        }
        comboNivel.setValue(FILTRO_TODOS);
        comboNivel.setOnAction(evento -> refrescarTabla());

        Label etiquetaOrden = new Label("Ordenar por:");
        etiquetaOrden.getStyleClass().add("etiqueta-campo");

        comboOrden.getItems().addAll(ORDEN_PUNTAJE, ORDEN_PRECISION, ORDEN_RECIENTE, ORDEN_ALIAS);
        comboOrden.setValue(ORDEN_PUNTAJE);
        comboOrden.setOnAction(evento -> refrescarTabla());

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        Button botonVolver = new Button("VOLVER AL MENÚ");
        botonVolver.getStyleClass().add("boton-azul-oscuro");
        botonVolver.setOnAction(evento -> alVolverMenu.run());

        HBox barra = new HBox(12, etiquetaNivel, comboNivel, etiquetaOrden, comboOrden, espaciador, botonVolver);
        barra.setAlignment(Pos.CENTER_LEFT);

        configurarTabla();
        VBox.setVgrow(tablaRanking, Priority.ALWAYS);

        VBox tarjeta = new VBox(14, barra, tablaRanking);
        tarjeta.getStyleClass().add("tarjeta-blanca");
        tarjeta.setMaxWidth(920);
        return tarjeta;
    }

    /**
     * Configura las columnas, el formato numérico y el mensaje vacío de la tabla.
     */
    private void configurarTabla() {
        tablaRanking.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label vacio = new Label("Aún no hay partidas registradas. ¡Completa una partida para aparecer en el ranking!");
        vacio.getStyleClass().add("texto-secundario");
        tablaRanking.setPlaceholder(vacio);

        NumberFormat formatoMiles = NumberFormat.getIntegerInstance(Locale.US);

        TableColumn<RegistroPuntaje, String> colPosicion = new TableColumn<>("#");
        colPosicion.setMaxWidth(60);
        colPosicion.setMinWidth(48);
        colPosicion.setCellValueFactory(dato -> {
            int indice = tablaRanking.getItems().indexOf(dato.getValue()) + 1;
            return new SimpleStringProperty(String.valueOf(indice));
        });

        TableColumn<RegistroPuntaje, String> colJugador = new TableColumn<>("Jugador");
        colJugador.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().obtenerAliasJugador()));

        TableColumn<RegistroPuntaje, String> colNivel = new TableColumn<>("Nivel");
        colNivel.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().obtenerNivel().obtenerNombreVisible()));

        TableColumn<RegistroPuntaje, String> colPuntaje = new TableColumn<>("Puntaje");
        colPuntaje.setCellValueFactory(dato -> new SimpleStringProperty(
                formatoMiles.format(dato.getValue().obtenerPuntaje()) + " pts"));

        TableColumn<RegistroPuntaje, String> colPrecision = new TableColumn<>("Precisión");
        colPrecision.setCellValueFactory(dato -> new SimpleStringProperty(
                String.format(Locale.US, "%.1f%%", dato.getValue().obtenerPorcentajePrecision())));

        TableColumn<RegistroPuntaje, String> colFecha = new TableColumn<>("Fecha");
        colFecha.setCellValueFactory(dato -> new SimpleStringProperty(
                dato.getValue().obtenerFechaRegistro().format(FORMATO_FECHA)));

        tablaRanking.getColumns().setAll(
                List.of(colPosicion, colJugador, colNivel, colPuntaje, colPrecision, colFecha));
    }

    /**
     * Actualiza la tabla con los registros actuales del gestor de puntajes.
     *
     * @param gestorPuntajes gestor histórico de puntajes de la sesión.
     */
    public void actualizar(GestorPuntajes gestorPuntajes) {
        this.gestorActual = gestorPuntajes;
        refrescarTabla();
    }

    /**
     * Aplica el filtro de nivel y el criterio de ordenamiento activos sobre los registros.
     */
    private void refrescarTabla() {
        if (gestorActual == null) {
            tablaRanking.setItems(FXCollections.observableArrayList());
            return;
        }

        List<RegistroPuntaje> ordenados = obtenerListaOrdenada();
        String filtroSeleccionado = comboNivel.getValue();
        List<RegistroPuntaje> visibles = new ArrayList<>();

        for (RegistroPuntaje registro : ordenados) {
            if (FILTRO_TODOS.equals(filtroSeleccionado)
                    || registro.obtenerNivel().obtenerNombreVisible().equals(filtroSeleccionado)) {
                visibles.add(registro);
            }
        }
        tablaRanking.setItems(FXCollections.observableArrayList(visibles));
    }

    /**
     * Devuelve los registros del gestor aplicando el comparador seleccionado.
     *
     * @return lista inmutable ordenada según la opción elegida.
     */
    private List<RegistroPuntaje> obtenerListaOrdenada() {
        String orden = comboOrden.getValue();
        if (ORDEN_PRECISION.equals(orden)) {
            return gestorActual.obtenerOrdenadosPor(RegistroPuntaje.POR_PRECISION);
        }
        if (ORDEN_RECIENTE.equals(orden)) {
            return gestorActual.obtenerOrdenadosPor(RegistroPuntaje.POR_FECHA_RECIENTE);
        }
        if (ORDEN_ALIAS.equals(orden)) {
            return gestorActual.obtenerOrdenadosPor(RegistroPuntaje.POR_ALIAS);
        }
        return gestorActual.obtenerTodosOrdenados();
    }
}
