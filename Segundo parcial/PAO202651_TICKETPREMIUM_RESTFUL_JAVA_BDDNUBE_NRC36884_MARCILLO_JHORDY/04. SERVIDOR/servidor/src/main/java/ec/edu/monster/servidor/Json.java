package ec.edu.monster.servidor;

import com.google.gson.Gson;
import ec.edu.monster.comun.Modelos.Resultado;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.MessageBodyReader;
import jakarta.ws.rs.ext.MessageBodyWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;

/** JSON con Gson y errores como Resultado. */
@Produces(MediaType.APPLICATION_JSON) @Consumes(MediaType.APPLICATION_JSON)
public class Json implements MessageBodyReader<Object>, MessageBodyWriter<Object> {
    static final Gson GSON = new Gson();
    public boolean isReadable(Class<?> c, Type t, Annotation[] a, MediaType m) { return true; }
    public Object readFrom(Class<Object> c, Type t, Annotation[] a, MediaType m, MultivaluedMap<String, String> h, InputStream in) throws IOException {
        return GSON.fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), t);
    }
    public boolean isWriteable(Class<?> c, Type t, Annotation[] a, MediaType m) { return c != byte[].class; }
    public void writeTo(Object o, Class<?> c, Type t, Annotation[] a, MediaType m, MultivaluedMap<String, Object> h, OutputStream out) throws IOException {
        h.putSingle("Content-Type", "application/json;charset=utf-8");
        out.write(GSON.toJson(o).getBytes(StandardCharsets.UTF_8));
    }
    public static class Errores implements ExceptionMapper<Throwable> {
        public Response toResponse(Throwable e) {
            int estado = e instanceof Fallo f ? f.estado : e instanceof WebApplicationException w ? w.getResponse().getStatus() : 500;
            if (estado == 500) System.err.println(e);
            return Response.status(estado).entity(new Resultado(false, e.getMessage())).type(MediaType.APPLICATION_JSON).build();
        }
    }
}
