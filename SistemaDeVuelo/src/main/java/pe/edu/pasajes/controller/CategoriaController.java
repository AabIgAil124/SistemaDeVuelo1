package pe.edu.pasajes.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pe.edu.pasajes.model.Categoria;
import pe.edu.pasajes.service.AuthService;
import pe.edu.pasajes.service.DatosEjemploService;

@Controller
@RequestMapping("/gestion/categorias")
public class CategoriaController {

    private final DatosEjemploService datos;
    private final AuthService auth;

    public CategoriaController(DatosEjemploService datos, AuthService auth) {
        this.datos = datos;
        this.auth = auth;
    }-

    @GetMapping
    public String listar(HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("categorias", datos.categorias());
        return "categorias/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("categoria", new Categoria());
        return "categorias/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("categoria", datos.categoria(id).orElseThrow());
        return "categorias/form";
    }

    @PostMapping
    public String guardar(@ModelAttribute Categoria categoria, HttpSession session) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        datos.guardarCategoria(categoria);
        return "redirect:/gestion/categorias";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, HttpSession session) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        datos.eliminarCategoria(id);
        return "redirect:/gestion/categorias";
    }
}
