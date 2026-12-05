package com.mathdefenders.vista;

/**
 * Clase lanzadora auxiliar que delega en {@link MathDefendersApp#main(String[])}
 * para permitir ejecutar la interfaz gráfica directamente desde cualquier IDE
 * sin configurar manualmente argumentos de módulos JavaFX.
 *
 * @author Javier Buitrago Florez
 * @version 1.0
 */
public final class Lanzador {

    /**
     * Constructor privado para impedir la instanciación de esta clase utilitaria.
     */
    private Lanzador() {
    }

    /**
     * Inicia la aplicación gráfica de MathDefenders: Torre de Cálculo.
     *
     * @param argumentos argumentos de línea de comandos reenviados a JavaFX.
     */
    public static void main(String[] argumentos) {
        MathDefendersApp.main(argumentos);
    }
}
