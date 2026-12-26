package arcusur;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Exige sesión iniciada en el panel y en la API privada. */
@Component
public class Acceso extends OncePerRequestFilter {

  @Override
  protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain cadena)
      throws ServletException, IOException {
    String ruta = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());
    HttpSession s = req.getSession(false);
    if (Claves.publica(req.getMethod(), ruta) || (s != null && s.getAttribute("usuario") != null)) {
      cadena.doFilter(req, res);
    } else if (ruta.equals("/dashboard.html")) {
      res.sendRedirect(req.getContextPath() + "/login.html");
    } else {
      res.sendError(403, "Inicie sesión para continuar.");
    }
  }
}
