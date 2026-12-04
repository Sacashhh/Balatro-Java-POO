package Modelo;

import javafx.application.Application;

/**
 * Punto de entrada para ejecutar la aplicación empaquetada con {@code java -jar}.
 *
 * <p>JavaFX exige que la clase con {@code main} no extienda {@link Application}
 * cuando se ejecuta desde un JAR sombreado; de lo contrario el lanzador aborta con
 * "JavaFX runtime components are missing". Esta clase delega el arranque en
 * {@link Main}.</p>
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }
}
