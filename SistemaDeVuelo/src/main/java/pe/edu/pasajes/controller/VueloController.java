package pe.edu.pasajes.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.validation.BindingResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import pe.edu.pasajes.model.Vuelo;
import pe.edu.pasajes.service.AuthService;
import pe.edu.pasajes.service.DatosEjemploService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/gestion/vuelos")
public class VueloController {

    private static final List<String> LUGARES_PERU = List.of(
            "Amazonas", "Ancash", "Apurimac", "Arequipa", "Ayacucho", "Cajamarca", "Callao",
            "Cusco", "Huancavelica", "Huanuco", "Ica", "Junin", "La Libertad", "Lambayeque",
            "Lima", "Loreto", "Madre de Dios", "Moquegua", "Pasco", "Piura", "Puno",
            "San Martin", "Tacna", "Tumbes", "Ucayali"
    );
    private static final Set<String> LUGARES_PERU_VALIDOS = Set.copyOf(LUGARES_PERU);

    private final DatosEjemploService datos;
    private final AuthService auth;

    public VueloController(DatosEjemploService datos, AuthService auth) {
        this.datos = datos;
        this.auth = auth;
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("vuelos", datos.vuelos());
        return "vuelos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("vuelo", new Vuelo());
        cargarDatosFormulario(model);
        return "vuelos/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("vuelo", datos.vuelo(id).orElseThrow());
        cargarDatosFormulario(model);
        return "vuelos/form";
    }

    @PostMapping
    public String guardar(@ModelAttribute Vuelo vuelo, BindingResult bindingResult,
                          @RequestParam Long categoriaId, @RequestParam String precio,
                          HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;

        if (bindingResult.hasErrors() || !precioValido(precio) || !vueloValido(vuelo)) {
            model.addAttribute("vuelo", vuelo);
            model.addAttribute("errorVuelo", "Completa el vuelo con origen/destino validos, asientos entre 15 y 24, y precio numerico.");
            cargarDatosFormulario(model);
            return "vuelos/form";
        }

        vuelo.setPrecio(new BigDecimal(precio));
        vuelo.setCategoria(datos.categoria(categoriaId).orElseThrow());
        datos.guardarVuelo(vuelo);
        return "redirect:/gestion/vuelos";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, HttpSession session) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        datos.eliminarVuelo(id);
        return "redirect:/gestion/vuelos";
    }

    private void cargarDatosFormulario(Model model) {
        model.addAttribute("categorias", datos.categorias());
        model.addAttribute("lugaresPeru", LUGARES_PERU);
    }

    private boolean vueloValido(Vuelo vuelo) {
        return LUGARES_PERU_VALIDOS.contains(vuelo.getOrigen())
                && LUGARES_PERU_VALIDOS.contains(vuelo.getDestino())
                && vuelo.getAsientosDisponibles() != null
                && vuelo.getAsientosDisponibles() >= 15
                && vuelo.getAsientosDisponibles() <= 24
                && vuelo.getPrecio() != null
                && vuelo.getPrecio().compareTo(BigDecimal.ZERO) >= 0;
    }

    private boolean precioValido(String precio) {
        return precio != null && precio.matches("[0-9]+(\\.[0-9]{1,2})?");
    }
}
