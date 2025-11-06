package ppai.sismos;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import ppai.sismos.boundary.InterfazEmail;
import ppai.sismos.boundary.InterfazMonitor;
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
            
            // Obtener el menú principal desde el contexto de Spring
            ppai.sismos.controllers.MenuPrincipal menuPrincipal = 
                springContext.getBean(ppai.sismos.controllers.MenuPrincipal.class);
            
            // Mostrar el menú principal (equivalente a Application.Run(new MenuPrincipal()) en C#)
            menuPrincipal.mostrar(primaryStage);
            
            log.info("✓ Interfaz JavaFX iniciada correctamente con menú principal");
            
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
     * Suscribe los observadores (InterfazEmail y 5 InterfazMonitor) al GestorCierreOI
     * para que reciban notificaciones cuando se cierre una Orden de Inspección.
     * Equivalente a Data.loadListaMonitores() y Data.loadInterfazMail() en C#.
     */
    private void suscribirObservadores() {
        log.info("📋 Suscribiendo observadores al GestorCierreOI...");
        
        GestorCierreOI gestor = springContext.getBean(GestorCierreOI.class);
        InterfazEmail interfazEmail = springContext.getBean(InterfazEmail.class);
        
        // Suscribir InterfazEmail (1 observador)
        gestor.suscribir(interfazEmail);
        log.info("   ✓ InterfazEmail suscrito");
        
        // Suscribir 5 monitores (como en C# Data.cs: listaMonitores = new List<Monitor>())
        // En C#: foreach (Monitor monitor in listaMonitores) { monitor.publicar(i, ...) }
        for (int i = 1; i <= 5; i++) {
            InterfazMonitor monitor = InterfazMonitor.newInstance();
            gestor.suscribir(monitor);
            log.info("   ✓ Monitor {} suscrito", i);
        }
        
        log.info("✅ Observadores suscritos correctamente:");
        log.info("   - 1 InterfazEmail (notificaciones por correo)");
        log.info("   - 5 InterfazMonitor (publicación en monitores CCRS)");
        log.info("   Total: 6 observadores");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
