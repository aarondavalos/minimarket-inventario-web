package com.cibertec.service;

import com.cibertec.entity.Usuario;
import com.cibertec.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    public Optional<Usuario> autenticar(String username, String password) {
        return usuarioRepository.findByUsernameAndPassword(username, password)
                .filter(Usuario::isActivo);
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Usuario guardar(Usuario usuario) {
        if (usuario.getNombre() == null || usuario.getNombre().isBlank()
                || usuario.getUsername() == null || usuario.getUsername().isBlank()
                || usuario.getPassword() == null || usuario.getPassword().isBlank()
                || usuario.getRol() == null || usuario.getRol().isBlank()) {
            throw new IllegalArgumentException("Debe completar todos los campos obligatorios.");
        }

        String usernameLimpio = usuario.getUsername().trim();
        if (usuarioRepository.findByUsername(usernameLimpio).isPresent()) {
            throw new IllegalArgumentException("El nombre de usuario ya existe.");
        }

        usuario.setNombre(usuario.getNombre().trim());
        usuario.setUsername(usernameLimpio);
        usuario.setPassword(usuario.getPassword().trim());
        usuario.setRol(usuario.getRol().trim().toUpperCase());
        usuario.setActivo(true);
        return usuarioRepository.save(usuario);
    }

    public Usuario actualizar(Long idUsuario, String nombre, String username, String password, String rol, Long idUsuarioLogueado) {
        if (idUsuario == null
                || nombre == null || nombre.isBlank()
                || username == null || username.isBlank()
                || rol == null || rol.isBlank()) {
            throw new IllegalArgumentException("Nombre, usuario y rol son obligatorios.");
        }

        Usuario existente = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));

        String rolLimpio = rol.trim().toUpperCase();
        if (idUsuario.equals(idUsuarioLogueado) && !"ADMINISTRADOR".equals(rolLimpio)) {
            throw new IllegalArgumentException("No puedes quitar el rol de ADMINISTRADOR a tu propia cuenta.");
        }

        String usernameLimpio = username.trim();
        Optional<Usuario> duplicado = usuarioRepository.findByUsername(usernameLimpio);
        if (duplicado.isPresent() && !duplicado.get().getIdUsuario().equals(idUsuario)) {
            throw new IllegalArgumentException("El nombre de usuario ya está en uso por otra cuenta.");
        }

        existente.setNombre(nombre.trim());
        existente.setUsername(usernameLimpio);
        existente.setRol(rolLimpio);

        if (password != null && !password.isBlank()) {
            existente.setPassword(password.trim());
        }

        return usuarioRepository.save(existente);
    }

    public Usuario cambiarEstado(Long idUsuario, Long idUsuarioLogueado) {
        if (idUsuario == null) {
            throw new IllegalArgumentException("Usuario no válido.");
        }
        if (idUsuario.equals(idUsuarioLogueado)) {
            throw new IllegalArgumentException("No puedes suspender tu propia cuenta mientras tienes sesión activa.");
        }

        Usuario existente = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("El usuario no existe."));

        existente.setActivo(!existente.isActivo());
        return usuarioRepository.save(existente);
    }
}
