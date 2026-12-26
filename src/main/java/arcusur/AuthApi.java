package arcusur;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;
import java.util.Map;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Registro, inicio y cierre de sesión. Al arrancar crea la cuenta inicial si no existe. */
@RestController
@RequestMapping("/api/auth")
public class AuthApi implements ApplicationRunner {

  private final UsuarioRepo repo;

  public AuthApi(UsuarioRepo repo) {
    this.repo = repo;
  }

  @Override
  public void run(ApplicationArguments args) {
    if (repo.findByNombre("administrador") == null) crear("administrador", "administrador");
  }

  private void crear(String nombre, String clave) {
    Usuario u = new Usuario();
    u.nombre = nombre;
    u.clave = Claves.cifrar(clave);
    repo.save(u);
  }

  private static String nombre(Map<String, String> d) {
    return d.getOrDefault("usuario", "").trim().toLowerCase(Locale.ROOT);
  }

  @PostMapping("/registro")
  public void registro(@RequestBody Map<String, String> d) {
    String n = nombre(d), c = d.getOrDefault("clave", "");
    if (!n.matches("[a-z0-9._-]{3,30}") || c.length() < 8 || c.length() > 100) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
          "Usuario: de 3 a 30 letras o números. Contraseña: al menos 8 caracteres.");
    }
    ResponseStatusException repetido = new ResponseStatusException(HttpStatus.CONFLICT, "Ese usuario ya existe.");
    if (repo.findByNombre(n) != null) throw repetido;
    try {
      crear(n, c);
    } catch (DataIntegrityViolationException x) {
      throw repetido;
    }
  }

  @PostMapping("/login")
  public void login(@RequestBody Map<String, String> d, HttpServletRequest req) {
    Usuario u = repo.findByNombre(nombre(d));
    if (u == null || !Claves.coincide(d.getOrDefault("clave", ""), u.clave)) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos.");
    }
    req.getSession();
    req.changeSessionId();
    req.getSession().setAttribute("usuario", u.nombre);
  }

  @PostMapping("/logout")
  public void logout(HttpServletRequest req) {
    if (req.getSession(false) != null) req.getSession(false).invalidate();
  }
}
