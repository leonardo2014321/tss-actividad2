package arcusur;

import jakarta.persistence.*;

/** Cuenta de acceso al panel. La contraseña se guarda cifrada. */
@Entity
@Table(name = "usuario", uniqueConstraints = @UniqueConstraint(columnNames = "nombre"))
public class Usuario {
  @Id @GeneratedValue public Long id;
  public String nombre;
  public String clave;
}
