package ppai.sismos;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import ppai.sismos.boundary.InterfazEmail;
import ppai.sismos.boundary.InterfazMonitor;
import ppai.sismos.controllers.PantallaCierreOI;
import ppai.sismos.services.GestorCierreOI;

/**
 * Clase principal de la aplicación Spring Boot + JavaFX.
 * Migrado desde C# PPAISismos con interfaz gráfica.
 */
@Slf4j
public class PPAISismosApplication extends Application {

    private ConfigurableApplicationContext springContext;

    @Override
    public void init() {
        // Inicializar Spring Boot context
        springContext = new SpringApplicationBuilder(SpringConfig.class)
                .headless(false)
                .run(getParameters().getRaw().toArray(new String[0]));
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            log.info("===========================================");
            log.info("PPAI Red Sísmica - Iniciando interfaz JavaFX");
            log.info("===========================================");
            
            // Suscribir observadores al gestor (Patrón Observer)
            suscribirObservadores();
            
            // Obtener el controlador desde el contexto de Spring
            PantallaCierreOI pantalla = springContext.getBean(PantallaCierreOI.class);
            pantalla.setStage(primaryStage);
            
            // Crear la escena
            Scene scene = pantalla.crearEscena();
            
            // Configurar la ventana principal
            primaryStage.setTitle("PPAI Red Sísmica - Cerrar Orden de Inspección");
            primaryStage.setScene(scene);
            primaryStage.setWidth(1000);
            primaryStage.setHeight(700);
            primaryStage.setOnCloseRequest(e -> {
                Platform.exit();
                System.exit(0);
            });
            
            primaryStage.show();
            
            log.info("✓ Interfaz JavaFX iniciada correctamente");
            
        } catch (Exception e) {
            log.error("Error al iniciar interfaz JavaFX: {}", e.getMessage(), e);
            Platform.exit();
        }
    }

    @Override
    public void stop() {
        springContext.close();
    }
    
    /**
     * Suscribe los observadores (InterfazEmail e InterfazMonitor) al GestorCierreOI
     * para que reciban notificaciones cuando se cierre una Orden de Inspección.
     */
    private void suscribirObservadores() {
        log.info("📋 Suscribiendo observadores al GestorCierreOI...");
        
        GestorCierreOI gestor = springContext.getBean(GestorCierreOI.class);
        InterfazEmail interfazEmail = springContext.getBean(InterfazEmail.class);
        InterfazMonitor interfazMonitor = springContext.getBean(InterfazMonitor.class);
        
        // Suscribir observadores (Patrón Observer)
        gestor.suscribir(interfazEmail);
        gestor.suscribir(interfazMonitor);
        
        log.info("✅ Observadores suscritos correctamente:");
        log.info("   - InterfazEmail (notificaciones por correo)");
        log.info("   - InterfazMonitor (publicación en monitores CCRS)");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
