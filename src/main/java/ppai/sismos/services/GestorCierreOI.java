package ppai.sismos.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ppai.sismos.dto.MotivoYComentario;
import ppai.sismos.models.*;
import ppai.sismos.observer.IObservadorCierreOI;
import ppai.sismos.observer.ISujeto;
import ppai.sismos.repository.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import ppai.sismos.boundary.InterfazMonitor;
import org.springframework.context.ApplicationEventPublisher;
import ppai.sismos.events.NotificacionEvento;

/**
 * Servicio GestorCierreOI - Gestiona el caso de uso "Cerrar Orden de Inspección".
 * Implementa el patrón Observer como Sujeto que notifica a observadores
 * cuando se cierra una Orden de Inspección.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GestorCierreOI implements ISujeto {
                    // Getters públicos para los campos de notificación
                    public String getIdentificacionSismografo() {
                        return identificacionSismografo;
                    }

                    public String getNombreEstado() {
                        return nombreEstado;
                    }

                    public LocalDateTime getFechaYHoraRegistro() {
                        return fechaYHoraRegistro;
                    }

                    public String getMotivosYComentarios() {
                        return motivosYComentarios;
                    }
                /**
                 * Devuelve la orden seleccionada actual para persistencia de notificaciones.
                 */
                public OrdenDeInspeccion getOrdenSeleccionada() {
                    return this.ordenSeleccionada;
                }
            /**
             * Devuelve la lista de identificadores de monitores CCRS para notificación.
             * Si en el futuro se modelan como entidades, aquí se consulta el repositorio correspondiente.
             */
            public List<String> obtenerMonitoresCCRS() {
                // Ejemplo: lista fija, reemplazar por consulta a repositorio si corresponde
                return Arrays.asList("Monitor CCRS 1", "Monitor CCRS 2", "Monitor CCRS 3");
            }
        /**
         * Devuelve los mails de los empleados con rol ResponsableEnReparacion registrados.
         */
        public List<String> obtenerMailsResponsablesReparacion() {
            List<String> mails = new ArrayList<>();
            try {
                List<Empleado> responsables = empleadoRepository.findByRolNombre("ResponsableEnReparacion");
                for (Empleado emp : responsables) {
                    if (emp.getMail() != null && !emp.getMail().trim().isEmpty()) {
                        mails.add(emp.getMail().trim());
                    }
                }
            } catch (Exception e) {
                log.warn("No se pudo obtener responsables de reparación: {}", e.getMessage());
            }
            return mails;
        }
    
    // Inyección de dependencias (repositorios)
    private final SesionRepository sesionRepository;
    private final EmpleadoRepository empleadoRepository;
    private final OrdenDeInspeccionRepository ordenRepository;
    private final SismografoRepository sismografoRepository;
    private final MotivoTipoRepository motivoTipoRepository;
    private final EstadoOIRepository estadoOIRepository;
    private final EstadoSismografoRepository estadoSismografoRepository;
    private final ppai.sismos.repository.NotificacionRepository notificacionRepository;
    
    // Patrón Observer: lista de observadores
    private final List<IObservadorCierreOI> observadores = new ArrayList<>();
    private final ApplicationEventPublisher eventPublisher;
    
    // Atributos para notificación según Observación 2
    private String identificacionSismografo;
    private String nombreEstado;
    private LocalDateTime fechaYHoraRegistro;
    private String motivosYComentarios;
    
    // Atributos de sesión
    private Sesion sesionActual;
    private Empleado empleadoLogueado;
    
    // Atributos para orden seleccionada
    private OrdenDeInspeccion ordenSeleccionada;
    private Sismografo sismografoSeleccionado;
    private String observacionIngresada;
    
    // Lista de motivos y comentarios seleccionados
    private List<MotivoYComentario> motivosSeleccionadosConComentarios;
    
    /**
     * Inicia el caso de uso "Cerrar Orden de Inspección".
     * @return Lista de órdenes realizadas para mostrar en pantalla
     */
    @Transactional(readOnly = true)
    public List<DatosOrdenParaPantalla> cerrarOI() {
        empleadoLogueado = obtenerEmpleado();
        log.info("Empleado logueado: {} {}", empleadoLogueado.getNombre(), empleadoLogueado.getApellido());
        
        return obtenerOrdenesRealizadasDeEmpleado(empleadoLogueado);
    }
    
    /**
     * Obtiene el empleado asociado a la sesión actual.
     * @return Empleado logueado
     */
    @Transactional(readOnly = true)
    public Empleado obtenerEmpleado() {
        sesionActual = sesionRepository.findSesionActiva()
                .orElseThrow(() -> new IllegalStateException("No hay sesión activa"));
        return sesionActual.getUsuario();
    }
    
    /**
     * Obtiene órdenes realizadas del empleado con sus sismógrafos y estaciones.
     * @param empleadoLogueado Empleado actual
     * @return Lista de datos para mostrar en pantalla
     */
    @Transactional(readOnly = true)
    public List<DatosOrdenParaPantalla> obtenerOrdenesRealizadasDeEmpleado(Empleado empleadoLogueado) {
        List<DatosOrdenParaPantalla> listaParaPantalla = new ArrayList<>();
        
        // Buscar todas las órdenes del empleado
        List<OrdenDeInspeccion> ordenesEmpleado = ordenRepository.findByEmpleadoId(empleadoLogueado.getId());
        
        for (OrdenDeInspeccion oi : ordenesEmpleado) {
            if (oi.esDeEmpleado(empleadoLogueado) && oi.verificarOIRealizada()) {
                EstacionSismologica estacion = oi.obtenerES();
                String nombreES = oi.getNombreES();
                
                // Buscar sismógrafos de la estación
                List<Sismografo> sismografosEstacion = sismografoRepository
                        .findByEstacionSismologicaId(estacion.getId());
                
                for (Sismografo sismografo : sismografosEstacion) {
                    if (sismografo.esTuES(estacion)) {
                        listaParaPantalla.add(new DatosOrdenParaPantalla(
                                oi.getNumeroOrden(),
                                oi.getFechaFinalizacion(),
                                nombreES,
                                sismografo.getIdentificador(),
                                oi,
                                sismografo
                        ));
                    }
                }
            }
        }
        
        // Ordenar por fecha de finalización descendente
        ordenarListaOIPorFechaFinalizacion(listaParaPantalla);
        
        return listaParaPantalla;
    }
    
    /**
     * Ordena la lista de órdenes por fecha de finalización (descendente).
     * @param lista Lista a ordenar
     */
    private void ordenarListaOIPorFechaFinalizacion(List<DatosOrdenParaPantalla> lista) {
        lista.sort(Comparator.comparing(DatosOrdenParaPantalla::getFechaFinalizacion).reversed());
    }
    
    /**
     * Toma la orden seleccionada por el usuario.
     * @param row Índice de fila seleccionada
     * @param listaOrdenes Lista de órdenes disponibles
     */
    public void tomarOrdenSeleccionada(int row, List<DatosOrdenParaPantalla> listaOrdenes) {
        DatosOrdenParaPantalla seleccion = listaOrdenes.get(row);
        ordenSeleccionada = seleccion.getOrden();
        sismografoSeleccionado = seleccion.getSismografo();
        
        log.info("Orden seleccionada: {}", ordenSeleccionada.getNumeroOrden());
    }
    
    /**
     * Toma la observación ingresada por el usuario.
     * @param observacion Texto de observación
     */
    public void tomarObservacion(String observacion) {
        this.observacionIngresada = observacion;
        log.info("Observación ingresada: {}", observacion);
    }
    
    /**
     * Busca los tipos de motivo disponibles.
     * @return Lista de descripciones de tipos de motivo
     */
    @Transactional(readOnly = true)
    public List<String> buscarTipoMotivo() {
        List<MotivoTipo> listaTipoMotivo = motivoTipoRepository.findAll();
        return listaTipoMotivo.stream()
                .map(MotivoTipo::getDescripcion)
                .collect(Collectors.toList());
    }
    
    /**
     * Toma los motivos y comentarios seleccionados por el usuario.
     * @param motivosYComentarios Lista de pares (índice motivo, comentario)
     */
    @Transactional(readOnly = true)
    public void tomarMotivosYComentarios(List<MotivoYComentario> motivosYComentarios) {
        List<MotivoTipo> todosTiposMotivo = motivoTipoRepository.findAll();
        
        this.motivosSeleccionadosConComentarios = new ArrayList<>();
        
        for (MotivoYComentario item : motivosYComentarios) {
            MotivoTipo motivo = todosTiposMotivo.get(item.motivoIndex());
            this.motivosSeleccionadosConComentarios.add(
                    new MotivoYComentario(item.motivoIndex(), item.comentario(), motivo)
            );
            
            log.debug("Motivo: {} - Comentario: {}", 
                    motivo.getDescripcion(), item.comentario());
        }
    }
    
    /**
     * Confirma y ejecuta el cierre de la orden de inspección.
     * @return true si se cerró exitosamente, false si faltan datos
     */
    @Transactional
    public boolean tomarConfirmacion() {
        if (!validarDatosMinimos()) {
            log.warn("No se puede cerrar la OI, faltan datos.");
            return false;
        }
        
        // Recargar el sismógrafo con sus cambios de estado para evitar LazyInitializationException
        sismografoSeleccionado = sismografoRepository.findById(sismografoSeleccionado.getId())
                .orElseThrow(() -> new IllegalStateException("Sismógrafo no encontrado"));
        
        // Buscar estados necesarios
        EstadoOI estadoOICerrada = buscarEstadoOICerrada();
        EstadoSismografo estadoSismografoFueraServicio = buscarEstadoSismografoFueraServicio();
        LocalDateTime fechaHoraActual = getFechaHoraActual();
        
        // Actualizar orden
        actualizarOrden(estadoOICerrada, fechaHoraActual);
        
        // Poner sismógrafo fuera de servicio
        ponerSismografoFueraServicio(estadoSismografoFueraServicio, fechaHoraActual);
        
    // PASO 13: Preparar notificación y publicar evento para ser procesado AFTER_COMMIT
    prepararNotificacion(fechaHoraActual);
    // Publicar evento para que un listener AFTER_COMMIT persista registros y notifique
    NotificacionEvento ev = new NotificacionEvento(
        ordenSeleccionada.getId(),
        obtenerDominioNotificacion(),
        fechaHoraActual
    );
    eventPublisher.publishEvent(ev);
        
        log.info("Orden de inspección {} cerrada exitosamente", ordenSeleccionada.getNumeroOrden());
        return true;
    }

    /**
     * Nuevo método para cerrar una orden a través de parámetros (API REST).
     * Recibe el id de la orden, la observación y una lista de pares (motivoId, comentario).
     * Este método prepara el estado interno esperado por tomarConfirmacion() y delega en él.
     */
    @Transactional
    public boolean cerrarOrdenPorId(Long ordenId, String observacion, List<ppai.sismos.dto.MotivoIdComentario> motivos) {
        // Cargar orden
        OrdenDeInspeccion oi = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new IllegalStateException("Orden no encontrada: " + ordenId));
        this.ordenSeleccionada = oi;

        // Determinar sismógrafo asociado: tomar el primer sismógrafo de la estación
        if (oi.getEstacionSismologica() == null) {
            throw new IllegalStateException("Orden sin estación asociada");
        }
        List<Sismografo> sList = sismografoRepository.findByEstacionSismologicaId(oi.getEstacionSismologica().getId());
        if (sList.isEmpty()) {
            throw new IllegalStateException("No hay sismógrafos en la estación de la orden");
        }
        this.sismografoSeleccionado = sList.get(0);

        // Empleado desde sesión
        this.empleadoLogueado = obtenerEmpleado();

        // Observación
        this.observacionIngresada = observacion;

        // Convertir motivos (ids) a MotivoYComentario internos
        List<MotivoYComentario> lista = new ArrayList<>();
        if (motivos != null) {
            List<MotivoTipo> todosTipos = motivoTipoRepository.findAll();
            for (ppai.sismos.dto.MotivoIdComentario mic : motivos) {
                // buscar por id
                MotivoTipo mt = motivoTipoRepository.findById(mic.getMotivoId())
                        .orElseThrow(() -> new IllegalStateException("Motivo no encontrado: " + mic.getMotivoId()));
                lista.add(new MotivoYComentario(0, mic.getComentario(), mt));
            }
        }
        this.motivosSeleccionadosConComentarios = lista;

        // Delegar en el flujo existente
        return tomarConfirmacion();
    }
    
    /**
     * Obtiene el texto de la última notificación enviada.
     * @return Texto de notificación con los 4 campos requeridos
     */
    public String obtenerTextoNotificacion() {
        StringBuilder texto = new StringBuilder();
        texto.append("Identificación del Sismógrafo: ").append(identificacionSismografo).append("\n");
        texto.append("Estado: ").append(nombreEstado).append("\n");
        texto.append("Fecha y Hora de Registro: ")
             .append(fechaYHoraRegistro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")))
             .append("\n\n");
        texto.append("Motivos:\n").append(motivosYComentarios);
        return texto.toString();
    }
    
    /**
     * Obtiene la fecha y hora de la última notificación.
     * @return LocalDateTime de la notificación
     */
    public LocalDateTime obtenerFechaHoraNotificacion() {
        return fechaYHoraRegistro;
    }
    
    /**
     * Obtiene el dominio (destinatarios) de la última notificación.
     * @return Dominio de la notificación
     */
    public String obtenerDominioNotificacion() {
        List<Empleado> responsablesReparacion = empleadoRepository.findByRolNombre("ResponsableEnReparacion");
        String emails = responsablesReparacion.stream()
                .map(Empleado::getMail)
                .filter(mail -> mail != null && !mail.isEmpty())
                .collect(Collectors.joining(", "));
        return emails.isEmpty() ? "No hay responsables registrados" : emails;
    }
    
    /**
     * Obtiene el número de observadores suscritos.
     * @return Cantidad de observadores
     */
    public int obtenerCantidadObservadores() {
        return observadores.size();
    }

    /**
     * Devuelve la lista de monitores (por número) que están suscritos y que serán notificados.
     * Se usa para mostrar en la ventana final qué monitores recibieron la notificación.
     * @return Lista de etiquetas como "MONITOR 1", "MONITOR 2", ...
     */
    public List<String> obtenerMonitoresNotificados() {
        // Devuelve la lista de monitores CCRS definidos en el sistema
        return obtenerMonitoresCCRS();
    }

    
    /**
     * Valida que existan datos mínimos para cerrar la orden.
     * @return true si los datos son válidos
     */
    private boolean validarDatosMinimos() {
        if (observacionIngresada == null || observacionIngresada.trim().isEmpty()) {
            log.warn("La observación no puede estar vacía");
            return false;
        }
        
        if (motivosSeleccionadosConComentarios == null || motivosSeleccionadosConComentarios.isEmpty()) {
            log.warn("No se seleccionó ningún motivo");
            return false;
        }
        
        return true;
    }
    
    /**
     * Busca el estado "Cerrada" para órdenes de inspección.
     * @return EstadoOI cerrada
     */
    @Transactional(readOnly = true)
    public EstadoOI buscarEstadoOICerrada() {
        return estadoOIRepository.findByNombre("Cerrada")
                .orElseThrow(() -> new IllegalStateException("No existe estado 'Cerrada'"));
    }
    
    /**
     * Obtiene la fecha y hora actual del sistema.
     * @return LocalDateTime actual
     */
    public LocalDateTime getFechaHoraActual() {
        return LocalDateTime.now();
    }
    
    /**
     * Actualiza la orden con datos de cierre.
     * @param estadoOICerrada Estado cerrada
     * @param fechaHoraActual Fecha y hora de cierre
     */
    private void actualizarOrden(EstadoOI estadoOICerrada, LocalDateTime fechaHoraActual) {
        log.info("ANTES DE CERRAR ORDEN:");
        log.info("Estado: {}", ordenSeleccionada.getNombreEstadoOI());
        log.info("FechaHoraCierre: {}", ordenSeleccionada.getFechaHoraCierre());
        log.info("Observacion: {}", ordenSeleccionada.getObservacionCierre());
        
        // Cerrar orden - método simple actualización directa
        ordenSeleccionada.setEstadoOI(estadoOICerrada);
        ordenSeleccionada.setFechaHoraCierre(fechaHoraActual);
        ordenSeleccionada.setObservacionCierre(observacionIngresada);
        
        ordenRepository.save(ordenSeleccionada);
        
        log.info("DESPUÉS DE CERRAR ORDEN:");
        log.info("Estado: {}", ordenSeleccionada.getNombreEstadoOI());
        log.info("FechaHoraCierre: {}", ordenSeleccionada.getFechaHoraCierre());
        log.info("Observacion: {}", ordenSeleccionada.getObservacionCierre());
    }
    
    /**
     * Busca el estado "FueraDeServicio" para sismógrafos.
     * @return EstadoSismografo fuera de servicio
     */
    @Transactional(readOnly = true)
    public EstadoSismografo buscarEstadoSismografoFueraServicio() {
        return estadoSismografoRepository.findByNombre("FueraDeServicio")
                .orElseThrow(() -> new IllegalStateException("No existe estado 'FueraDeServicio'"));
    }
    
    /**
     * Pone el sismógrafo fuera de servicio con los motivos seleccionados.
     * @param estadoFueraServicio Estado fuera de servicio
     * @param fechaHoraActual Fecha y hora actual
     */
    private void ponerSismografoFueraServicio(EstadoSismografo estadoFueraServicio, 
                                              LocalDateTime fechaHoraActual) {
        log.info("Poniendo sismógrafo fuera de servicio...");
        
        // Extraer motivos y comentarios (Java Record: acceso directo sin get)
        List<MotivoTipo> tiposMotivos = motivosSeleccionadosConComentarios.stream()
                .map(MotivoYComentario::motivo)
                .collect(Collectors.toList());
        
        List<String> comentarios = motivosSeleccionadosConComentarios.stream()
                .map(MotivoYComentario::comentario)
                .collect(Collectors.toList());
        
        // Llamar método del dominio
        sismografoSeleccionado.ponerSismografoFueraServicio(
                fechaHoraActual,
                empleadoLogueado,
                estadoFueraServicio,
                tiposMotivos,
                comentarios
        );
        
        sismografoRepository.save(sismografoSeleccionado);
        
        log.info("Sismógrafo {} puesto fuera de servicio", sismografoSeleccionado.getIdentificador());
    }
    
    // ============================================================================
    // Métodos del Patrón Observer (ISujeto)
    // ============================================================================
    
    /**
     * Suscribe un observador para recibir notificaciones de cierre de OI.
     * @param observador El observador a suscribir
     */
    @Override
    public void suscribir(IObservadorCierreOI observador) {
        if (!observadores.contains(observador)) {
            observadores.add(observador);
            log.debug("Observador suscrito: {}", observador.getClass().getSimpleName());
        }
    }
    
    /**
     * Quita un observador de la lista de suscritos.
     * @param observador El observador a quitar
     */
    @Override
    public void quitar(IObservadorCierreOI observador) {
        if (observadores.remove(observador)) {
            log.debug("Observador removido: {}", observador.getClass().getSimpleName());
        }
    }
    
    /**
     * Notifica a todos los observadores suscritos con los datos de la notificación.
     * Implementa el paso 13 del caso de uso: enviar notificación por email y monitores.
     */
    @Override
    public void notificar() {
        if (observadores.isEmpty()) {
            log.warn("⚠️  No hay observadores suscritos para notificar");
            return;
        }
        
        log.info("📢 Notificando a {} observador(es)...", observadores.size());
        log.info("   Datos de notificación (Observación 2):");
        log.info("   - Sismógrafo: {}", identificacionSismografo);
        log.info("   - Estado: {}", nombreEstado);
        log.info("   - Fecha/Hora: {}", fechaYHoraRegistro.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        
        // Loop: Para cada observador, enviar notificación con los 4 atributos de Observación 2
        for (IObservadorCierreOI observador : observadores) {
            log.debug("   → Notificando a: {}", observador.getClass().getSimpleName());
            observador.enviarNotificacion(
                identificacionSismografo, 
                nombreEstado, 
                fechaYHoraRegistro, 
                motivosYComentarios
            );
        }
        
        log.info("✅ Notificación completada a todos los observadores");
    }
    
    /**
     * Prepara el contenido de la notificación según Observación 2 del CU:
     * - Identificación del sismógrafo
     * - Nombre del estado "Fuera de Servicio"
     * - Fecha y hora de registro del nuevo estado
     * - Motivos y comentarios asociados al cambio
     */
    private void prepararNotificacion(LocalDateTime fechaHoraActual) {
        // 1. Identificación del sismógrafo
        this.identificacionSismografo = sismografoSeleccionado.getIdentificador();
        
        // 2. Nombre del estado
        this.nombreEstado = "Fuera de Servicio";
        
        // 3. Fecha y hora de registro del nuevo estado
        this.fechaYHoraRegistro = fechaHoraActual;
        
        // 4. Motivos y comentarios asociados al cambio
        StringBuilder motivos = new StringBuilder();
        int i = 1;
        for (MotivoYComentario mc : motivosSeleccionadosConComentarios) {
            motivos.append(i++).append(". ").append(mc.motivo().getDescripcion());
            
            // Agregar comentario si existe
            if (mc.comentario() != null && !mc.comentario().trim().isEmpty()) {
                motivos.append(" - Comentario: ").append(mc.comentario());
            }
            motivos.append("\n");
        }
        this.motivosYComentarios = motivos.toString().trim();
        
        // Buscar emails de responsables de reparación para el dominio
        List<Empleado> responsablesReparacion = empleadoRepository.findByRolNombre("ResponsableEnReparacion");
        String emails = responsablesReparacion.stream()
                .map(Empleado::getMail)
                .filter(mail -> mail != null && !mail.isEmpty())
                .collect(Collectors.joining(", "));
        
        String dominio = emails.isEmpty() ? "No hay responsables registrados" : emails;
        
        log.info("📧 Notificación preparada para: {}", dominio);
    }
}
