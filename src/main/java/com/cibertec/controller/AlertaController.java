package com.cibertec.controller;

import com.cibertec.entity.Usuario;
import com.cibertec.service.AlertaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AlertaController {

    @Autowired
    private AlertaService alertaService;

    @GetMapping("/alertas")
    public String mostrarCentroAlertas(@RequestParam(required = false) String telefono,
                                       HttpSession session,
                                       Model model) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        String telFinal = (telefono == null || telefono.isBlank()) ? alertaService.getDefaultPhone() : telefono;
        String mensaje = alertaService.generarMensajeConsolidadoWhatsApp();
        String urlWhatsApp = alertaService.construirUrlWhatsApp(telFinal, mensaje);

        model.addAttribute("usuario", user);
        model.addAttribute("productosBajoStock", alertaService.listarProductosBajoStockMinimo());
        model.addAttribute("lotesCriticos", alertaService.listarLotesCriticosRojo());
        model.addAttribute("mensajeWhatsApp", mensaje);
        model.addAttribute("urlWhatsApp", urlWhatsApp);
        model.addAttribute("telefono", telFinal);
        model.addAttribute("autoActivo", alertaService.isAutoWhatsAppActivo());
        return "alertas";
    }

    @PostMapping("/alertas/enviar-auto")
    public String enviarAutomatico(HttpSession session, RedirectAttributes redirectAttributes) {
        Usuario user = (Usuario) session.getAttribute("usuarioLogueado");
        if (user == null) return "redirect:/login";
        if (!"ADMINISTRADOR".equals(user.getRol())) return "redirect:/lotes";

        String mensaje = alertaService.generarMensajeConsolidadoWhatsApp();
        boolean enviado = alertaService.enviarAutomaticoCallMeBot(mensaje);
        if (enviado) {
            redirectAttributes.addFlashAttribute("exito",
                    "Alerta enviada automáticamente en segundo plano al WhatsApp +" + alertaService.getDefaultPhone() + ".");
        } else {
            redirectAttributes.addFlashAttribute("error",
                    "El envío automático (CallMeBot) no está activado con WHATSAPP_APIKEY; usa el botón verde de WhatsApp Web.");
        }
        return "redirect:/alertas";
    }
}
