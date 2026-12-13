package com.cibertec.controller;

import com.cibertec.entity.Usuario;
import com.cibertec.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/usuarios")
    public String listarUsuarios(HttpSession session, Model model) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        model.addAttribute("usuario", user);
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "usuarios";
    }

    @PostMapping("/usuarios/guardar")
    public String guardarUsuario(@RequestParam(required = false) String nombre,
                                 @RequestParam(required = false) String username,
                                 @RequestParam(required = false) String password,
                                 @RequestParam(required = false) String rol,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        try {
            Usuario nuevo = new Usuario();
            nuevo.setNombre(nombre);
            nuevo.setUsername(username);
            nuevo.setPassword(password);
            nuevo.setRol(rol);
            usuarioService.guardar(nuevo);
            redirectAttributes.addFlashAttribute("exito", "Usuario registrado correctamente.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/usuarios/actualizar")
    public String actualizarUsuario(@RequestParam Long idUsuario,
                                    @RequestParam(required = false) String nombre,
                                    @RequestParam(required = false) String username,
                                    @RequestParam(required = false) String password,
                                    @RequestParam(required = false) String rol,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        try {
            Usuario actualizado = usuarioService.actualizar(
                    idUsuario, nombre, username, password, rol, user.getIdUsuario()
            );
            if (actualizado.getIdUsuario().equals(user.getIdUsuario())) {
                session.setAttribute("usuarioLogueado", actualizado);
            }
            redirectAttributes.addFlashAttribute("exito", "Usuario actualizado correctamente.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    @PostMapping("/usuarios/estado")
    public String cambiarEstadoUsuario(@RequestParam Long idUsuario,
                                       HttpSession session,
                                       RedirectAttributes redirectAttributes) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        try {
            Usuario actualizado = usuarioService.cambiarEstado(idUsuario, user.getIdUsuario());
            String estadoTexto = actualizado.isActivo() ? "reactivado" : "suspendido";
            redirectAttributes.addFlashAttribute("exito",
                    "Usuario " + actualizado.getUsername() + " " + estadoTexto + " correctamente.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }
}
