package pe.edu.pasajes.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Reserva {

    private Long id;
    private Cliente cliente;
    private Vuelo vuelo;
    private Integer cantidadPasajes;
    private BigDecimal total;
    private String estado;
    private String metodoPago;
    private String asientos;
    private String usuarioCliente;
    private LocalDateTime fechaRegistro;

    public Reserva() {
        this.fechaRegistro = LocalDateTime.now();
    }

    public Reserva(Long id, Cliente cliente, Vuelo vuelo, Integer cantidadPasajes, BigDecimal total, String estado) {
        this(id, cliente, vuelo, cantidadPasajes, total, estado, "No especificado");
    }

    public Reserva(Long id, Cliente cliente, Vuelo vuelo, Integer cantidadPasajes, BigDecimal total, String estado,
                   String metodoPago) {
        this(id, cliente, vuelo, cantidadPasajes, total, estado, metodoPago, "Sin asignar", null);
    }

    public Reserva(Long id, Cliente cliente, Vuelo vuelo, Integer cantidadPasajes, BigDecimal total, String estado,
                   String metodoPago, String asientos, String usuarioCliente) {
        this.id = id;
        this.cliente = cliente;
        this.vuelo = vuelo;
        this.cantidadPasajes = cantidadPasajes;
        this.total = total;
        this.estado = estado;
        this.metodoPago = metodoPago;
        this.asientos = asientos;
        this.usuarioCliente = usuarioCliente;
        this.fechaRegistro = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Vuelo getVuelo() {
        return vuelo;
    }

    public void setVuelo(Vuelo vuelo) {
        this.vuelo = vuelo;
    }

    public Integer getCantidadPasajes() {
        return cantidadPasajes;
    }

    public void setCantidadPasajes(Integer cantidadPasajes) {
        this.cantidadPasajes = cantidadPasajes;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getAsientos() {
        return asientos;
    }

    public void setAsientos(String asientos) {
        this.asientos = asientos;
    }

    public String getUsuarioCliente() {
        return usuarioCliente;
    }

    public void setUsuarioCliente(String usuarioCliente) {
        this.usuarioCliente = usuarioCliente;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public boolean isCompra() {
        return "Confirmada".equalsIgnoreCase(estado);
    }

    public boolean isVencida() {
        return "Vencida".equalsIgnoreCase(estado);
    }

    public boolean isReservaPendiente() {
        return "Pendiente".equalsIgnoreCase(estado);
    }

    public String getTipoOperacion() {
        return isCompra() ? "Compra" : "Reserva";
    }

    public LocalDateTime getFechaLimitePago() {
        if (fechaRegistro == null) {
            return null;
        }
        return fechaRegistro.plusHours(24);
    }
}
