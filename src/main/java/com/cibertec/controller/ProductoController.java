package com.cibertec.controller;

import com.cibertec.entity.Usuario;
import com.cibertec.service.CategoriaService;
import com.cibertec.service.ProductoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Autowired
    private CategoriaService categoriaService;

    @GetMapping("/productos")
    public String listarProductos(HttpSession session, Model model) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        model.addAttribute("usuario", user);
        model.addAttribute("productos", productoService.listarTodosDTO());
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "productos";
    }

    @PostMapping("/productos/guardar")
    public String guardarProducto(@RequestParam(required = false) String nombre,
                                  @RequestParam(required = false) Long idCategoria,
                                  @RequestParam(required = false) BigDecimal precioUnitario,
                                  @RequestParam(required = false) Integer stockMinimo,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        try {
            productoService.guardarNuevo(nombre, idCategoria, precioUnitario, stockMinimo);
            redirectAttributes.addFlashAttribute("exito", "Producto registrado con éxito.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/productos";
    }

    @PostMapping("/categorias/guardar")
    public String guardarCategoria(@RequestParam(required = false) String nombreCategoria,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        try {
            categoriaService.guardar(nombreCategoria);
            redirectAttributes.addFlashAttribute("exito", "Categoría registrada con éxito.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo registrar la categoría (verifique si ya existe).");
        }
        return "redirect:/productos";
    }
}
