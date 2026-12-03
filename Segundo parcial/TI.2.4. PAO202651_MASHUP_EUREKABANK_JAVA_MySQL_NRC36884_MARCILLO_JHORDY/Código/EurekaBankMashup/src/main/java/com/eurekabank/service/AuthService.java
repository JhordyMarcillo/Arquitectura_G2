package com.eurekabank.service;

import com.eurekabank.model.Usuario;
import com.eurekabank.repository.UsuarioRepository;
import java.util.Optional;
import org.mindrot.jbcrypt.BCrypt;

/** Autenticación: compara la contraseña con el hash BCrypt guardado en MySQL. */
public class AuthService {

    private final UsuarioRepository usuarios = new UsuarioRepository();

    public Optional<Usuario> autenticar(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isEmpty()) {
            return Optional.empty();
        }
        return usuarios.buscarPorUsername(username.trim())
                .filter(Usuario::isActivo)
                .filter(u -> verificar(password, u.getPasswordHash()));
    }

    private boolean verificar(String password, String hash) {
        try {
            return BCrypt.checkpw(password, hash);
        } catch (IllegalArgumentException e) {
            return false; // hash con formato inválido
        }
    }

    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }
}
