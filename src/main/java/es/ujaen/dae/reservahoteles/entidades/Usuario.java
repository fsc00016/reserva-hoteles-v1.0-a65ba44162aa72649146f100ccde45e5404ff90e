package es.ujaen.dae.reservahoteles.entidades;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Past;  // Nueva importación para validación de fecha
import java.time.LocalDate;

/**
 * Representa a un usuario en el sistema de notificación de incidencias urbanas.
 * @author ajrueda (modificado para el sistema de incidencias)
 */
public class Usuario {
    @NotBlank
    String apellidos;  // Nuevo campo según el PDF

    @NotBlank
    String nombre;

    @Past  // Nueva validación para fecha de nacimiento
    LocalDate fechaNacimiento;  // Nuevo campo según el PDF

    @NotBlank
    String direccion;

    @Pattern(regexp = "^(\\+34|0034|34)?[6789]\\d{8}$", message = "No es un número de teléfono válido")
    String tlf;

    @Email
    String email;

    @NotBlank
    String login;  // Nuevo campo según el PDF

    @NotBlank
    String clave;  // Renombrado para claridad

    public Usuario(String apellidos, String nombre, LocalDate fechaNacimiento, String direccion, String tlf, String email, String login, String clave) {
        this.apellidos = apellidos;
        this.nombre = nombre;
        this.fechaNacimiento = fechaNacimiento;
        this.direccion = direccion;
        this.tlf = tlf;
        this.email = email;
        this.login = login;
        this.clave = clave;
    }

    // Getters y setters
    public String apellidos() { return apellidos; }
    public void apellidos(String apellidos) { this.apellidos = apellidos; }

    public String nombre() { return nombre; }
    public void nombre(String nombre) { this.nombre = nombre; }

    public LocalDate fechaNacimiento() { return fechaNacimiento; }
    public void fechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public String direccion() { return direccion; }
    public void direccion(String direccion) { this.direccion = direccion; }

    public String tlf() { return tlf; }
    public void tlf(String tlf) { this.tlf = tlf; }

    public String email() { return email; }
    public void email(String email) { this.email = email; }

    public String login() { return login; }
    public void login(String login) { this.login = login; }

    public String clave() { return clave; }
    public void clave(String clave) { this.clave = clave; }  // Para que el administrador cambie la contraseña

    // Nuevo método para verificar si el usuario es administrador
    public boolean isAdmin() {
        return "admin".equals(login);  // Según el PDF, el administrador tiene login "admin"
    }
}