package es.ujaen.dae.reservahoteles.entidades;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.LocalDate;
/**
 *
 * @author fsc00016@red.ujaen.es
 */
public class Incidencia {
    private int id;  // Nuevo campo para ID único

    @NotBlank
    String tipo;

    @PastOrPresent
    LocalDate fecha;

    @NotBlank
    String descripcion;

    @NotBlank
    String localizacion;

    String estado;  // e.g., "pendiente", "en evaluación", "resuelta"

    @NotNull
    Usuario usuario;

    public Incidencia(String tipo, LocalDate fecha, String descripcion, String localizacion, String estado, Usuario usuario) {
        this.tipo = tipo;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.localizacion = localizacion;
        this.estado = estado;
        this.usuario = usuario;
    }

    // Getters y setters
    public int getId() { return id; }  // Getter para ID
    public void setId(int id) { this.id = id; }  // Setter para ID

    public String tipo() { return tipo; }
    public void tipo(String tipo) { this.tipo = tipo; }

    public LocalDate fecha() { return fecha; }
    public void fecha(LocalDate fecha) { this.fecha = fecha; }

    public String descripcion() { return descripcion; }
    public void descripcion(String descripcion) { this.descripcion = descripcion; }

    public String localizacion() { return localizacion; }
    public void localizacion(String localizacion) { this.localizacion = localizacion; }

    public String estado() { return estado; }
    public void estado(String estado) { this.estado = estado; }

    public Usuario usuario() { return usuario; }
    public void usuario(Usuario usuario) { this.usuario = usuario; }
}