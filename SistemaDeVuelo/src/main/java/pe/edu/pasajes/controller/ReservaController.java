package pe.edu.pasajes.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pe.edu.pasajes.model.Cliente;
import pe.edu.pasajes.model.Reserva;
import pe.edu.pasajes.model.Vuelo;
import pe.edu.pasajes.service.AuthService;
import pe.edu.pasajes.service.DatosEjemploService;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/gestion/reservas")
public class ReservaController {

    private static final Set<String> METODOS_PAGO_PERMITIDOS = Set.of("Tarjeta", "Yape/Plin", "Efectivo");

    private final DatosEjemploService datos;
    private final AuthService auth;

    public ReservaController(DatosEjemploService datos, AuthService auth) {
        this.datos = datos;
        this.auth = auth;
    }

    @GetMapping
    public String listar(HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        model.addAttribute("reservas", datos.reservas());
        return "reservas/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        Reserva reserva = new Reserva();
        reserva.setCantidadPasajes(1);
        reserva.setEstado("Pendiente");
        reserva.setMetodoPago("Tarjeta");
        model.addAttribute("reserva", reserva);
        model.addAttribute("vuelos", datos.vuelos());
        cargarDatosFormulario(model, null, null);
        return "reservas/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, HttpSession session, Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        Reserva reserva = datos.reserva(id).orElseThrow();
        model.addAttribute("reserva", reserva);
        model.addAttribute("vuelos", datos.vuelos());
        cargarDatosFormulario(model, reserva.getVuelo() != null ? reserva.getVuelo().getId() : null, reserva.getId());
        return "reservas/form";
    }

    @PostMapping
    public String guardar(@ModelAttribute Reserva reserva,
                          @RequestParam String clienteNombre,
                          @RequestParam String clienteDocumento,
                          @RequestParam String clienteEmail,
                          @RequestParam String clienteTelefono,
                          @RequestParam Long vueloId,
                          @RequestParam String asientosSeleccionados,
                          HttpSession session,
                          Model model) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;

        Vuelo vuelo = datos.vuelo(vueloId).orElseThrow();
        List<String> asientos = Arrays.stream(asientosSeleccionados.split(","))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .distinct()
                .collect(Collectors.toList());
        Integer cantidadPasajes = reserva.getCantidadPasajes();
        Set<String> ocupados = datos.asientosOcupados(vueloId, reserva.getId());
        int limitePasajes = datos.limitePasajesDisponibles(vueloId, reserva.getId());

        if (cantidadPasajes == null || cantidadPasajes < 1 || cantidadPasajes > limitePasajes
                || asientos.size() != cantidadPasajes
                || asientos.stream().anyMatch(ocupados::contains)) {
            reserva.setVuelo(vuelo);
            reserva.setAsientos(asientosSeleccionados);
            reserva.setCliente(new Cliente(null, clienteNombre, clienteDocumento, clienteEmail, clienteTelefono));
            model.addAttribute("reserva", reserva);
            model.addAttribute("vuelos", datos.vuelos());
            model.addAttribute("errorReserva", "Selecciona entre 1 y " + limitePasajes
                    + " asiento(s) disponible(s) para guardar la reserva.");
            cargarDatosFormulario(model, vueloId, reserva.getId());
            return "reservas/form";
        }

        if (!METODOS_PAGO_PERMITIDOS.contains(reserva.getMetodoPago())) {
            reserva.setVuelo(vuelo);
            reserva.setAsientos(asientosSeleccionados);
            reserva.setCliente(new Cliente(null, clienteNombre, clienteDocumento, clienteEmail, clienteTelefono));
            model.addAttribute("reserva", reserva);
            model.addAttribute("vuelos", datos.vuelos());
            model.addAttribute("errorReserva", "Selecciona un metodo de pago valido.");
            cargarDatosFormulario(model, vueloId, reserva.getId());
            return "reservas/form";
        }

        Cliente cliente = datos.registrarCliente(clienteNombre, clienteDocumento, clienteEmail, clienteTelefono);
        reserva.setCliente(cliente);
        reserva.setVuelo(vuelo);
        reserva.setTotal(vuelo.getPrecio().multiply(BigDecimal.valueOf(cantidadPasajes)));
        reserva.setAsientos(String.join(", ", asientos));
        reserva.setUsuarioCliente("Cliente");
        datos.guardarReserva(reserva);
        return "redirect:/gestion/reservas";
    }

    @PostMapping("/{id}/eliminar")
    public String eliminar(@PathVariable Long id, HttpSession session) {
        String redirect = auth.redirigirSiNoAdmin(session);
        if (redirect != null) return redirect;
        datos.eliminarReserva(id);
        return "redirect:/gestion/reservas";
    }

    private void cargarDatosFormulario(Model model, Long vueloSeleccionadoId, Long reservaIdExcluida) {
        Long vueloBaseId = vueloSeleccionadoId != null
                ? vueloSeleccionadoId
                : datos.vuelos().stream().findFirst().map(Vuelo::getId).orElse(null);
        Map<Long, String> ocupadosPorVuelo = datos.vuelos().stream()
                .collect(Collectors.toMap(Vuelo::getId,
                        vuelo -> String.join(",", datos.asientosOcupados(vuelo.getId(), reservaIdExcluida))));
        Map<Long, Integer> limitesPorVuelo = datos.vuelos().stream()
                .collect(Collectors.toMap(Vuelo::getId,
                        vuelo -> datos.limitePasajesDisponibles(vuelo.getId(), reservaIdExcluida)));
        model.addAttribute("vueloSeleccionadoId", vueloBaseId);
        model.addAttribute("ocupadosPorVuelo", ocupadosPorVuelo);
        model.addAttribute("limitesPorVuelo", limitesPorVuelo);
    }
}
