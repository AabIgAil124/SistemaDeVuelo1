package pe.edu.pasajes.service;

import org.springframework.stereotype.Service;
import pe.edu.pasajes.model.Categoria;
import pe.edu.pasajes.model.Cliente;
import pe.edu.pasajes.model.Promocion;
import pe.edu.pasajes.model.Reserva;
import pe.edu.pasajes.model.Usuario;
import pe.edu.pasajes.model.Vuelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DatosEjemploService {

    public static final int MAX_PASAJES_POR_OPERACION = 24;

    private final List<Categoria> categorias = new ArrayList<>();
    private final List<Vuelo> vuelos = new ArrayList<>();
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Reserva> reservas = new ArrayList<>();
    private final List<Promocion> promociones = new ArrayList<>();

    private long categoriaId = 4;
    private long vueloId = 4;
    private long usuarioId = 4;
    private long clienteId = 3;
    private long reservaId = 3;
    private long promocionId = 4;

    public DatosEjemploService() {
        Categoria economica = new Categoria(1L, "Economica", "Tarifa basica para viajes nacionales", "Equipaje de mano");
        Categoria ejecutiva = new Categoria(2L, "Ejecutiva", "Mayor comodidad y prioridad", "Equipaje en bodega");
        Categoria flexible = new Categoria(3L, "Flexible", "Permite cambio de fecha", "Cambio sin penalidad");
        categorias.addAll(List.of(economica, ejecutiva, flexible));

        Vuelo cusco = new Vuelo(1L, "AVP-101", "Lima", "Cusco", LocalDateTime.of(2026, 5, 12, 8, 30), 24, new BigDecimal("189.90"), economica);
        Vuelo arequipa = new Vuelo(2L, "AVP-204", "Lima", "Arequipa", LocalDateTime.of(2026, 5, 13, 14, 10), 24, new BigDecimal("219.00"), ejecutiva);
        Vuelo tarapoto = new Vuelo(3L, "AVP-318", "Lima", "Tarapoto", LocalDateTime.of(2026, 5, 14, 10, 45), 24, new BigDecimal("249.50"), flexible);
        vuelos.addAll(List.of(cusco, arequipa, tarapoto));

        Cliente juan = new Cliente(1L, "Juan Perez", "DNI 45678912", "juan@mail.com", "987654321");
        Cliente maria = new Cliente(2L, "Maria Lopez", "DNI 45881236", "maria@mail.com", "987654322");
        clientes.addAll(List.of(juan, maria));

        reservas.add(new Reserva(1L, juan, cusco, 2, new BigDecimal("379.80"), "Confirmada"));
        reservas.add(new Reserva(2L, maria, arequipa, 1, new BigDecimal("219.00"), "Pendiente"));

        usuarios.add(new Usuario(1L, "admin", "Administrador General", "admin@aeropasajes.pe", "Administrador", true));
        usuarios.add(new Usuario(2L, "ventas", "Operador de Ventas", "ventas@aeropasajes.pe", "Vendedor", true));
        usuarios.add(new Usuario(3L, "soporte", "Mesa de Ayuda", "soporte@aeropasajes.pe", "Soporte", true));

        promociones.add(new Promocion(1L, "Escapada a Cusco", "Lima - Cusco", new BigDecimal("159.00"), LocalDate.of(2026, 6, 30)));
        promociones.add(new Promocion(2L, "Ruta del sur", "Lima - Arequipa", new BigDecimal("179.00"), LocalDate.of(2026, 5, 31)));
        promociones.add(new Promocion(3L, "Sol y selva", "Lima - Tarapoto", new BigDecimal("199.00"), LocalDate.of(2026, 6, 15)));
    }

    public List<Categoria> categorias() { return categorias; }
    public List<Vuelo> vuelos() { return vuelos; }
    public List<Usuario> usuarios() { return usuarios; }
    public List<Cliente> clientes() { return clientes; }
    public List<Reserva> reservas() {
        actualizarReservasVencidas();
        return reservas;
    }
    public List<Promocion> promociones() { return promociones; }

    public Optional<Categoria> categoria(Long id) { return categorias.stream().filter(item -> item.getId().equals(id)).findFirst(); }
    public Optional<Vuelo> vuelo(Long id) { return vuelos.stream().filter(item -> item.getId().equals(id)).findFirst(); }
    public Optional<Usuario> usuario(Long id) { return usuarios.stream().filter(item -> item.getId().equals(id)).findFirst(); }
    public Optional<Cliente> cliente(Long id) { return clientes.stream().filter(item -> item.getId().equals(id)).findFirst(); }
    public Optional<Reserva> reserva(Long id) { return reservas.stream().filter(item -> item.getId().equals(id)).findFirst(); }
    public Optional<Usuario> usuarioPorNombre(String usuario) {
        return usuarios.stream().filter(item -> usuario != null && usuario.equalsIgnoreCase(item.getUsuario())).findFirst();
    }

    public List<Reserva> reservasPorUsuario(String usuario) {
        actualizarReservasVencidas();
        return reservas.stream()
                .filter(item -> usuario != null && usuario.equals(item.getUsuarioCliente()))
                .collect(Collectors.toList());
    }

    public Set<String> asientosOcupados(Long vueloId) {
        return asientosOcupados(vueloId, null);
    }

    public Set<String> asientosOcupados(Long vueloId, Long reservaIdExcluida) {
        actualizarReservasVencidas();
        return reservas.stream()
                .filter(item -> item.getVuelo() != null && item.getVuelo().getId().equals(vueloId))
                .filter(item -> reservaIdExcluida == null || !item.getId().equals(reservaIdExcluida))
                .filter(item -> !item.isVencida())
                .filter(item -> item.getAsientos() != null && !"Sin asignar".equals(item.getAsientos()))
                .flatMap(item -> Arrays.stream(item.getAsientos().split(",")))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .collect(Collectors.toSet());
    }

    public int limitePasajesDisponibles(Long vueloId) {
        return limitePasajesDisponibles(vueloId, null);
    }

    public int limitePasajesDisponibles(Long vueloId, Long reservaIdExcluida) {
        Vuelo vuelo = vuelo(vueloId).orElse(null);
        if (vuelo == null || vuelo.getAsientosDisponibles() == null) {
            return 0;
        }

        int ocupados = asientosOcupados(vueloId, reservaIdExcluida).size();
        int libresSegunVuelo = Math.max(0, vuelo.getAsientosDisponibles() - ocupados);
        int libresSegunMapa = Math.max(0, MAX_PASAJES_POR_OPERACION - ocupados);
        return Math.min(MAX_PASAJES_POR_OPERACION, Math.min(libresSegunVuelo, libresSegunMapa));
    }

    public void guardarCategoria(Categoria categoria) {
        if (categoria.getId() == null) {
            categoria.setId(categoriaId++);
            categorias.add(categoria);
            return;
        }
        categoria(categoria.getId()).ifPresent(actual -> {
            actual.setNombre(categoria.getNombre());
            actual.setDescripcion(categoria.getDescripcion());
            actual.setBeneficio(categoria.getBeneficio());
        });
    }

    public void guardarVuelo(Vuelo vuelo) {
        if (vuelo.getId() == null) {
            vuelo.setId(vueloId++);
            vuelos.add(vuelo);
            return;
        }
        vuelo(vuelo.getId()).ifPresent(actual -> {
            actual.setCodigo(vuelo.getCodigo());
            actual.setOrigen(vuelo.getOrigen());
            actual.setDestino(vuelo.getDestino());
            actual.setFechaSalida(vuelo.getFechaSalida());
            actual.setAsientosDisponibles(vuelo.getAsientosDisponibles());
            actual.setPrecio(vuelo.getPrecio());
            actual.setCategoria(vuelo.getCategoria());
        });
    }

    public void guardarUsuario(Usuario usuario) {
        if (usuario.getId() == null) {
            usuario.setId(usuarioId++);
            usuarios.add(usuario);
            return;
        }
        usuario(usuario.getId()).ifPresent(actual -> {
            actual.setUsuario(usuario.getUsuario());
            actual.setNombreCompleto(usuario.getNombreCompleto());
            actual.setEmail(usuario.getEmail());
            actual.setRol(usuario.getRol());
            actual.setActivo(usuario.isActivo());
        });
    }

    public void guardarCliente(Cliente cliente) {
        if (cliente.getId() == null) {
            cliente.setId(clienteId++);
            clientes.add(cliente);
            return;
        }
        cliente(cliente.getId()).ifPresent(actual -> {
            actual.setNombres(cliente.getNombres());
            actual.setDocumento(cliente.getDocumento());
            actual.setEmail(cliente.getEmail());
            actual.setTelefono(cliente.getTelefono());
        });
    }

    public Cliente registrarCliente(String nombres, String documento, String email, String telefono) {
        Cliente cliente = new Cliente(clienteId++, nombres, documento, email, telefono);
        clientes.add(cliente);
        return cliente;
    }

    public void guardarReserva(Reserva reserva) {
        if (reserva.getId() == null) {
            reserva.setId(reservaId++);
            reservas.add(reserva);
            return;
        }
        reserva(reserva.getId()).ifPresent(actual -> {
            actual.setCliente(reserva.getCliente());
            actual.setVuelo(reserva.getVuelo());
            actual.setCantidadPasajes(reserva.getCantidadPasajes());
            actual.setTotal(reserva.getTotal());
            actual.setEstado(reserva.getEstado());
            actual.setMetodoPago(reserva.getMetodoPago());
            actual.setAsientos(reserva.getAsientos());
            actual.setUsuarioCliente(reserva.getUsuarioCliente());
        });
    }

    public void guardarPromocion(Promocion promocion) {
        if (promocion.getId() == null) {
            promocion.setId(promocionId++);
            promociones.add(promocion);
            return;
        }
        promocion(promocion.getId()).ifPresent(actual -> {
            actual.setTitulo(promocion.getTitulo());
            actual.setRuta(promocion.getRuta());
            actual.setPrecioOferta(promocion.getPrecioOferta());
            actual.setVigenteHasta(promocion.getVigenteHasta());
        });
    }

    public void eliminarCategoria(Long id) { categorias.removeIf(item -> item.getId().equals(id)); }
    public void eliminarVuelo(Long id) { vuelos.removeIf(item -> item.getId().equals(id)); }
    public void eliminarUsuario(Long id) { usuarios.removeIf(item -> item.getId().equals(id)); }
    public void eliminarCliente(Long id) { clientes.removeIf(item -> item.getId().equals(id)); }
    public void eliminarReserva(Long id) { reservas.removeIf(item -> item.getId().equals(id)); }
    public void eliminarPromocion(Long id) { promociones.removeIf(item -> item.getId().equals(id)); }

    public boolean reservaPerteneceAUsuario(Long id, String usuario) {
        return reserva(id)
                .map(item -> usuario != null && usuario.equals(item.getUsuarioCliente()))
                .orElse(false);
    }

    public boolean confirmarReserva(Long id, String usuario) {
        actualizarReservasVencidas();
        Optional<Reserva> reserva = reserva(id);
        if (reserva.isEmpty() || !reservaPerteneceAUsuario(id, usuario) || reserva.get().isVencida()) {
            return false;
        }
        reserva.get().setEstado("Confirmada");
        return true;
    }

    public boolean eliminarReservaDeUsuario(Long id, String usuario) {
        if (!reservaPerteneceAUsuario(id, usuario)) {
            return false;
        }
        return reservas.removeIf(item -> item.getId().equals(id));
    }

    public void eliminarReservasDeUsuario(List<Long> ids, String usuario) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        reservas.removeIf(item -> ids.contains(item.getId())
                && usuario != null
                && usuario.equals(item.getUsuarioCliente()));
    }

    private void actualizarReservasVencidas() {
        LocalDateTime ahora = LocalDateTime.now();
        reservas.stream()
                .filter(Reserva::isReservaPendiente)
                .filter(item -> item.getFechaLimitePago() != null && item.getFechaLimitePago().isBefore(ahora))
                .forEach(item -> item.setEstado("Vencida"));
    }
    
    public Optional<Promocion> promocion(Long id) { return promociones.stream().filter(item -> item.getId().equals(id)).findFirst(); }
}
