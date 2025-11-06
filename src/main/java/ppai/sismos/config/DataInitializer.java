package ppai.sismos.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ppai.sismos.models.*;
import ppai.sismos.repository.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Inicializador de datos para poblar la base de datos con datos de prueba.
 * Se ejecuta automáticamente al iniciar la aplicación.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class DataInitializer {
    
    private final RolRepository rolRepository;
    private final EmpleadoRepository empleadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final SesionRepository sesionRepository;
    private final EstadoOIRepository estadoOIRepository;
    private final EstadoSismografoRepository estadoSismografoRepository;
    private final MotivoTipoRepository motivoTipoRepository;
    private final EstacionSismologicaRepository estacionRepository;
    private final SismografoRepository sismografoRepository;
    private final OrdenDeInspeccionRepository ordenRepository;
    private final CambioEstadoSismografoRepository cambioEstadoRepository;
    
    @PostConstruct
    @Transactional
    public void init() {
        // Solo cargar datos si la BD está vacía
        if (rolRepository.count() > 0) {
            log.info("Base de datos ya contiene datos. Omitiendo inicialización.");
            return;
        }
        
        log.info("Inicializando base de datos con datos del proyecto original C#...");
        
        // 1. Crear roles (del Data.cs original)
        Rol rolResponsableInspecciones = Rol.builder()
                .nombre("ResponsableDeInspecciones")
                .descripcionRol("Descripcion1")
                .build();
        
        Rol rolAnalistaSismos = Rol.builder()
                .nombre("AnalistaEnSismos")
                .descripcionRol("Descripcion2")
                .build();
        
        Rol rolAnalistaSupervisor = Rol.builder()
                .nombre("AnalistaSupervisor")
                .descripcionRol("Descripcion3")
                .build();
        
        Rol rolEncargadoInstalaciones = Rol.builder()
                .nombre("EncargadoDeInstalaciones")
                .descripcionRol("Descripcion4")
                .build();
        
        Rol rolResponsableReparacion = Rol.builder()
                .nombre("ResponsableEnReparacion")
                .descripcionRol("Responsable de reparaciones de sismógrafos")
                .build();
        
        rolRepository.saveAll(List.of(rolResponsableInspecciones, rolAnalistaSismos, 
                                       rolAnalistaSupervisor, rolEncargadoInstalaciones,
                                       rolResponsableReparacion));
        log.info("✓ Roles creados");
        
        // 2. Crear empleados (del Data.cs original)
        Empleado empleado1 = Empleado.builder()
                .nombre("Germán")
                .apellido("Vélez")
                .mail("mail@gmail.com")
                .telefono("3891234")
                .rol(rolResponsableInspecciones)
                .build();
        
        Empleado empleado2 = Empleado.builder()
                .nombre("Marcela")
                .apellido("Cattaneo")
                .mail("mail2@gmail.com")
                .telefono("3891234")
                .rol(rolResponsableInspecciones)
                .build();
        
        Empleado empleado3 = Empleado.builder()
                .nombre("Salvador")
                .apellido("Barbera")
                .mail("mail3@gmail.com")
                .telefono("3891234")
                .rol(rolAnalistaSupervisor)
                .build();
        
        Empleado empleado4 = Empleado.builder()
                .nombre("Federico")
                .apellido("Mizzau")
                .mail("mail4@gmail.com")
                .telefono("3891234")
                .rol(rolEncargadoInstalaciones)
                .build();
        
        // Responsables de Reparación
        Empleado empleado5 = Empleado.builder()
                .nombre("Carlos")
                .apellido("Rodríguez")
                .mail("carlos.rodriguez@redsismica.com")
                .telefono("3891567")
                .rol(rolResponsableReparacion)
                .build();
        
        Empleado empleado6 = Empleado.builder()
                .nombre("Ana")
                .apellido("Martínez")
                .mail("ana.martinez@redsismica.com")
                .telefono("3891890")
                .rol(rolResponsableReparacion)
                .build();
        
        Empleado empleado7 = Empleado.builder()
                .nombre("Miguel")
                .apellido("Fernández")
                .mail("miguel.fernandez@redsismica.com")
                .telefono("3892123")
                .rol(rolResponsableReparacion)
                .build();
        
        empleadoRepository.saveAll(List.of(empleado1, empleado2, empleado3, empleado4,
                                           empleado5, empleado6, empleado7));
        log.info("✓ Empleados creados");
        
        // 3. Crear usuarios (del Data.cs original)
        Usuario usuario1 = Usuario.builder()
                .nombreUsuario("germanvelez")
                .contrasena("0001")
                .empleado(empleado1)
                .build();
        
        Usuario usuario2 = Usuario.builder()
                .nombreUsuario("marcelacattaneo")
                .contrasena("0002")
                .empleado(empleado2)
                .build();
        
        Usuario usuario3 = Usuario.builder()
                .nombreUsuario("salvadorbarbera")
                .contrasena("0003")
                .empleado(empleado3)
                .build();
        
        Usuario usuario4 = Usuario.builder()
                .nombreUsuario("federicomizzau")
                .contrasena("0004")
                .empleado(empleado4)
                .build();
        
        usuarioRepository.saveAll(List.of(usuario1, usuario2, usuario3, usuario4));
        log.info("✓ Usuarios creados");
        
        // 4. Crear sesión activa (usuario logueado - sesión SIN fecha fin)
        Sesion sesionActiva = Sesion.builder()
                .fechaInicio(LocalDateTime.now())
                .fechaFin(null)
                .usuarioLogueado(usuario1)
                .build();
        
        sesionRepository.save(sesionActiva);
        log.info("✓ Sesión activa creada (Germán Vélez)");
        
        // 5. Crear estados OI (del Data.cs original)
        EstadoOI estadoRealizada = EstadoOI.builder()
                .nombre("Realizada")
                .build();
        
        EstadoOI estadoCerrada = EstadoOI.builder()
                .nombre("Cerrada")
                .build();
        
        EstadoOI estadoPendiente = EstadoOI.builder()
                .nombre("PendienteDeRealizacion")
                .build();
        
        EstadoOI estadoParcial = EstadoOI.builder()
                .nombre("ParcialmenteRealizada")
                .build();
        
        estadoOIRepository.saveAll(List.of(estadoRealizada, estadoCerrada, estadoPendiente, estadoParcial));
        log.info("✓ Estados OI creados");
        
        // 6. Crear estados sismógrafo (del Data.cs original)
        EstadoSismografo estadoEsperaCert = EstadoSismografo.builder()
                .nombre("EnEsperaDeCertificacion")
                .build();
        
        EstadoSismografo estadoInstalacion = EstadoSismografo.builder()
                .nombre("EnInstalacion")
                .build();
        
        EstadoSismografo estadoEnLinea = EstadoSismografo.builder()
                .nombre("EnLinea")
                .build();
        
        EstadoSismografo estadoDeBaja = EstadoSismografo.builder()
                .nombre("DeBaja")
                .build();
        
        EstadoSismografo estadoDisponible = EstadoSismografo.builder()
                .nombre("Disponible")
                .build();
        
        EstadoSismografo estadoFueraServicio = EstadoSismografo.builder()
                .nombre("FueraDeServicio")
                .build();
        
        EstadoSismografo estadoHabilitado = EstadoSismografo.builder()
                .nombre("HabilitadoASerIncluido")
                .build();
        
        EstadoSismografo estadoIncluido = EstadoSismografo.builder()
                .nombre("IncluidoEnPlanDeConstruccion")
                .build();
        
        EstadoSismografo estadoInhabilitado = EstadoSismografo.builder()
                .nombre("InhabilitadoPorInspeccion")
                .build();
        
        EstadoSismografo estadoReclamado = EstadoSismografo.builder()
                .nombre("Reclamado")
                .build();
        
        estadoSismografoRepository.saveAll(List.of(estadoEsperaCert, estadoInstalacion, estadoEnLinea,
                estadoDeBaja, estadoDisponible, estadoFueraServicio, estadoHabilitado, estadoIncluido,
                estadoInhabilitado, estadoReclamado));
        log.info("✓ Estados sismógrafo creados");
        
        // 7. Crear tipos de motivo (del Data.cs original)
        MotivoTipo motivo1 = MotivoTipo.builder()
                .descripcion("Averia por vibracion")
                .build();
        
        MotivoTipo motivo2 = MotivoTipo.builder()
                .descripcion("Desgaste de componente")
                .build();
        
        MotivoTipo motivo3 = MotivoTipo.builder()
                .descripcion("Fallo en el sistema de registro")
                .build();
        
        MotivoTipo motivo4 = MotivoTipo.builder()
                .descripcion("Vandalismo")
                .build();
        
        MotivoTipo motivo5 = MotivoTipo.builder()
                .descripcion("Fallo en la fuente de alimentacion")
                .build();
        
        motivoTipoRepository.saveAll(List.of(motivo1, motivo2, motivo3, motivo4, motivo5));
        log.info("✓ Tipos de motivo creados");
        
        // 8. Crear estaciones sismológicas (del Data.cs original)
        EstacionSismologica estacion1 = EstacionSismologica.builder()
                .codigoEstacion(1)
                .nombre("Estacion1")
                .latitud(1.0)
                .longitud(1.0)
                .nroCertificacionAdquisicion("1")
                .documentoCertificacionAdquirido("true")
                .build();
        
        EstacionSismologica estacion2 = EstacionSismologica.builder()
                .codigoEstacion(2)
                .nombre("Estacion2")
                .latitud(2.0)
                .longitud(2.0)
                .nroCertificacionAdquisicion("2")
                .documentoCertificacionAdquirido("true")
                .build();
        
        EstacionSismologica estacion3 = EstacionSismologica.builder()
                .codigoEstacion(3)
                .nombre("Estacion3")
                .latitud(3.0)
                .longitud(3.0)
                .nroCertificacionAdquisicion("3")
                .documentoCertificacionAdquirido("true")
                .build();
        
        estacionRepository.saveAll(List.of(estacion1, estacion2, estacion3));
        log.info("✓ Estaciones sismológicas creadas");
        
        // 9. Crear sismógrafos (del Data.cs original)
        Sismografo sismografo1 = Sismografo.builder()
                .identificadorSismografo("1")
                .nroSerie("1001")
                .fechaAdquisicion(LocalDate.of(2022, 4, 5))
                .estacionSismologica(estacion1)
                .build();
        
        Sismografo sismografo2 = Sismografo.builder()
                .identificadorSismografo("2")
                .nroSerie("1002")
                .fechaAdquisicion(LocalDate.of(2022, 4, 5))
                .estacionSismologica(estacion2)
                .build();
        
        Sismografo sismografo3 = Sismografo.builder()
                .identificadorSismografo("3")
                .nroSerie("1003")
                .fechaAdquisicion(LocalDate.of(2022, 4, 5))
                .estacionSismologica(estacion3)
                .build();
        
        sismografoRepository.saveAll(List.of(sismografo1, sismografo2, sismografo3));
        log.info("✓ Sismógrafos creados");
        
        // 10. Crear cambios de estado para los sismógrafos (del Data.cs original)
        // Sismógrafo 1: EnInstalacion -> EnLinea -> InhabilitadoPorInspeccion
        CambioEstadoSismografo cambio1_instalacion = CambioEstadoSismografo.builder()
                .fechaHoraInicio(LocalDateTime.of(2025, 3, 5, 0, 0))
                .fechaHoraFin(LocalDateTime.of(2025, 4, 5, 0, 0))
                .estadoSismografo(estadoInstalacion)
                .responsableInspeccion(empleado1)
                .sismografo(sismografo1)
                .build();
        
        CambioEstadoSismografo cambio1_enlinea = CambioEstadoSismografo.builder()
                .fechaHoraInicio(LocalDateTime.of(2025, 4, 5, 0, 0))
                .fechaHoraFin(LocalDateTime.of(2025, 5, 5, 0, 0))
                .estadoSismografo(estadoEnLinea)
                .responsableInspeccion(empleado1)
                .sismografo(sismografo1)
                .build();
        
        CambioEstadoSismografo cambio1_inhabilitado = CambioEstadoSismografo.builder()
                .fechaHoraInicio(LocalDateTime.of(2025, 5, 5, 0, 0))
                .fechaHoraFin(null)
                .estadoSismografo(estadoInhabilitado)
                .responsableInspeccion(empleado1)
                .sismografo(sismografo1)
                .build();
        
        // Sismógrafo 2: EnInstalacion -> EnLinea -> InhabilitadoPorInspeccion
        CambioEstadoSismografo cambio2_instalacion = CambioEstadoSismografo.builder()
                .fechaHoraInicio(LocalDateTime.of(2025, 3, 5, 0, 0))
                .fechaHoraFin(LocalDateTime.of(2025, 4, 5, 0, 0))
                .estadoSismografo(estadoInstalacion)
                .responsableInspeccion(empleado2)
                .sismografo(sismografo2)
                .build();
        
        CambioEstadoSismografo cambio2_enlinea = CambioEstadoSismografo.builder()
                .fechaHoraInicio(LocalDateTime.of(2025, 4, 5, 0, 0))
                .fechaHoraFin(LocalDateTime.of(2025, 5, 5, 0, 0))
                .estadoSismografo(estadoEnLinea)
                .responsableInspeccion(empleado2)
                .sismografo(sismografo2)
                .build();
        
        CambioEstadoSismografo cambio2_inhabilitado = CambioEstadoSismografo.builder()
                .fechaHoraInicio(LocalDateTime.of(2025, 5, 5, 0, 0))
                .fechaHoraFin(null)
                .estadoSismografo(estadoInhabilitado)
                .responsableInspeccion(empleado2)
                .sismografo(sismografo2)
                .build();
        
        // Sismógrafo 3: EnInstalacion -> EnLinea -> InhabilitadoPorInspeccion
        CambioEstadoSismografo cambio3_instalacion = CambioEstadoSismografo.builder()
                .fechaHoraInicio(LocalDateTime.of(2025, 3, 5, 0, 0))
                .fechaHoraFin(LocalDateTime.of(2025, 4, 5, 0, 0))
                .estadoSismografo(estadoInstalacion)
                .responsableInspeccion(empleado1)
                .sismografo(sismografo3)
                .build();
        
        CambioEstadoSismografo cambio3_enlinea = CambioEstadoSismografo.builder()
                .fechaHoraInicio(LocalDateTime.of(2025, 4, 5, 0, 0))
                .fechaHoraFin(LocalDateTime.of(2025, 5, 5, 0, 0))
                .estadoSismografo(estadoEnLinea)
                .responsableInspeccion(empleado1)
                .sismografo(sismografo3)
                .build();
        
        CambioEstadoSismografo cambio3_inhabilitado = CambioEstadoSismografo.builder()
                .fechaHoraInicio(LocalDateTime.of(2025, 5, 5, 0, 0))
                .fechaHoraFin(null)
                .estadoSismografo(estadoInhabilitado)
                .responsableInspeccion(empleado1)
                .sismografo(sismografo3)
                .build();
        
        cambioEstadoRepository.saveAll(List.of(
                cambio1_instalacion, cambio1_enlinea, cambio1_inhabilitado,
                cambio2_instalacion, cambio2_enlinea, cambio2_inhabilitado,
                cambio3_instalacion, cambio3_enlinea, cambio3_inhabilitado
        ));
        log.info("✓ Cambios de estado creados");
        
        // 11. Crear órdenes de inspección (del Data.cs original)
        // Órdenes REALIZADAS (listas para cerrar)
        OrdenDeInspeccion orden1 = OrdenDeInspeccion.builder()
                .numeroOrden(1)
                .fechaHoraInicio(LocalDateTime.of(2025, 4, 5, 0, 0))
                .fechaHoraFinalizacion(LocalDateTime.of(2025, 5, 5, 0, 0))
                .empleado(empleado1)
                .estadoOI(estadoRealizada)
                .estacionSismologica(estacion1)
                .build();
        
        OrdenDeInspeccion orden2 = OrdenDeInspeccion.builder()
                .numeroOrden(2)
                .fechaHoraInicio(LocalDateTime.of(2025, 4, 5, 0, 0))
                .fechaHoraFinalizacion(LocalDateTime.of(2025, 6, 6, 0, 0))
                .empleado(empleado1)
                .estadoOI(estadoRealizada)
                .estacionSismologica(estacion2)
                .build();
        
        OrdenDeInspeccion orden3 = OrdenDeInspeccion.builder()
                .numeroOrden(3)
                .fechaHoraInicio(LocalDateTime.of(2025, 4, 5, 0, 0))
                .fechaHoraFinalizacion(LocalDateTime.of(2025, 5, 5, 0, 0))
                .empleado(empleado2)
                .estadoOI(estadoRealizada)
                .estacionSismologica(estacion1)
                .build();
        
        OrdenDeInspeccion orden4 = OrdenDeInspeccion.builder()
                .numeroOrden(4)
                .fechaHoraInicio(LocalDateTime.of(2025, 4, 5, 0, 0))
                .fechaHoraFinalizacion(LocalDateTime.of(2025, 5, 5, 0, 0))
                .empleado(empleado2)
                .estadoOI(estadoRealizada)
                .estacionSismologica(estacion1)
                .build();
        
        // Órdenes CERRADAS (ya procesadas)
        OrdenDeInspeccion orden5 = OrdenDeInspeccion.builder()
                .numeroOrden(5)
                .fechaHoraInicio(LocalDateTime.of(2025, 4, 5, 0, 0))
                .fechaHoraFinalizacion(LocalDateTime.of(2025, 7, 7, 0, 0))
                .observacionCierre("Observacion1")
                .empleado(empleado1)
                .estadoOI(estadoCerrada)
                .estacionSismologica(estacion1)
                .build();
        
        OrdenDeInspeccion orden6 = OrdenDeInspeccion.builder()
                .numeroOrden(6)
                .fechaHoraInicio(LocalDateTime.of(2025, 4, 5, 0, 0))
                .fechaHoraFinalizacion(LocalDateTime.of(2025, 8, 8, 0, 0))
                .observacionCierre("Observacion2")
                .empleado(empleado1)
                .estadoOI(estadoCerrada)
                .estacionSismologica(estacion2)
                .build();
        
        OrdenDeInspeccion orden7 = OrdenDeInspeccion.builder()
                .numeroOrden(7)
                .fechaHoraInicio(LocalDateTime.of(2025, 4, 5, 0, 0))
                .fechaHoraFinalizacion(LocalDateTime.of(2025, 7, 7, 0, 0))
                .observacionCierre("Observacion3")
                .empleado(empleado2)
                .estadoOI(estadoCerrada)
                .estacionSismologica(estacion1)
                .build();
        
        OrdenDeInspeccion orden8 = OrdenDeInspeccion.builder()
                .numeroOrden(8)
                .fechaHoraInicio(LocalDateTime.of(2025, 4, 5, 0, 0))
                .fechaHoraFinalizacion(LocalDateTime.of(2025, 7, 7, 0, 0))
                .observacionCierre("Observacion4")
                .empleado(empleado2)
                .estadoOI(estadoCerrada)
                .estacionSismologica(estacion1)
                .build();
        
        OrdenDeInspeccion orden9 = OrdenDeInspeccion.builder()
                .numeroOrden(9)
                .fechaHoraInicio(LocalDateTime.of(2025, 4, 5, 0, 0))
                .fechaHoraFinalizacion(LocalDateTime.of(2025, 3, 5, 0, 0))
                .empleado(empleado1)
                .estadoOI(estadoRealizada)
                .estacionSismologica(estacion1)
                .build();
        
        OrdenDeInspeccion orden10 = OrdenDeInspeccion.builder()
                .numeroOrden(10)
                .fechaHoraInicio(LocalDateTime.of(2025, 4, 5, 0, 0))
                .fechaHoraFinalizacion(LocalDateTime.of(2025, 9, 5, 0, 0))
                .empleado(empleado1)
                .estadoOI(estadoRealizada)
                .estacionSismologica(estacion3)
                .build();
        
        ordenRepository.saveAll(List.of(orden1, orden2, orden3, orden4, orden5, orden6, orden7, orden8, orden9, orden10));
        log.info("✓ Órdenes de inspección creadas");
        
        log.info("===========================================");
        log.info("✓✓✓ Base de datos inicializada exitosamente con datos originales del proyecto C#");
        log.info("===========================================");
        log.info("Datos cargados:");
        log.info("  - Usuarios: germanvelez/0001, marcelacattaneo/0002, salvadorbarbera/0003, federicomizzau/0004");
        log.info("  - Usuario logueado: Germán Vélez (ResponsableDeInspecciones)");
        log.info("  - Empleados: 7 (incluye 3 Responsables de Reparación)");
        log.info("  - Responsables de Reparación:");
        log.info("      • Carlos Rodríguez (carlos.rodriguez@redsismica.com)");
        log.info("      • Ana Martínez (ana.martinez@redsismica.com)");
        log.info("      • Miguel Fernández (miguel.fernandez@redsismica.com)");
        log.info("  - Roles: 5 (incluye ResponsableEnReparacion)");
        log.info("  - Estados OI: 4");
        log.info("  - Estados Sismógrafo: 10");
        log.info("  - Motivos: 5");
        log.info("  - Estaciones: 3 (Estacion1, Estacion2, Estacion3)");
        log.info("  - Sismógrafos: 3 (IDs: 1, 2, 3)");
        log.info("  - Cambios de estado: 9 (3 por sismógrafo)");
        log.info("  - Órdenes de inspección: 10 (6 Realizadas, 4 Cerradas)");
        log.info("===========================================");
    }
}
