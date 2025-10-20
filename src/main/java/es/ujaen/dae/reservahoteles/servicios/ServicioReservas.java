package es.ujaen.dae.reservahoteles.servicios;

import es.ujaen.dae.reservahoteles.entidades.Usuario;
import es.ujaen.dae.reservahoteles.entidades.Incidencia;
import es.ujaen.dae.reservahoteles.excepciones.ClienteYaRegistrado;
import es.ujaen.dae.reservahoteles.excepciones.IncidenciaNoEncontrada;
import es.ujaen.dae.reservahoteles.excepciones.NoAutorizadoException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
/**
 *
 * @author fsc00016@red.ujaen.es
 */
@Service
@Validated
public class ServicioReservas {
    private Map<String, Usuario> usuarios = new TreeMap<>();  // Clave: login del usuario
    private List<Incidencia> incidencias = new ArrayList<>();  // Lista de incidencias
    private List<String> tiposIncidencias = new ArrayList<>();  // Lista de tipos de incidencias
    private int nextIncidenciaId = 1;  // Contador para IDs de incidencias
    private static final String ADMIN_LOGIN = "admin";
    private static final String ADMIN_CLAVE_INICIAL = "adminPass";  // Clave inicial para admin

    public ServicioReservas() {
        // Agregar usuario admin por defecto
        Usuario admin = new Usuario("Admin", "Administrador", LocalDate.now().minusYears(30), "Dirección Admin", "123456789", "admin@email.com", ADMIN_LOGIN, ADMIN_CLAVE_INICIAL);
        usuarios.put(ADMIN_LOGIN, admin);
        tiposIncidencias.add("suciedad");
        tiposIncidencias.add("rotura");
        tiposIncidencias.add("accidente");
    }

    public void nuevoUsuario(@Valid Usuario usuario) {
        if (usuarios.containsKey(usuario.login())) {
            throw new ClienteYaRegistrado("El usuario con login " + usuario.login() + " ya está registrado.");
        }
        usuarios.put(usuario.login(), usuario);
    }

    public Optional<Usuario> login(String login, String clave) {
        Usuario user = usuarios.get(login);
        if (user != null && user.clave().equals(clave)) {
            return Optional.of(user);
        }
        return Optional.empty();
    }

    public void actualizarUsuario(Usuario usuarioAutenticado, String loginObjetivo, String nuevoNombre, String nuevaDireccion, String nuevoTlf, String nuevoEmail) {
        if (!usuarioAutenticado.isAdmin() && !usuarioAutenticado.login().equals(loginObjetivo)) {
            throw new NoAutorizadoException("No estás autorizado para actualizar este usuario.");
        }
        Usuario usuarioObjetivo = usuarios.get(loginObjetivo);
        if (usuarioObjetivo != null) {
            usuarioObjetivo.nombre(nuevoNombre);
            usuarioObjetivo.direccion(nuevaDireccion);
            usuarioObjetivo.tlf(nuevoTlf);
            usuarioObjetivo.email(nuevoEmail);
        } else {
            throw new ClienteYaRegistrado("Usuario no encontrado.");
        }
    }

    public void modificarClave(Usuario usuarioAutenticado, String loginObjetivo, String nuevaClave) {
        if (!usuarioAutenticado.isAdmin()) {
            throw new NoAutorizadoException("Solo el administrador puede modificar claves.");
        }
        Usuario usuarioObjetivo = usuarios.get(loginObjetivo);
        if (usuarioObjetivo != null) {
            usuarioObjetivo.clave(nuevaClave);
        } else {
            throw new ClienteYaRegistrado("Usuario no encontrado.");
        }
    }

    public int crearIncidencia(Usuario usuario, String tipo, LocalDate fecha, String descripcion, String localizacion) {
        if (!tiposIncidencias.contains(tipo)) {
            throw new IllegalArgumentException("Tipo de incidencia no válido.");
        }
        Incidencia incidencia = new Incidencia(tipo, fecha, descripcion, localizacion, "pendiente", usuario);
        incidencia.setId(nextIncidenciaId++);
        incidencias.add(incidencia);
        return incidencia.getId();
    }

    public List<Incidencia> obtenerIncidenciasDeUsuario(Usuario usuario) {
        return incidencias.stream().filter(i -> i.usuario().equals(usuario)).toList();
    }

    public List<Incidencia> buscarIncidencias(String tipo, String estado) {
        return incidencias.stream()
                .filter(i -> (tipo == null || i.tipo().equals(tipo)) && (estado == null || i.estado().equals(estado)))
                .toList();
    }

    public void actualizarIncidencia(Usuario usuarioAutenticado, int id, String nuevoEstado) {
        Incidencia incidencia = buscarIncidenciaPorId(id);
        if (incidencia == null) {
            throw new IncidenciaNoEncontrada("Incidencia no encontrada.");
        }
        if (usuarioAutenticado.isAdmin()) {
            incidencia.estado(nuevoEstado);
        } else if (incidencia.usuario().equals(usuarioAutenticado) && "pendiente".equals(incidencia.estado())) {
            incidencia.estado(nuevoEstado);
        } else {
            throw new NoAutorizadoException("No estás autorizado para actualizar esta incidencia.");
        }
    }

    public void eliminarIncidencia(Usuario usuarioAutenticado, int id) {
        Incidencia incidencia = buscarIncidenciaPorId(id);
        if (incidencia == null) {
            throw new IncidenciaNoEncontrada("Incidencia no encontrada.");
        }
        if (usuarioAutenticado.isAdmin()) {
            incidencias.remove(incidencia);
        } else if (incidencia.usuario().equals(usuarioAutenticado) && "pendiente".equals(incidencia.estado())) {
            incidencias.remove(incidencia);
        } else {
            throw new NoAutorizadoException("No estás autorizado para eliminar esta incidencia.");
        }
    }

    public void agregarTipoIncidencia(Usuario usuarioAutenticado, String tipo) {
        if (!usuarioAutenticado.isAdmin()) {
            throw new NoAutorizadoException("Solo el administrador puede agregar tipos de incidencias.");
        }
        if (!tiposIncidencias.contains(tipo)) {
            tiposIncidencias.add(tipo);
        }
    }

    public void eliminarTipoIncidencia(Usuario usuarioAutenticado, String tipo) {
        if (!usuarioAutenticado.isAdmin()) {
            throw new NoAutorizadoException("Solo el administrador puede eliminar tipos de incidencias.");
        }
        tiposIncidencias.remove(tipo);
    }

    private Incidencia buscarIncidenciaPorId(int id) {
        return incidencias.stream().filter(i -> i.getId() == id).findFirst().orElse(null);
    }
}