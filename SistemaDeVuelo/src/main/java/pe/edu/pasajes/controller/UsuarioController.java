package pe.edu.pasajes.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pe.edu.pasajes.model.Usuario;
import pe.edu.pasajes.service.AuthService;
import pe.edu.pasajes.service.DatosEjemploService;

@Controller
@RequestMapping("/gestion/usuarios")
public class UsuarioController {

    private final DatosEjemploService datos;
    private final AuthService auth;

    public UsuarioController(DatosEjemploService datos, AuthService auth) {
        this.datos = datos;
        this.auth = auth;
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("usuarios", datos.usuarios());
        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("usuario", new Usuario());
        return "usuarios/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("usuario", datos.usuario(id).orElseThrow());
        return "usuarios/form";
    }

    @PostMapping
    public String guardar(@ModelAttribute Usuario usuario, HttpSession session) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        datos.guardarUsuario(usuario);
        return "redirect:/gestion/usuarios";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, HttpSession session) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        datos.eliminarUsuario(id);
        return "redirect:/gestion/usuarios";
    }
}
