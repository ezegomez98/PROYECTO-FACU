package ppai.sismos.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ppai.sismos.dto.MotivoYComentario;
import ppai.sismos.models.*;
import ppai.sismos.repository.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Servicio GestorCierreOI - Gestiona el caso de uso "Cerrar Orden de Inspección".
 * Migrado desde C# PPAISismos.Gestor.GestorCierreOI
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class GestorCierreOI {
    
    // Inyección de dependencias (repositorios)
    private final SesionRepository sesionRepository;
    private final EmpleadoRepository empleadoRepository;
    private final OrdenDeInspeccionRepository ordenRepository;
    private final SismografoRepository sismografoRepository;
    private final MotivoTipoRepository motivoTipoRepository;
    private final EstadoOIRepository estadoOIRepository;
    private final EstadoSismografoRepository estadoSismografoRepository;
    private final EstacionSismologicaRepository estacionRepository;
    
    // Atributos de sesión
    private Sesion sesionActual;
    private Empleado empleadoLogueado;
    
    // Atributos para orden seleccionada
    private OrdenDeInspeccion ordenSeleccionada;
    private Sismografo sismografoSeleccionado;
    private String nombreEstacionSeleccionada;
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
        nombreEstacionSeleccionada = seleccion.getNombreEstacion();
        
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
        
        log.info("Orden de inspección {} cerrada exitosamente", ordenSeleccionada.getNumeroOrden());
        return true;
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
}
