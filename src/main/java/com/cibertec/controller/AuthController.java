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

import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/")
    public String inicio(HttpSession session) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) {
            return "redirect:/login";
        }
        return "ADMINISTRADOR".equals(user.getRol()) ? "redirect:/dashboard" : "redirect:/lotes";
    }

    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam(required = false) String username,
                                @RequestParam(required = false) String password,
                                HttpSession session,
                                Model model) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            model.addAttribute("error", "Debe ingresar usuario y contraseña.");
            return "login";
        }
        Optional<Usuario> userOpt = usuarioService.autenticar(username.trim(), password.trim());
        if (userOpt.isEmpty()) {
            model.addAttribute("error", "Credenciales incorrectas. Verifique su usuario y contraseña.");
            return "login";
        }
        Usuario user = userOpt.get();
        session.setAttribute("usuarioLogueado", user);
        return "ADMINISTRADOR".equals(user.getRol()) ? "redirect:/dashboard" : "redirect:/lotes";
    }

    @GetMapping("/logout")
    public String cerrarSesion(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
