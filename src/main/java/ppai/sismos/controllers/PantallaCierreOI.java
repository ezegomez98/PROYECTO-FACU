package ppai.sismos.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ppai.sismos.dto.MotivoYComentario;
import ppai.sismos.services.DatosOrdenParaPantalla;
import ppai.sismos.services.GestorCierreOI;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de la interfaz JavaFX para el caso de uso "Cerrar Orden de Inspección".
 * Migrado desde C# PPAISismos.Interfaces.PantallaCierreOI
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PantallaCierreOI {

    private final GestorCierreOI gestor;
    
    private Stage stage;
    private TableView<DatosOrdenParaPantalla> tableOrdenes;
    private TextArea txtObservacion;
    private VBox panelMotivos;
    private Button btnConfirmar;
    private Label lblEstado;
    private Label lblEmpleado;
    
    private DatosOrdenParaPantalla ordenSeleccionada;
    private List<DatosOrdenParaPantalla> listaOrdenes;
    private List<CheckBox> checkBoxMotivos;
    private List<TextField> textFieldComentarios;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    /**
     * Crea y configura la escena principal de la aplicación.
     */
    public Scene crearEscena() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f5f5f5;");
        
        // Panel superior: Título y empleado
        VBox topPanel = crearPanelSuperior();
        root.setTop(topPanel);
        
        // Panel central: Tabla de órdenes
        VBox centerPanel = crearPanelCentral();
        root.setCenter(centerPanel);
        
        // Panel derecho: Detalles y cierre
        VBox rightPanel = crearPanelDerecho();
        root.setRight(rightPanel);
        
        // Panel inferior: Estado
        HBox bottomPanel = crearPanelInferior();
        root.setBottom(bottomPanel);
        
        // Inicializar datos
        cargarOrdenes();
        
        return new Scene(root);
    }

    private VBox crearPanelSuperior() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(0, 0, 15, 0));
        
        Label titulo = new Label("Cerrar Orden de Inspección");
        titulo.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        lblEmpleado = new Label("Cargando usuario...");
        lblEmpleado.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");
        
        Separator separator = new Separator();
        
        panel.getChildren().addAll(titulo, lblEmpleado, separator);
        return panel;
    }

    private VBox crearPanelCentral() {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(0, 10, 0, 0));
        
        Label lblTabla = new Label("Órdenes Realizadas");
        lblTabla.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        // Crear tabla
        tableOrdenes = new TableView<>();
        tableOrdenes.setStyle("-fx-background-color: white;");
        
        TableColumn<DatosOrdenParaPantalla, Integer> colNumero = new TableColumn<>("#");
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numeroOrden"));
        colNumero.setPrefWidth(60);
        
        TableColumn<DatosOrdenParaPantalla, String> colEstacion = new TableColumn<>("Estación");
        colEstacion.setCellValueFactory(new PropertyValueFactory<>("nombreEstacion"));
        colEstacion.setPrefWidth(150);
        
        TableColumn<DatosOrdenParaPantalla, String> colSismografo = new TableColumn<>("Sismógrafo");
        colSismografo.setCellValueFactory(new PropertyValueFactory<>("identificadorSismografo"));
        colSismografo.setPrefWidth(120);
        
        TableColumn<DatosOrdenParaPantalla, LocalDateTime> colFecha = new TableColumn<>("Fecha Finalización");
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaFinalizacion"));
        colFecha.setPrefWidth(180);
        
        tableOrdenes.getColumns().addAll(colNumero, colEstacion, colSismografo, colFecha);
        
        // Evento de selección
        tableOrdenes.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldSelection, newSelection) -> {
                if (newSelection != null) {
                    seleccionarOrden(newSelection);
                }
            }
        );
        
        VBox.setVgrow(tableOrdenes, Priority.ALWAYS);
        panel.getChildren().addAll(lblTabla, tableOrdenes);
        
        return panel;
    }

    private VBox crearPanelDerecho() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(0, 0, 0, 10));
        panel.setPrefWidth(350);
        panel.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-border-color: #bdc3c7; -fx-border-width: 1;");
        
        // Observación
        Label lblObservacionTitle = new Label("Observación del Cierre");
        lblObservacionTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        
        txtObservacion = new TextArea();
        txtObservacion.setPromptText("Ingrese la observación del cierre...");
        txtObservacion.setPrefRowCount(4);
        txtObservacion.setWrapText(true);
        txtObservacion.setDisable(true);
        txtObservacion.textProperty().addListener((obs, oldText, newText) -> verificarHabilitarConfirmar());
        
        // Panel de motivos
        Label lblMotivosTitle = new Label("Motivos Fuera de Servicio");
        lblMotivosTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 0 0 0;");
        
        ScrollPane scrollMotivos = new ScrollPane();
        scrollMotivos.setFitToWidth(true);
        scrollMotivos.setPrefHeight(250);
        scrollMotivos.setStyle("-fx-background-color: #ecf0f1;");
        
        panelMotivos = new VBox(10);
        panelMotivos.setPadding(new Insets(10));
        panelMotivos.setStyle("-fx-background-color: #ecf0f1;");
        
        scrollMotivos.setContent(panelMotivos);
        
        // Botón confirmar
        btnConfirmar = new Button("Confirmar Cierre");
        btnConfirmar.setMaxWidth(Double.MAX_VALUE);
        btnConfirmar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10;");
        btnConfirmar.setDisable(true);
        btnConfirmar.setOnAction(e -> confirmarCierre());
        
        VBox.setVgrow(scrollMotivos, Priority.ALWAYS);
        panel.getChildren().addAll(
            lblObservacionTitle, txtObservacion,
            lblMotivosTitle, scrollMotivos,
            btnConfirmar
        );
        
        return panel;
    }

    private HBox crearPanelInferior() {
        HBox panel = new HBox();
        panel.setPadding(new Insets(15, 0, 0, 0));
        panel.setAlignment(Pos.CENTER_LEFT);
        
        lblEstado = new Label("Seleccione una orden para continuar");
        lblEstado.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");
        
        panel.getChildren().add(lblEstado);
        return panel;
    }

    private void cargarOrdenes() {
        try {
            log.info("Cargando órdenes realizadas...");
            listaOrdenes = gestor.cerrarOI();
            
            ObservableList<DatosOrdenParaPantalla> data = FXCollections.observableArrayList(listaOrdenes);
            tableOrdenes.setItems(data);
            
            // Obtener empleado logueado
            if (!listaOrdenes.isEmpty()) {
                lblEmpleado.setText("Usuario logueado: Germán Vélez");
                lblEstado.setText(String.format("Se encontraron %d órdenes realizadas", listaOrdenes.size()));
            } else {
                lblEmpleado.setText("No hay sesión activa");
                lblEstado.setText("No se encontraron órdenes realizadas");
            }
            
            log.info("✓ Órdenes cargadas: {}", listaOrdenes.size());
            
        } catch (Exception e) {
            log.error("Error al cargar órdenes: {}", e.getMessage(), e);
            mostrarError("Error", "No se pudieron cargar las órdenes: " + e.getMessage());
        }
    }

    private void seleccionarOrden(DatosOrdenParaPantalla orden) {
        try {
            log.info("Orden seleccionada: #{}", orden.getNumeroOrden());
            this.ordenSeleccionada = orden;
            
            // Encontrar el índice en la lista
            int index = listaOrdenes.indexOf(orden);
            
            // Informar al gestor
            gestor.tomarOrdenSeleccionada(index, listaOrdenes);
            
            // Habilitar controles
            txtObservacion.setDisable(false);
            txtObservacion.clear();
            
            // Cargar motivos
            cargarMotivos();
            
            lblEstado.setText(String.format("Orden #%d seleccionada - Complete la observación y seleccione motivos",
                orden.getNumeroOrden()));
            
        } catch (Exception e) {
            log.error("Error al seleccionar orden: {}", e.getMessage(), e);
            mostrarError("Error", "Error al seleccionar la orden: " + e.getMessage());
        }
    }

    private void cargarMotivos() {
        try {
            List<String> motivos = gestor.buscarTipoMotivo();
            log.info("Motivos disponibles: {}", motivos.size());
            
            panelMotivos.getChildren().clear();
            checkBoxMotivos = new ArrayList<>();
            textFieldComentarios = new ArrayList<>();
            
            for (String motivo : motivos) {
                VBox itemMotivo = new VBox(5);
                itemMotivo.setStyle("-fx-background-color: white; -fx-padding: 10; -fx-border-color: #bdc3c7; -fx-border-width: 1;");
                
                CheckBox checkBox = new CheckBox(motivo);
                checkBox.setStyle("-fx-font-size: 13px;");
                checkBoxMotivos.add(checkBox);
                
                TextField txtComentario = new TextField();
                txtComentario.setPromptText("Comentario (opcional)");
                txtComentario.setDisable(true);
                textFieldComentarios.add(txtComentario);
                
                // Habilitar comentario cuando se selecciona el motivo
                checkBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
                    txtComentario.setDisable(!newVal);
                    if (!newVal) {
                        txtComentario.clear();
                    }
                    verificarHabilitarConfirmar();
                });
                
                itemMotivo.getChildren().addAll(checkBox, txtComentario);
                panelMotivos.getChildren().add(itemMotivo);
            }
            
            btnConfirmar.setDisable(true);
            
        } catch (Exception e) {
            log.error("Error al cargar motivos: {}", e.getMessage(), e);
            mostrarError("Error", "No se pudieron cargar los motivos: " + e.getMessage());
        }
    }

    private void verificarHabilitarConfirmar() {
        boolean hayObservacion = !txtObservacion.getText().trim().isEmpty();
        boolean hayMotivoSeleccionado = checkBoxMotivos.stream().anyMatch(CheckBox::isSelected);
        
        btnConfirmar.setDisable(!(hayObservacion && hayMotivoSeleccionado));
    }

    private void confirmarCierre() {
        try {
            // Validar observación
            String observacion = txtObservacion.getText().trim();
            if (observacion.isEmpty()) {
                mostrarAdvertencia("Validación", "Debe ingresar una observación");
                return;
            }
            
            // Validar motivos seleccionados
            List<MotivoYComentario> motivosYComentarios = new ArrayList<>();
            
            for (int i = 0; i < checkBoxMotivos.size(); i++) {
                if (checkBoxMotivos.get(i).isSelected()) {
                    String comentario = textFieldComentarios.get(i).getText().trim();
                    motivosYComentarios.add(new MotivoYComentario(i, comentario));
                }
            }
            
            if (motivosYComentarios.isEmpty()) {
                mostrarAdvertencia("Validación", "Debe seleccionar al menos un motivo");
                return;
            }
            
            log.info("Confirmando cierre de orden #{}...", ordenSeleccionada.getNumeroOrden());
            log.info("Observación: {}", observacion);
            log.info("Motivos seleccionados: {}", motivosYComentarios.size());
            
            // Enviar datos al gestor
            gestor.tomarObservacion(observacion);
            gestor.tomarMotivosYComentarios(motivosYComentarios);
            gestor.tomarConfirmacion();
            
            // Mostrar diálogo de notificaciones
            mostrarDialogoNotificaciones();
            
            // Recargar órdenes
            limpiarFormulario();
            cargarOrdenes();
            
        } catch (Exception e) {
            log.error("Error al confirmar cierre: {}", e.getMessage(), e);
            mostrarError("Error", "No se pudo cerrar la orden: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        ordenSeleccionada = null;
        txtObservacion.clear();
        txtObservacion.setDisable(true);
        panelMotivos.getChildren().clear();
        btnConfirmar.setDisable(true);
        tableOrdenes.getSelectionModel().clearSelection();
        lblEstado.setText("Seleccione una orden para continuar");
    }

    private void mostrarAdvertencia(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    /**
     * Muestra un diálogo emergente con las notificaciones enviadas después del cierre de la orden.
     */
    private void mostrarDialogoNotificaciones() {
        // Crear Stage para el diálogo
        Stage dialogStage = new Stage();
        dialogStage.setTitle("Notificaciones Enviadas");
        dialogStage.initOwner(stage);
        dialogStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        dialogStage.setResizable(false);
        
        // Contenedor principal
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.setStyle("-fx-background-color: #f8f9fa;");
        
        // Título
        Label lblTitulo = new Label("✅ Cierre Exitoso");
        lblTitulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        
        Label lblSubtitulo = new Label(String.format("La orden #%d ha sido cerrada exitosamente", 
            ordenSeleccionada.getNumeroOrden()));
        lblSubtitulo.setStyle("-fx-font-size: 14px; -fx-text-fill: #555;");
        lblSubtitulo.setWrapText(true);
        
        Separator sep1 = new Separator();
        
        // Información del sismógrafo
        VBox infoBox = new VBox(10);
        infoBox.setPadding(new Insets(15));
        infoBox.setStyle("-fx-background-color: white; -fx-border-color: #dee2e6; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        Label lblInfoTitulo = new Label("📊 Estado del Sismógrafo");
        lblInfoTitulo.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        String textoNotificacion = gestor.obtenerTextoNotificacion();
        
        // Calcular altura necesaria basada en el número de líneas
        int numLineas = textoNotificacion.split("\n").length;
        int alturaCalculada = Math.max(150, numLineas * 20 + 20); // Mínimo 150px, 20px por línea + margen
        
        TextArea txtInfo = new TextArea(textoNotificacion);
        txtInfo.setEditable(false);
        txtInfo.setWrapText(true);
        txtInfo.setPrefHeight(alturaCalculada);
        txtInfo.setMaxHeight(alturaCalculada);
        txtInfo.setMinHeight(alturaCalculada);
        txtInfo.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 12px; -fx-control-inner-background: #f8f9fa;");
        
        infoBox.getChildren().addAll(lblInfoTitulo, txtInfo);
        
        Separator sep2 = new Separator();
        
        // Información de notificaciones enviadas (COMPACTA)
        VBox notifBox = new VBox(10);
        notifBox.setPadding(new Insets(15));
        notifBox.setStyle("-fx-background-color: white; -fx-border-color: #dee2e6; -fx-border-width: 1; -fx-border-radius: 5; -fx-background-radius: 5;");
        
        Label lblNotifTitulo = new Label("📧 Notificaciones Enviadas");
        lblNotifTitulo.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        int cantObservadores = gestor.obtenerCantidadObservadores();
        String dominioNotif = gestor.obtenerDominioNotificacion();
        
        Label lblCantidad = new Label(String.format("Se notificó a %d sistema(s):", cantObservadores));
        lblCantidad.setStyle("-fx-font-size: 12px; -fx-text-fill: #555;");
        
        VBox listaSistemas = new VBox(10);
        listaSistemas.setPadding(new Insets(8, 0, 0, 15));
        
        // ========== 1. SISTEMA DE EMAIL ==========
        VBox sistema1Box = new VBox(5);
        sistema1Box.setPadding(new Insets(8, 12, 8, 12));
        sistema1Box.setStyle("-fx-background-color: #f0f8ff; -fx-border-color: #2196f3; -fx-border-width: 1.5; -fx-border-radius: 4; -fx-background-radius: 4;");
        
        // Título del sistema 1
        Label lblSistema1 = new Label("1. Sistema de Email �");
        lblSistema1.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0d47a1;");
        
        // Sub-lista de emails
        VBox emailsSubList = new VBox(2);
        emailsSubList.setPadding(new Insets(5, 0, 0, 15));
        
        String[] emails = dominioNotif.split(",\\s*");
        int emailCounter = 1;
        for (String email : emails) {
            Label lblEmail = new Label(String.format("%d.%d %s", 1, emailCounter, email.trim()));
            lblEmail.setStyle("-fx-font-size: 10px; -fx-text-fill: #1565c0;");
            emailsSubList.getChildren().add(lblEmail);
            emailCounter++;
        }
        
        sistema1Box.getChildren().addAll(lblSistema1, emailsSubList);
        
        // ========== 2. SISTEMA DE MONITORES CCRS ==========
        VBox sistema2Box = new VBox(5);
        sistema2Box.setPadding(new Insets(8, 12, 8, 12));
        sistema2Box.setStyle("-fx-background-color: #f0f8ff; -fx-border-color: #2196f3; -fx-border-width: 1.5; -fx-border-radius: 4; -fx-background-radius: 4;");
        
        // Título del sistema 2
        Label lblSistema2 = new Label("2. Sistema de Monitores CCRS 🖥️");
        lblSistema2.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0d47a1;");
        
        // Destino
        Label lblMonitorDestino = new Label("2.1 Centro de Control");
        lblMonitorDestino.setStyle("-fx-font-size: 10px; -fx-text-fill: #1565c0; -fx-padding: 5 0 0 15;");
        
        sistema2Box.getChildren().addAll(lblSistema2, lblMonitorDestino);
        
        listaSistemas.getChildren().addAll(sistema1Box, sistema2Box);
        
        // Fecha y hora de notificación
        LocalDateTime fechaHoraNotif = gestor.obtenerFechaHoraNotificacion();
        Label lblFechaHora = new Label(String.format("🕐 Notificado: %s", 
            fechaHoraNotif.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"))));
        lblFechaHora.setStyle("-fx-font-size: 11px; -fx-text-fill: #666; -fx-padding: 8 0 0 0;");
        
        notifBox.getChildren().addAll(lblNotifTitulo, lblCantidad, listaSistemas, lblFechaHora);
        
        // Botón de cerrar
        Button btnCerrar = new Button("Aceptar");
        btnCerrar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 30;");
        btnCerrar.setOnAction(e -> dialogStage.close());
        btnCerrar.setDefaultButton(true);
        
        HBox buttonBox = new HBox(btnCerrar);
        buttonBox.setAlignment(Pos.CENTER);
        
        // Agregar todo al contenedor principal
        mainContainer.getChildren().addAll(
            lblTitulo, lblSubtitulo, sep1, 
            infoBox, sep2, notifBox, buttonBox
        );
        
        // Crear escena y mostrar
        Scene dialogScene = new Scene(mainContainer, 750, 820);
        dialogStage.setScene(dialogScene);
        dialogStage.showAndWait();
    }
}
