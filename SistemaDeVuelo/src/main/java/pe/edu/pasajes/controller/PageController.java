package pe.edu.pasajes.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.edu.pasajes.model.Cliente;
import pe.edu.pasajes.model.Reserva;
import pe.edu.pasajes.model.Vuelo;
import pe.edu.pasajes.model.Usuario;
import pe.edu.pasajes.service.AuthService;
import pe.edu.pasajes.service.DatosEjemploService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class PageController {

    private static final Set<String> METODOS_PAGO_PERMITIDOS = Set.of("Tarjeta", "Yape/Plin", "Efectivo");

    private final DatosEjemploService datos;
    private final AuthService auth;

    public PageController(DatosEjemploService datos, AuthService auth) {
        this.datos = datos;
        this.auth = auth;
    }

    @GetMapping({"/", "/login"})
    public String login(HttpSession session) {
        if (auth.estaLogueado(session)) {
            return "redirect:/main";
        }
        return "login";
    }

    @PostMapping("/login")
    public String iniciarSesion(@RequestParam String usuario, @RequestParam String password,
                                HttpSession session, Model model) {
        if (auth.login(usuario, password, session)) {
            return "redirect:/main";
        }
        model.addAttribute("error", "Usuario o contrasena incorrectos.");
        return "login";
    }

    @GetMapping("/salir")
    public String salir(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/registro")
    public String registro(Model model) {
        return "registro";
    }

    @PostMapping("/registro")
    public String registroNuevoUsuario(@RequestParam String usuario,
                                        @RequestParam String nombre,
                                        @RequestParam String email,
                                        @RequestParam String password,
                                        @RequestParam String confirmPassword,
                                        Model model) {
        if (usuario == null || usuario.trim().isEmpty() || usuario.length() < 4) {
            model.addAttribute("error", "Usuario debe tener al menos 4 caracteres.");
            return "registro";
        }

        if (datos.usuarioPorNombre(usuario).isPresent()) {
            model.addAttribute("error", "Este usuario ya existe. Elige otro.");
            model.addAttribute("usuario", usuario);
            return "registro";
        }

        if (password == null || password.length() < 6) {
            model.addAttribute("error", "Contraseña debe tener al menos 6 caracteres.");
            model.addAttribute("usuario", usuario);
            return "registro";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("error", "Las contraseñas no coinciden.");
            model.addAttribute("usuario", usuario);
            return "registro";
        }

        Usuario nuevoUsuario = new Usuario(null, usuario, nombre, email, AuthService.ROL_CLIENTE, true);
        datos.guardarUsuario(nuevoUsuario);
        
        model.addAttribute("success", "¡Registro exitoso! Ahora puedes iniciar sesión.");
        model.addAttribute("usuario", usuario);
        return "registro";
    }

    @GetMapping("/main")
    public String main(HttpSession session, Model model) {
        model.addAttribute("usuario", session.getAttribute("usuario") != null ? session.getAttribute("usuario") : "Visitante");
        model.addAttribute("vuelos", datos.vuelos());
        if (session.getAttribute("usuario") != null && AuthService.ROL_CLIENTE.equals(session.getAttribute("rol"))) {
            model.addAttribute("misReservas", datos.reservasPorUsuario(String.valueOf(session.getAttribute("usuario"))));
        }
        return "main";
    }

    @GetMapping("/comprar-pasaje")
    public String formularioCompra(@RequestParam Long vueloId,
                                   @RequestParam(defaultValue = "compra") String operacion,
                                   HttpSession session,
                                   Model model) {
        Vuelo vuelo = datos.vuelo(vueloId).orElseThrow();
        model.addAttribute("usuario", session.getAttribute("usuario") != null ? session.getAttribute("usuario") : "Visitante");
        model.addAttribute("vuelo", vuelo);
        model.addAttribute("operacion", operacion);
        model.addAttribute("asientosOcupados", datos.asientosOcupados(vueloId));
        model.addAttribute("limitePasajes", datos.limitePasajesDisponibles(vueloId));
        return "comprar-pasaje";
    }

    @PostMapping("/comprar-pasaje")
    public String comprarPasaje(@RequestParam String nombres,
                                @RequestParam String documento,
                                @RequestParam String email,
                                @RequestParam String telefono,
                                @RequestParam Long vueloId,
                                @RequestParam Integer cantidadPasajes,
                                @RequestParam String operacion,
                                @RequestParam String metodoPago,
                                @RequestParam String asientosSeleccionados,
                                HttpSession session,
                                Model model) {
        Vuelo vuelo = datos.vuelo(vueloId).orElseThrow();
        List<String> asientos = Arrays.stream(asientosSeleccionados.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .distinct()
                .collect(Collectors.toList());
        Set<String> ocupados = datos.asientosOcupados(vueloId);
        int limitePasajes = datos.limitePasajesDisponibles(vueloId);

        if (cantidadPasajes == null || cantidadPasajes < 1 || cantidadPasajes > limitePasajes) {
            model.addAttribute("usuario", session.getAttribute("usuario") != null ? session.getAttribute("usuario") : "Visitante");
            model.addAttribute("vuelo", vuelo);
            model.addAttribute("operacion", operacion);
            model.addAttribute("asientosOcupados", ocupados);
            model.addAttribute("limitePasajes", limitePasajes);
            model.addAttribute("errorCompra", "La cantidad de pasajes debe estar entre 1 y " + limitePasajes
                    + ", segun los asientos disponibles.");
            return "comprar-pasaje";
        }

        if (!METODOS_PAGO_PERMITIDOS.contains(metodoPago)) {
            model.addAttribute("usuario", session.getAttribute("usuario") != null ? session.getAttribute("usuario") : "Visitante");
            model.addAttribute("vuelo", vuelo);
            model.addAttribute("operacion", operacion);
            model.addAttribute("asientosOcupados", ocupados);
            model.addAttribute("limitePasajes", limitePasajes);
            model.addAttribute("errorCompra", "Selecciona un metodo de pago valido.");
            return "comprar-pasaje";
        }

        if (asientos.size() != cantidadPasajes || asientos.stream().anyMatch(ocupados::contains)) {
            model.addAttribute("usuario", session.getAttribute("usuario") != null ? session.getAttribute("usuario") : "Visitante");
            model.addAttribute("vuelo", vuelo);
            model.addAttribute("operacion", operacion);
            model.addAttribute("asientosOcupados", ocupados);
            model.addAttribute("limitePasajes", limitePasajes);
            model.addAttribute("errorCompra", "Selecciona exactamente " + cantidadPasajes
                    + " asiento(s) disponible(s) para continuar.");
            return "comprar-pasaje";
        }

        Cliente cliente = datos.registrarCliente(nombres, documento, email, telefono);
        BigDecimal total = vuelo.getPrecio().multiply(BigDecimal.valueOf(cantidadPasajes));
        String estado = "compra".equals(operacion) ? "Confirmada" : "Pendiente";

        Reserva reserva = new Reserva(null, cliente, vuelo, cantidadPasajes, total, estado, metodoPago,
                String.join(", ", asientos), String.valueOf(session.getAttribute("usuario") != null ? session.getAttribute("usuario") : "Visitante"));
        datos.guardarReserva(reserva);

        model.addAttribute("usuario", session.getAttribute("usuario") != null ? session.getAttribute("usuario") : "Visitante");
        model.addAttribute("vuelo", vuelo);
        model.addAttribute("operacion", operacion);
        model.addAttribute("asientosOcupados", datos.asientosOcupados(vueloId));
        model.addAttribute("limitePasajes", datos.limitePasajesDisponibles(vueloId));
        model.addAttribute("mensajeCompra", "Confirmada".equals(estado)
                ? "Compra registrada correctamente. Asientos: " + reserva.getAsientos() + ". Total: S/ " + total
                + ". Metodo de pago: " + metodoPago
                : "Reserva registrada correctamente. Asientos: " + reserva.getAsientos() + ". Total estimado: S/ "
                + total + ". Metodo de pago: " + metodoPago);
        return "comprar-pasaje";
    }

    @PostMapping("/mis-reservas/{id}/eliminar")
    public String eliminarMiReserva(@PathVariable Long id, HttpSession session) {
        String redirect = auth.redirigirSiNoLogueado(session);
        if (redirect != null) {
            return redirect;
        }
        datos.eliminarReservaDeUsuario(id, String.valueOf(session.getAttribute("usuario")));
        return "redirect:/main";
    }

    @PostMapping("/mis-reservas/vaciar")
    public String vaciarHistorial(@RequestParam(required = false) List<Long> movimientos,
                                  HttpSession session) {
        String redirect = auth.redirigirSiNoLogueado(session);
        if (redirect != null) {
            return redirect;
        }
        datos.eliminarReservasDeUsuario(movimientos, String.valueOf(session.getAttribute("usuario")));
        return "redirect:/main";
    }

    @PostMapping("/mis-reservas/{id}/pagar")
    public String pagarMiReserva(@PathVariable Long id, HttpSession session) {
        String redirect = auth.redirigirSiNoLogueado(session);
        if (redirect != null) {
            return redirect;
        }
        datos.confirmarReserva(id, String.valueOf(session.getAttribute("usuario")));
        return "redirect:/main";
    }

    @GetMapping("/mis-reservas/{id}/ticket")
    public ResponseEntity<String> descargarTicket(@PathVariable Long id, HttpSession session) {
        String redirect = auth.redirigirSiNoLogueado(session);
        if (redirect != null || !datos.reservaPerteneceAUsuario(id, String.valueOf(session.getAttribute("usuario")))) {
            return ResponseEntity.notFound().build();
        }

        Reserva reserva = datos.reserva(id).orElseThrow();
        String ticket = "AeroPasajes - Ticket de compra\n"
                + "Estado: " + reserva.getEstado() + "\n"
                + "Codigo: " + reserva.getVuelo().getCodigo() + "\n"
                + "Vuelo: " + reserva.getVuelo().getOrigen() + " - " + reserva.getVuelo().getDestino() + "\n"
                + "Fecha y hora de vuelo: " + reserva.getVuelo().getFechaSalida() + "\n"
                + "Asiento(s): " + reserva.getAsientos() + "\n"
                + "Nombre del pasajero: " + reserva.getCliente().getNombres() + "\n"
                + "Documento: " + reserva.getCliente().getDocumento() + "\n"
                + "Cantidad de pasajes: " + reserva.getCantidadPasajes() + "\n"
                + "Precio total: S/ " + reserva.getTotal() + "\n"
                + "Metodo de pago: " + reserva.getMetodoPago() + "\n";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=ticket-" + reserva.getId() + ".txt")
                .contentType(MediaType.TEXT_PLAIN)
                .body(ticket);
    }

    @GetMapping("/contacto")
    public String contacto(HttpSession session) {
        String redirect = auth.redirigirSiNoLogueado(session);
        if (redirect != null) {
            return redirect;
        }
        return "contacto";
    }

    @PostMapping("/contacto")
    public String enviarContacto(@RequestParam String nombre, HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoLogueado(session);
        if (redirect != null) {
            return redirect;
        }
        model.addAttribute("mensaje", "Gracias " + nombre + ", nuestro equipo de ventas te contactara pronto.");
        return "contacto";
    }

    @GetMapping("/gestion")
    public String gestion(HttpSession session) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) {
            return redirect;
        }
        return "gestion";
    }

    @GetMapping("/publicidad")
    public String publicidad(HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoLogueado(session);
        if (redirect != null) {
            return redirect;
        }
        model.addAttribute("promociones", datos.promociones());
        return "publicidad";
    }

    @GetMapping("/documentacion")
    public String documentacion(HttpSession session) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) {
            return redirect;
        }
        return "documentacion";
    }

    @GetMapping("/gestion/metricas")
    public String metricas(HttpSession session) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) {
            return redirect;
        }
        return "metricas";
    }
}
