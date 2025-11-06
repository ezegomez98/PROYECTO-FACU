package ppai.sismos.controllers;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ppai.sismos.services.GestorCierreOI;

/**
 * MenuPrincipal - Pantalla principal de la aplicación.
 * Equivalente al MenuPrincipal.cs de C# con Windows Forms.
 * Muestra un menú con la opción "Ordenes de inspeccion" → "Cerrar orden de inspeccion"
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MenuPrincipal {
    
    private final GestorCierreOI gestorCierreOI;
    private final PantallaCierreOI pantallaCierreOI;
    private Stage stage;
    
    /**
     * Configura y muestra el menú principal.
     * Equivalente al Form Load en C#.
     */
    public void mostrar(Stage primaryStage) {
        this.stage = primaryStage;
        
        // Crear barra de menú
        MenuBar menuBar = new MenuBar();
        
        // Menú "Ordenes de inspeccion"
        Menu menuOrdenes = new Menu("Ordenes de inspeccion");
        MenuItem itemCerrarOI = new MenuItem("Cerrar orden de inspeccion");
        itemCerrarOI.setOnAction(e -> cerrarOrdenDeInspeccionClick());
        menuOrdenes.getItems().add(itemCerrarOI);
        
        menuBar.getMenus().add(menuOrdenes);
        
        // Título principal
        Label lblTitulo = new Label("Observatorio Nacional: Red Sísmica");
        lblTitulo.setStyle(
            "-fx-font-size: 24px; " +
            "-fx-font-weight: bold; " +
            "-fx-text-fill: white; " +
            "-fx-padding: 20px;"
        );
        lblTitulo.setAlignment(Pos.CENTER);
        
        // Contenido central con información
        VBox contenidoCentral = new VBox(20);
        contenidoCentral.setAlignment(Pos.CENTER);
        contenidoCentral.setPadding(new Insets(40));
        
        Label lblBienvenida = new Label("Sistema de Gestión de Órdenes de Inspección");
        lblBienvenida.setStyle(
            "-fx-font-size: 18px; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold;"
        );
        
        Label lblInstrucciones = new Label(
            "Seleccione una opción del menú superior para comenzar.\n\n" +
            "Menú → Ordenes de inspeccion → Cerrar orden de inspeccion"
        );
        lblInstrucciones.setStyle(
            "-fx-font-size: 14px; " +
            "-fx-text-fill: #E0E0E0; " +
            "-fx-text-alignment: center;"
        );
        lblInstrucciones.setWrapText(true);
        lblInstrucciones.setMaxWidth(600);
        lblInstrucciones.setAlignment(Pos.CENTER);
        
        // Separador visual
        Separator separator = new Separator();
        separator.setMaxWidth(400);
        
        // Información adicional
        Label lblInfo = new Label("🌍 Red Sísmica Nacional - PPAI");
        lblInfo.setStyle(
            "-fx-font-size: 16px; " +
            "-fx-text-fill: #90CAF9; " +
            "-fx-font-weight: bold;"
        );
        
        contenidoCentral.getChildren().addAll(
            lblBienvenida,
            lblInstrucciones,
            separator,
            lblInfo
        );
        
        // Layout principal
        BorderPane root = new BorderPane();
        root.setTop(menuBar);
        
        VBox centerContainer = new VBox(20);
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.getChildren().addAll(lblTitulo, contenidoCentral);
        root.setCenter(centerContainer);
        
        // Color de fondo similar al C# (36, 44, 79) = rgb(36, 44, 79)
        root.setStyle("-fx-background-color: rgb(36, 44, 79);");
        
        Scene scene = new Scene(root, 1067, 554);
        stage.setTitle("Observatorio Nacional");
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> Platform.exit());
        stage.show();
        
        log.info("✓ Menú principal mostrado");
    }
    
    /**
     * Maneja el evento de clic en "Cerrar orden de inspeccion".
     * Equivalente a cerrarOrdenDeInspeccionToolStripMenuItem1_Click en C#.
     * 
     * En C#:
     * private void cerrarOrdenDeInspeccionToolStripMenuItem1_Click(object sender, EventArgs e)
     * {
     *     PantallaCierreOI ventana = new PantallaCierreOI();
     *     ventana.ShowDialog();
     * }
     */
    private void cerrarOrdenDeInspeccionClick() {
        log.info("Usuario seleccionó: Cerrar orden de inspeccion");
        
        // Crear nueva ventana para cierre de OI
        Stage ventanaCierre = new Stage();
        pantallaCierreOI.setStage(ventanaCierre);
        
        // Crear escena y mostrar
        Scene scene = pantallaCierreOI.crearEscena();
        ventanaCierre.setTitle("PPAI Red Sísmica - Cerrar Orden de Inspección");
        ventanaCierre.setScene(scene);
        ventanaCierre.setWidth(1000);
        ventanaCierre.setHeight(700);
        
        // Mostrar como diálogo modal (equivalente a ShowDialog() en C#)
        ventanaCierre.showAndWait();
        
        log.info("Ventana de cierre de OI cerrada, volviendo al menú principal");
    }
}
