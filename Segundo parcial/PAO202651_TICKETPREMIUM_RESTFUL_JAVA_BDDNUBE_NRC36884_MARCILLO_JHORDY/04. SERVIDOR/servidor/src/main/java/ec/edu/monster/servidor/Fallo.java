package ec.edu.monster.servidor;

/** Error que llega al cliente como {ok:false, mensaje} con su codigo HTTP. */
final class Fallo extends RuntimeException {
    final int estado;
    Fallo(int estado, String mensaje) { super(mensaje); this.estado = estado; }
}
