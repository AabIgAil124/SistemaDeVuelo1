package pe.edu.pasajes.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pe.edu.pasajes.model.Promocion;
import pe.edu.pasajes.service.AuthService;
import pe.edu.pasajes.service.DatosEjemploService;

@Controller
@RequestMapping("/gestion/promociones")
public class PromocionController {

    private final DatosEjemploService datos;
    private final AuthService auth;

    public PromocionController(DatosEjemploService datos, AuthService auth) {
        this.datos = datos;
        this.auth = auth;
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("promociones", datos.promociones());
        return "promociones/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("promocion", new Promocion());
        return "promociones/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("promocion", datos.promocion(id).orElseThrow());
        return "promociones/form";
    }

    @PostMapping
    public String guardar(@ModelAttribute Promocion promocion, HttpSession session) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        datos.guardarPromocion(promocion);
        return "redirect:/gestion/promociones";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, HttpSession session) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        datos.eliminarPromocion(id);
        return "redirect:/gestion/promociones";
    }
}
