package arcusur;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * Dice a Hibernate de qué usuario son los datos de cada petición.
 *
 * Se activa en application.properties (hibernate.tenant_identifier_resolver).
 * Las entidades que tienen un campo {@code @TenantId} (titulado, empleador y simulación) se filtran solas: cada consulta,
 * edición o borrado solo ve las filas del usuario que inició sesión, y al guardar se le asignan a él.
 */
public class Propietario implements CurrentTenantIdentifierResolver<String> {

  /** Dueño de los datos que ya existían y de las encuestas enviadas sin iniciar sesión. */
  static final String PRINCIPAL = "administrador";

  @Override
  public String resolveCurrentTenantIdentifier() {
    RequestAttributes peticion = RequestContextHolder.getRequestAttributes();
    Object usuario = peticion == null ? null : peticion.getAttribute("usuario", RequestAttributes.SCOPE_SESSION);
    return usuario == null ? PRINCIPAL : usuario.toString();
  }

  @Override
  public boolean validateExistingCurrentSessions() {
    return false;
  }
}
