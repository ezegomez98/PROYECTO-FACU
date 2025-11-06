package ppai.sismos;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Configuración de Spring Boot para integración con JavaFX.
 * Separada de la clase Application de JavaFX para evitar conflictos.
 */
@SpringBootApplication
@ComponentScan(basePackages = "ppai.sismos")
public class SpringConfig {
}
