package com.mathdefenders.vista;

import com.mathdefenders.controlador.ControladorJuego;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Aplicación JavaFX principal de MathDefenders: Torre de Cálculo. Inicializa
 * el {@link ControladorJuego} sobre la ventana primaria provista por JavaFX.
 *
 * @author Javier Buitrago Florez
 * @version 1.0
 */
public class MathDefendersApp extends Application {

    /**
     * Crea una nueva instancia de la aplicación JavaFX.
     */
    public MathDefendersApp() {
        super();
    }

    /**
     * Inicializa la interfaz gráfica delegando el flujo en {@link ControladorJuego}.
     *
     * @param escenarioPrincipal ventana principal de la aplicación.
     */
    @Override
    public void start(Stage escenarioPrincipal) {
        ControladorJuego controlador = new ControladorJuego(escenarioPrincipal);
        controlador.iniciar();
    }

    /**
     * Punto de entrada de la aplicación JavaFX.
     *
     * @param argumentos argumentos de línea de comandos.
     */
    public static void main(String[] argumentos) {
        launch(argumentos);
    }
}
