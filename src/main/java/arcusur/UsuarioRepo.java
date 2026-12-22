package arcusur;

import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de la tabla {@code usuario}. */
public interface UsuarioRepo extends JpaRepository<Usuario, Long> {
  Usuario findByNombre(String nombre);
}
