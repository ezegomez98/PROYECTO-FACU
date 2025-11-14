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
import java.util.List;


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
     * Suscribe los observadores (3 InterfazEmail y 5 InterfazMonitor) al GestorCierreOI
     * para que reciban notificaciones cuando se cierre una Orden de Inspección.
     */
    private void suscribirObservadores() {
        log.info("📋 Suscribiendo observadores al GestorCierreOI...");
        
        GestorCierreOI gestor = springContext.getBean(GestorCierreOI.class);
        InterfazEmail interfazEmail = springContext.getBean(InterfazEmail.class);

        // Suscribir emails dinámicamente según la lista de responsables
        List<String> mails = gestor.obtenerMailsResponsablesReparacion();
        for (int i = 0; i < mails.size(); i++) {
            InterfazEmail email = springContext.getBean(InterfazEmail.class);
            gestor.suscribir(email);
            log.info("   ✓ Email suscrito: " + mails.get(i));
        }

        // Suscribir monitores dinámicamente según la lista del gestor
        List<String> monitores = gestor.obtenerMonitoresCCRS();
        for (int i = 0; i < monitores.size(); i++) {
            InterfazMonitor monitor = springContext.getBean(InterfazMonitor.class);
            gestor.suscribir(monitor);
            log.info("   ✓ Monitor suscrito: " + monitores.get(i));
        }

        log.info("✅ Observadores suscritos correctamente:");
        log.info("   - " + mails.size() + " InterfazEmail (notificaciones por correo)");
        log.info("   - " + monitores.size() + " InterfazMonitor (publicación en monitores CCRS)");
        log.info("   Total: " + (mails.size() + monitores.size()) + " observadores");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
