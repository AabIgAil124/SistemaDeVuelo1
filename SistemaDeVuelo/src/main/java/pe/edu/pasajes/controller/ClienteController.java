package pe.edu.pasajes.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pe.edu.pasajes.model.Cliente;
import pe.edu.pasajes.service.AuthService;
import pe.edu.pasajes.service.DatosEjemploService;

@Controller
@RequestMapping("/gestion/clientes")
public class ClienteController {

    private final DatosEjemploService datos;
    private final AuthService auth;

    public ClienteController(DatosEjemploService datos, AuthService auth) {
        this.datos = datos;
        this.auth = auth;
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("clientes", datos.clientes());
        return "clientes/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("cliente", new Cliente());
        return "clientes/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("cliente", datos.cliente(id).orElseThrow());
        return "clientes/form";
    }

    @PostMapping
    public String guardar(@ModelAttribute Cliente cliente, HttpSession session) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        datos.guardarCliente(cliente);
        return "redirect:/gestion/clientes";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, HttpSession session) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        datos.eliminarCliente(id);
        return "redirect:/gestion/clientes";
    }
}
