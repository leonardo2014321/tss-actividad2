package arcusur;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Reglas de acceso: cifrado de contraseñas (PBKDF2 con sal) y rutas que no piden sesión. */
final class Claves {

  private Claves() {}

  static String cifrar(String clave) {
    byte[] sal = new byte[16];
    new SecureRandom().nextBytes(sal);
    return Base64.getEncoder().encodeToString(sal) + ":" + Base64.getEncoder().encodeToString(derivar(clave, sal));
  }

  static boolean coincide(String clave, String guardada) {
    String[] p = guardada.split(":");
    return MessageDigest.isEqual(derivar(clave, Base64.getDecoder().decode(p[0])), Base64.getDecoder().decode(p[1]));
  }

  private static byte[] derivar(String clave, byte[] sal) {
    try {
      return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
          .generateSecret(new PBEKeySpec(clave.toCharArray(), sal, 120_000, 256)).getEncoded();
    } catch (GeneralSecurityException x) {
      throw new IllegalStateException(x);
    }
  }

  /** El acceso y el envío de encuestas son públicos; el panel y el resto de la API requieren sesión. */
  static boolean publica(String metodo, String ruta) {
    if (ruta.equals("/dashboard.html")) return false;
    if (!ruta.equals("/api") && !ruta.startsWith("/api/")) return true;
    if (ruta.startsWith("/api/auth/")) return true;
    return metodo.equals("POST") && (ruta.equals("/api/titulados") || ruta.equals("/api/empleadores"));
  }
}
