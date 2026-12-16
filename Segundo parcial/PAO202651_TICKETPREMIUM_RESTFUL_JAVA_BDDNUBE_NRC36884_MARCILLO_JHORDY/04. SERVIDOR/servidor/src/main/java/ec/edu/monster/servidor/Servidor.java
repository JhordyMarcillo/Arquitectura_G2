package ec.edu.monster.servidor;

import java.net.URI;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

/** Publica los tres servicios REST. Argumento: federacion | banco | ticketpremium | todos. */
public final class Servidor {
    private static void publicar(Class<?> recurso, int puerto, String contexto) {
        ResourceConfig c = new ResourceConfig(recurso, Json.class, Json.Errores.class);
        GrizzlyHttpServerFactory.createHttpServer(URI.create("http://0.0.0.0:" + puerto + "/" + contexto + "/api/"), c);
        System.out.println(contexto + " en http://localhost:" + puerto + "/" + contexto + "/api");
    }
    public static void main(String[] args) throws Exception {
        String cual = args.length > 0 ? args[0] : "todos";
        if (cual.equals("todos") || cual.equals("federacion")) publicar(Federacion.class, 5601, "federacion");
        if (cual.equals("todos") || cual.equals("banco")) publicar(Banco.class, 5602, "banco");
        if (cual.equals("todos") || cual.equals("ticketpremium")) publicar(TicketPremium.class, 5600, "ticketpremium");
        Thread.currentThread().join();
    }
}
