package arcusur;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** La dirección principal abre el ingreso. Las encuestas siguen en /index.html. */
@Configuration
public class Inicio implements WebMvcConfigurer {
  @Override
  public void addViewControllers(ViewControllerRegistry registro) {
    registro.addViewController("/").setViewName("redirect:/login.html");
  }
}
