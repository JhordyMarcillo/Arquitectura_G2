package ec.edu.monster.escritorio;

/** JavaFX empaquetado en un solo jar necesita una clase de arranque que no extienda Application. */
public final class Lanzador {
    public static void main(String[] args) { javafx.application.Application.launch(Escritorio.class, args); }
}
