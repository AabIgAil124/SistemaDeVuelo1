package pe.edu.pasajes.model;

public class Cliente {

    private Long id;
    private String nombres;
    private String documento;
    private String email;
    private String telefono;

    public Cliente() {
    }

    public Cliente(Long id, String nombres, String documento, String email, String telefono) {
        this.id = id;
        this.nombres = nombres;
        this.documento = documento;
        this.email = email;
        this.telefono = telefono;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}
