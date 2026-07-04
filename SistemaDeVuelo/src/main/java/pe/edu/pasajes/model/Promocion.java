package pe.edu.pasajes.model;

import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Promocion {

    private Long id;
    private String titulo;
    private String ruta;
    private BigDecimal precioOferta;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate vigenteHasta;

    public Promocion() {
    }

    public Promocion(Long id, String titulo, String ruta, BigDecimal precioOferta, LocalDate vigenteHasta) {
        this.id = id;
        this.titulo = titulo;
        this.ruta = ruta;
        this.precioOferta = precioOferta;
        this.vigenteHasta = vigenteHasta;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
    }

    public BigDecimal getPrecioOferta() {
        return precioOferta;
    }

    public void setPrecioOferta(BigDecimal precioOferta) {
        this.precioOferta = precioOferta;
    }

    public LocalDate getVigenteHasta() {
        return vigenteHasta;
    }

    public void setVigenteHasta(LocalDate vigenteHasta) {
        this.vigenteHasta = vigenteHasta;
    }
}
