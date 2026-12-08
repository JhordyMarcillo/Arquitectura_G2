package com.eurekabank.service;

import com.eurekabank.config.JpaUtil;
import com.eurekabank.model.Usuario;
import com.eurekabank.repository.ClienteRepository;
import jakarta.persistence.EntityManager;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Inicio de sesion con BCrypt y limite de intentos.
 * El mensaje de error es siempre el mismo, para no revelar si el usuario existe.
 */
public class AutenticacionService {

    /** Datos minimos que se guardan en la sesion HTTP. */
    public record UsuarioSesion(Long idCliente, String username, String nombre, String rol)
            implements java.io.Serializable {
        public boolean esAdministrador() {
            return Usuario.ROL_ADMIN.equals(rol);
        }
    }

    private record Intentos(int fallidos, Instant ultimo) {
    }

    static final int MAXIMO_INTENTOS = 5;
    static final Duration BLOQUEO = Duration.ofMinutes(5);
    private static final String MENSAJE_GENERICO = "Usuario o contraseña incorrectos";

    /** Hash valido para comparar aunque el usuario no exista (mismo tiempo de respuesta). */
    private static final String HASH_FICTICIO = BCrypt.hashpw("eurekabank", BCrypt.gensalt(12));

    private static final Map<String, Intentos> INTENTOS = new ConcurrentHashMap<>();

    public UsuarioSesion autenticar(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isEmpty()) {
            throw new NegocioException(MENSAJE_GENERICO);
        }
        String clave = username.trim().toLowerCase();
        verificarBloqueo(clave);

        Usuario usuario;
        EntityManager em = JpaUtil.getEntityManager();
        try {
            usuario = new ClienteRepository(em).buscarUsuario(username.trim());
        } finally {
            em.close();
        }

        boolean claveCorrecta = BCrypt.checkpw(password, usuario != null ? usuario.getPasswordHash() : HASH_FICTICIO);
        boolean credencialesValidas = usuario != null && usuario.isActivo() && claveCorrecta;
        if (!credencialesValidas) {
            registrarFallo(clave);
            throw new NegocioException(MENSAJE_GENERICO);
        }
        INTENTOS.remove(clave);
        return new UsuarioSesion(usuario.getCliente().getIdCliente(), usuario.getUsername(),
                usuario.getCliente().getNombreCompleto(), usuario.getRol());
    }

    private static void verificarBloqueo(String clave) {
        Intentos intentos = INTENTOS.get(clave);
        if (intentos != null && intentos.fallidos() >= MAXIMO_INTENTOS) {
            if (intentos.ultimo().plus(BLOQUEO).isAfter(Instant.now())) {
                throw new NegocioException("Demasiados intentos fallidos. Espere 5 minutos e intente de nuevo");
            }
            INTENTOS.remove(clave);
        }
    }

    private static void registrarFallo(String clave) {
        INTENTOS.merge(clave, new Intentos(1, Instant.now()),
                (anterior, nuevo) -> new Intentos(anterior.fallidos() + 1, Instant.now()));
    }
}
