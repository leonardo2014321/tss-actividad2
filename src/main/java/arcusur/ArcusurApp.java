package arcusur;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicación.
 *
 * {@code @SpringBootApplication} activa la configuración automática de Spring Boot
 * y busca los componentes (Api, repositorios, entidades) dentro de este paquete.
 * Por eso todas las clases del proyecto deben estar en el paquete {@code arcusur}.
 */
@SpringBootApplication
public class ArcusurApp {

  /** Arranca el servidor web embebido (puerto definido en application.properties). */
  public static void main(String[] args) {
    if (System.getenv("DB_URL") == null) { // solo para la base local en archivo
      String dir = System.getenv("DB_DIR");
      asegurarBase(dir != null ? Path.of(dir) : Path.of(System.getProperty("user.home"), ".arcusur"), Path.of("data"));
    }
    SpringApplication.run(ArcusurApp.class, args);
  }

  /** Antes de abrir la base: trae la de la carpeta anterior (./data) si hace falta y guarda una copia de respaldo. */
  static void asegurarBase(Path dir, Path anterior) {
    Path base = dir.resolve("arcusur.mv.db"), vieja = anterior.resolve("arcusur.mv.db");
    try {
      Files.createDirectories(dir);
      if (!Files.exists(base)) {
        if (Files.exists(vieja)) Files.copy(vieja, base); // el original se conserva
        return;
      }
      Path respaldos = Files.createDirectories(dir.resolve("respaldos"));
      String marca = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"));
      Files.copy(base, respaldos.resolve("arcusur-" + marca + ".mv.db"));
      try (Stream<Path> s = Files.list(respaldos)) {
        List<Path> copias = s.sorted().toList();
        for (int i = 0; i < copias.size() - 10; i++) Files.delete(copias.get(i));
      }
    } catch (IOException x) { // sin poder preparar la base no se arranca: evita empezar una vacía sin avisar
      throw new IllegalStateException("No se pudo preparar la base de datos en " + dir, x);
    }
  }
}
