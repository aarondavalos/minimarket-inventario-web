package com.cibertec.controller;

import com.cibertec.entity.Producto;
import com.cibertec.entity.Usuario;
import com.cibertec.service.AlertaService;
import com.cibertec.service.LoteVencimientoService;
import com.cibertec.service.MovimientoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MovimientoController {

    @Autowired
    private LoteVencimientoService loteService;

    @Autowired
    private MovimientoService movimientoService;

    @Autowired
    private AlertaService alertaService;

    @GetMapping("/salidas")
    public String mostrarSalidas(HttpSession session, Model model) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";

        model.addAttribute("usuario", user);
        model.addAttribute("lotes", loteService.listarLotesActivos("TODOS"));
        model.addAttribute("movimientos", movimientoService.listarTodosDTO());
        return "salidas";
    }

    @PostMapping("/salidas/procesar")
    public String procesarSalida(@RequestParam(required = false) Long idLote,
                                 @RequestParam(required = false) Integer cantidad,
                                 @RequestParam(required = false) String observacion,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";

        try {
            Producto prod = movimientoService.registrarSalidaOMerma(idLote, cantidad, "VENTA", observacion, user);
            redirectAttributes.addFlashAttribute("exito", "Salida registrada correctamente.");
            evaluarDisparadorCU11(prod, redirectAttributes);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/salidas";
    }

    @GetMapping("/mermas")
    public String mostrarMermas(HttpSession session, Model model) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        model.addAttribute("usuario", user);
        model.addAttribute("lotes", loteService.listarLotesActivos("TODOS"));
        model.addAttribute("movimientos", movimientoService.listarTodosDTO());
        return "mermas";
    }

    @PostMapping("/mermas/registrar")
    public String registrarMerma(@RequestParam(required = false) Long idLote,
                                 @RequestParam(required = false) Integer cantidad,
                                 @RequestParam(required = false) String observacion,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        try {
            Producto prod = movimientoService.registrarSalidaOMerma(idLote, cantidad, "MERMA", observacion, user);
            redirectAttributes.addFlashAttribute("exito", "Merma registrada correctamente.");
            evaluarDisparadorCU11(prod, redirectAttributes);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/mermas";
    }

    private void evaluarDisparadorCU11(Producto prod, RedirectAttributes redirectAttributes) {
        if (prod.getStockTotal() <= prod.getStockMinimo()) {
            String mensajeWa = alertaService.generarMensajeAlertaProducto(prod);
            String urlWa = alertaService.construirUrlWhatsApp(alertaService.getDefaultPhone(), mensajeWa);
            boolean enviadoAuto = alertaService.enviarAutomaticoCallMeBot(mensajeWa);

            String extra = enviadoAuto
                    ? " [WhatsApp automático enviado al +" + alertaService.getDefaultPhone() + "]"
                    : " Reponer urgente.";
            redirectAttributes.addFlashAttribute("alertaStockMinimo",
                    "ALERTA AUTOMÁTICA DISPARADA (CU11): '" + prod.getNombre()
                            + "' llegó a su umbral de stock mínimo (Stock actual: " + prod.getStockTotal()
                            + " | Mínimo: " + prod.getStockMinimo() + ")." + extra);
            redirectAttributes.addFlashAttribute("whatsappAlertaUrl", urlWa);
        }
    }
}
