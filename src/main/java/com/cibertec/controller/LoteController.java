package com.cibertec.controller;

import com.cibertec.entity.Usuario;
import com.cibertec.service.LoteVencimientoService;
import com.cibertec.service.ProductoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/lotes")
public class LoteController {

    @Autowired
    private LoteVencimientoService loteService;

    @Autowired
    private ProductoService productoService;

    @GetMapping
    public String listarLotes(HttpSession session, Model model) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";

        model.addAttribute("usuario", user);
        model.addAttribute("lotes", loteService.listarLotesActivos("TODOS"));
        model.addAttribute("productos", productoService.listarEntidades());
        return "lotes";
    }

    @PostMapping("/guardar")
    public String guardarLote(@RequestParam(required = false) Long idProducto,
                              @RequestParam(required = false) String codigoLote,
                              @RequestParam(required = false) Integer cantidad,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaVencimiento,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";

        try {
            loteService.registrarLote(idProducto, codigoLote, cantidad, fechaVencimiento, user);
            redirectAttributes.addFlashAttribute("exito", "Lote registrado con éxito.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/lotes";
    }
}
