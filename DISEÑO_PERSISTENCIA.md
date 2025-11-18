# 📌 Resumen de Diseño de Persistencia (Punto 4)

Este proyecto implementa el caso de uso rediseñado aplicando patrones de diseño y respetando los patrones de IHM para la interfaz de usuario. A continuación se detallan los ítems requeridos:

### 1. Lenguaje de programación utilizado
- **Java 21** (LTS)
    - Moderno, seguro y robusto, con soporte para nuevas características como records, pattern matching y text blocks.

### 2. Framework de programación
- **Spring Boot 3.3.5**
    - Framework principal para la lógica de negocio, gestión de dependencias y configuración.
- **JavaFX 21.0.1**
    - Utilizado para la interfaz gráfica de usuario (IHM), cumpliendo los patrones de diseño de UI.

### 3. Tecnología (Web/Escritorio)
- **Aplicación de Escritorio**
    - La interfaz de usuario se desarrolla con JavaFX, permitiendo una experiencia nativa en Windows y multiplataforma.

### 4. Base de datos y framework de persistencia utilizado
- **Base de datos:**
    - **H2** (desarrollo): Base embebida, ideal para pruebas y desarrollo local.
    - **MySQL 8.x** (producción): Motor robusto y escalable para ambientes productivos.
- **Framework de persistencia:**
    - **Spring Data JPA**: Abstracción sobre JPA para acceso y gestión de datos relacionales.
    - **Hibernate ORM 6.x**: Proveedor JPA utilizado por Spring Boot para el mapeo objeto-relacional.
    - **Flyway**: Control de versiones y migraciones de la base de datos.

### 5. Patrones de diseño aplicados
- **Repository:** Abstracción del acceso a datos, facilitando el testeo y la mantenibilidad.
- **Observer:** Notificaciones reactivas y persistidas, integradas con la lógica de negocio y la capa de persistencia. Se suscribe una única instancia de cada observador, evitando duplicados en la notificación.
- **DTO:** Transferencia segura de datos entre capas, evitando exponer entidades directamente.

### 6. Cumplimiento de requisitos
| Ítem | Implementación | Estado |
|------|---------------|--------|
| Lenguaje | Java 21 | ✅ |
| Framework | Spring Boot 3.3.5 + JavaFX 21 | ✅ |
| Tecnología | Escritorio | ✅ |
| Base de datos | H2/MySQL + JPA/Hibernate | ✅ |
| Persistencia | Spring Data JPA + Hibernate | ✅ |

---
# 🗄️ Diseño de Persistencia - PPAI Red Sísmica

**Proyecto:** Sistema de Control Red Sísmica  
**Última actualización:** Noviembre 6, 2025  
**Estado:** ✅ Implementado con Spring Data JPA + Flyway

---

## 📋 Índice

1. [Resumen Ejecutivo](#-resumen-ejecutivo)
2. [Stack Tecnológico](#-stack-tecnológico)
3. [Arquitectura de Persistencia](#-arquitectura-de-persistencia)
4. [Base de Datos](#-base-de-datos)
5. [Framework de Persistencia](#-framework-de-persistencia)
6. [Migración de Datos](#-migración-de-datos)
7. [Modelo de Datos](#-modelo-de-datos)
8. [Patrones Implementados](#-patrones-implementados)
9. [Gestión de Transacciones](#-gestión-de-transacciones)
10. [Estrategia de Notificaciones Persistidas](#-estrategia-de-notificaciones-persistidas)

---

## 🎯 Resumen Ejecutivo

Este documento describe la implementación del diseño de persistencia para el sistema PPAI Red Sísmica, desarrollado como una **aplicación de escritorio híbrida** que combina:

- **Interfaz de usuario:** JavaFX (tecnología de escritorio nativa)
- **Backend:** Spring Boot con persistencia JPA
- **Base de datos:** H2 (desarrollo) / MySQL (producción)

El sistema implementa el caso de uso **"Cerrar Orden de Inspección"** utilizando el patrón **Observer** para notificaciones en tiempo real y el patrón **Repository** para la capa de persistencia.

---

## 🛠️ Stack Tecnológico

### Lenguaje de Programación
- **Java 21** (LTS - Long Term Support)
- Versión moderna con características como:
  - Pattern Matching
  - Records
  - Text Blocks
  - Enhanced Switch Expressions

### Framework Principal
- **Spring Boot 3.3.5**
  - Spring Framework 6.x
  - Spring Data JPA
  - Spring Web (para REST API opcional)
  - Spring Events (para eventos transaccionales)

### Interfaz de Usuario
- **JavaFX 21.0.1**
- **Tecnología:** Escritorio (Desktop Application)
- **Plataforma:** Windows (con soporte multiplataforma)

### Framework de Persistencia
- **Spring Data JPA** con **Hibernate** como proveedor JPA
- **Hibernate ORM 6.x** (incluido con Spring Boot 3.3.5)

### Gestión de Dependencias
- **Maven 3.x** con `pom.xml`
- Plugins:
  - `spring-boot-maven-plugin`
  - `javafx-maven-plugin`
  - `maven-compiler-plugin` (Java 21)

### Utilidades
- **Lombok 1.18.30** - Reducción de código boilerplate
- **Flyway 10.10.0** - Migración y versionado de base de datos

---

## 🏗️ Arquitectura de Persistencia

### Capas de la Aplicación

```
┌─────────────────────────────────────────────────────────┐
│              Capa de Presentación (JavaFX)              │
│  MenuPrincipal, PantallaCierreOI, InterfazEmail, etc.  │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│           Capa de Lógica de Negocio (Services)          │
│    GestorCierreOI, NotificacionListener, Observer       │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│         Capa de Persistencia (Repositories)             │
│    OrdenDeInspeccionRepository, NotificacionRepository  │
│    EmpleadoRepository, SismografoRepository, etc.       │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│              Framework JPA/Hibernate                     │
│         EntityManager, Transaction Management           │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│                    Base de Datos                         │
│              H2 (dev) / MySQL (prod)                    │
└─────────────────────────────────────────────────────────┘
```

### Principios de Diseño

1. **Separación de Responsabilidades:**
   - Presentación → JavaFX controllers
   - Lógica de negocio → Services (@Service)
   - Persistencia → Repositories (@Repository)
   - Modelo de dominio → Entities (@Entity)

2. **Inyección de Dependencias:**
   - Uso de `@RequiredArgsConstructor` (Lombok) + `final` fields
   - No uso de `@Autowired` en campos (mejor práctica)

3. **Transacciones Declarativas:**
   - `@Transactional` en métodos de servicio
   - Propagación configurada según necesidad
   - Eventos transaccionales para notificaciones

---

## 🗄️ Base de Datos

### Base de Datos de Desarrollo

**Motor:** H2 Database 2.2.224

**Características:**
- Base de datos embebida en archivo
- Compatible con sintaxis MySQL/PostgreSQL
- Console web integrada en `/h2-console`
- Ideal para desarrollo y pruebas

**Configuración (`application.properties`):**
```properties
spring.datasource.url=jdbc:h2:file:./data/ppai_sismos;AUTO_SERVER=TRUE
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

**Ubicación física:** `./data/ppai_sismos.mv.db`

### Base de Datos de Producción

**Motor:** MySQL 8.x (Connector incluido en `pom.xml`)

**Configuración preparada para:**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ppai_sismos
spring.datasource.driverClassName=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=yourpassword

spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
```

**Compatibilidad:**
- Todas las migraciones Flyway son compatibles H2/MySQL
- Sintaxis SQL estándar (AUTO_INCREMENT, BIGINT, VARCHAR, etc.)

---

## ⚙️ Framework de Persistencia

### Spring Data JPA

**¿Qué es?**
Spring Data JPA es una abstracción sobre JPA (Java Persistence API) que simplifica el acceso a datos relacionales mediante:

- **Repositories:** Interfaces que Spring implementa automáticamente
- **Query Methods:** Métodos que se traducen a SQL automáticamente
- **Custom Queries:** Uso de `@Query` con JPQL o SQL nativo
- **Paginación y Ordenamiento:** Soporte integrado

**Ejemplo de Repository:**
```java
@Repository
public interface OrdenDeInspeccionRepository extends JpaRepository<OrdenDeInspeccion, Long> {
    // Spring Data genera automáticamente la implementación
    List<OrdenDeInspeccion> findByEstadoOI_Nombre(String nombreEstado);
    
    Optional<OrdenDeInspeccion> findByNumeroOrden(Integer numeroOrden);
}
```

### Hibernate como Proveedor JPA

**Versión:** Hibernate ORM 6.x (incluido en Spring Boot 3.3.5)

**Características utilizadas:**
- **Lazy Loading:** Relaciones se cargan bajo demanda
- **Cascade Operations:** Propagación automática de operaciones
- **Bidirectional Relationships:** Relaciones en ambas direcciones
- **Naming Strategy:** Conversión automática camelCase → snake_case

**Configuración:**
```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.use_sql_comments=true
spring.jpa.hibernate.naming.physical-strategy=org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy
```

### Anotaciones JPA Utilizadas

| Anotación | Propósito | Ejemplo en el Proyecto |
|-----------|-----------|------------------------|
| `@Entity` | Marca clase como entidad persistible | Todas las clases del modelo |
| `@Table` | Especifica nombre de tabla | `@Table(name = "ordenes_inspeccion")` |
| `@Id` | Define clave primaria | `private Long id` |
| `@GeneratedValue` | Generación automática de ID | `strategy = GenerationType.IDENTITY` |
| `@Column` | Mapea campo a columna | `@Column(name = "numero_orden")` |
| `@ManyToOne` | Relación muchos-a-uno | `OrdenDeInspeccion → Empleado` |
| `@OneToMany` | Relación uno-a-muchos | `Empleado → List<OrdenDeInspeccion>` |
| `@JoinColumn` | Define columna de FK | `@JoinColumn(name = "empleado_id")` |
| `@Temporal` | Manejo de fechas | Reemplazado por `LocalDateTime` (Java 8+) |

---

## 🔄 Migración de Datos

### Flyway - Control de Versiones de BD

**¿Qué es Flyway?**
Herramienta de migración de bases de datos que aplica cambios de forma versionada, reproducible y auditable.

**Ventajas:**
- ✅ Control de versiones del esquema de BD
- ✅ Migraciones reproducibles en cualquier entorno
- ✅ Rollback automático en caso de error
- ✅ Historial de cambios en tabla `flyway_schema_history`

### Estructura de Migraciones

**Ubicación:** `src/main/resources/db/migration/`

**Nomenclatura:** `V{version}__{descripcion}.sql`

**Ejemplo:** `V1__init.sql`

### Migración V1__init.sql

**Propósito:**
Crear el esquema inicial de la base de datos y cargar **datos maestros** (master data).

**Contenido:**

#### 1️⃣ Tablas del Dominio (12 tablas)

```sql
-- Entidades de seguridad y usuarios
roles
empleados
usuarios
sesiones

-- Entidades del negocio principal
estaciones_sismologicas
sismografos
estados_sismografo
ordenes_inspeccion
estados_oi
cambio_estado_sismografo
motivos_tipo

-- Tabla de auditoría de notificaciones
notificaciones
```

#### 2️⃣ Relaciones Implementadas

```sql
-- Ejemplos de Foreign Keys
empleados.rol_id → roles.id
usuarios.empleado_id → empleados.id
ordenes_inspeccion.empleado_id → empleados.id
ordenes_inspeccion.estado_oi_id → estados_oi.id
ordenes_inspeccion.estacion_sismologica_id → estaciones_sismologicas.id
sismografos.estacion_sismologica_id → estaciones_sismologicas.id
cambio_estado_sismografo.sismografo_id → sismografos.id
cambio_estado_sismografo.empleado_id → empleados.id
notificaciones.orden_id → ordenes_inspeccion.id
```

#### 3️⃣ Datos Maestros Cargados

**Roles (5 registros):**
```sql
INSERT INTO roles (nombre, descripcion) VALUES 
  ('ResponsableDeInspecciones', 'Responsable de realizar inspecciones'),
  ('AnalistaSupervisor', 'Supervisor de análisis sísmicos'),
  ('ResponsableEnReparacion', 'Responsable de reparaciones'),
  ('AnalistaEnSismos', 'Analista especializado en sismos'),
  ('EncargadoDeInstalaciones', 'Encargado de instalaciones de equipos');
```

**Estados de Orden de Inspección (4 registros):**
```sql
INSERT INTO estados_oi (nombre) VALUES 
  ('Realizada'),
  ('Cerrada'),
  ('PendienteDeRealizacion'),
  ('ParcialmenteRealizada');
```

**Estados de Sismógrafo (10 registros):**
```sql
INSERT INTO estados_sismografo (nombre) VALUES 
  ('EnEsperaDeCertificacion'),
  ('EnInstalacion'),
  ('EnLinea'),
  ('DeBaja'),
  ('Disponible'),
  ('FueraDeServicio'),
  ('HabilitadoASerIncluido'),
  ('IncluidoEnPlanDeConstruccion'),
  ('InhabilitadoPorInspeccion'),
  ('Reclamado');
```

**Tipos de Motivo (5 registros):**
```sql
INSERT INTO motivos_tipo (descripcion) VALUES 
  ('Averia por vibracion'),
  ('Desgaste de componente'),
  ('Fallo en el sistema de registro'),
  ('Vandalismo'),
  ('Fallo en la fuente de alimentacion');
```

### Datos de Prueba (DataInitializer)

Los **datos de prueba** (órdenes de inspección, empleados de prueba, etc.) NO están en Flyway.

Se cargan mediante `DataInitializer.java` (anotado con `@Component` + `@PostConstruct`):

```java
@PostConstruct
public void init() {
    // Solo ejecuta si la BD está vacía
    if (ordenRepo.count() == 0) {
        cargarDatosDePrueba();
    }
}
```

**Ventaja de esta separación:**
- ✅ Datos maestros en producción → Flyway (V1__init.sql)
- ✅ Datos de prueba solo en desarrollo → DataInitializer.java

---

## 📊 Modelo de Datos

### Entidades Principales

#### 1. OrdenDeInspeccion
```java
@Entity
@Table(name = "ordenes_inspeccion")
public class OrdenDeInspeccion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private Integer numeroOrden;
    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraFinalizacion;
    private LocalDateTime fechaHoraCierre;
    private String observacionCierre;
    
    @ManyToOne
    @JoinColumn(name = "empleado_id")
    private Empleado empleado;
    
    @ManyToOne
    @JoinColumn(name = "estado_oi_id")
    private EstadoOI estadoOI;
    
    @ManyToOne
    @JoinColumn(name = "estacion_sismologica_id")
    private EstacionSismologica estacionSismologica;
}
```

#### 2. Notificacion (Nueva - Para auditoría)
```java
@Entity
@Table(name = "notificaciones")
public class Notificacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String identificacionSismografo;
    private String estado;
    private LocalDateTime fechaHora;
    private String motivosYComentarios;
}
```

#### 3. CambioEstadoSismografo
```java
@Entity
@Table(name = "cambio_estado_sismografo")
public class CambioEstadoSismografo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "sismografo_id")
    private Sismografo sismografo;
    
    private LocalDateTime fecha;
    private String comentario;
    
    @ManyToOne
    @JoinColumn(name = "empleado_id")
    private Empleado responsableInspeccion;
    
    @OneToMany(mappedBy = "cambioEstadoSismografo", cascade = CascadeType.ALL)
    private List<MotivoFueraServicio> motivosFueraServicio = new ArrayList<>();
}
```

### Diagrama Entidad-Relación Simplificado

```
┌──────────────────┐         ┌──────────────────┐
│      Roles       │◄────────│    Empleados     │
└──────────────────┘ 1     * └──────────────────┘
                                      ▲
                                      │ 1
                                      │
┌──────────────────┐         ┌───────┴──────────┐
│   Estados OI     │◄────────│ Orden Inspeccion │
└──────────────────┘ 1     * └──────────────────┘
                                      │
                                      │ 1
                                      │
┌──────────────────┐         ┌───────▼──────────┐
│  Notificaciones  │         │  Estación        │
│   (auditoría)    │         │  Sismológica     │
└──────────────────┘         └──────────────────┘
         ▲                            │ 1
         │ *                          │
         │                            ▼ *
         │                   ┌──────────────────┐
         │                   │   Sismógrafos    │
         │                   └──────────────────┘
         │                            │ 1
         │                            │
         │                            ▼ *
         │                   ┌──────────────────┐
         └───────────────────│ Cambio Estado    │
                             │   Sismógrafo     │
                             └──────────────────┘
```

### Estadísticas del Modelo

```
📊 Total de Entidades: 12
   ├─ Entidades de seguridad: 4 (Rol, Empleado, Usuario, Sesion)
   ├─ Entidades de negocio: 7 (OrdenDeInspeccion, EstacionSismologica, 
   │                            Sismografo, CambioEstadoSismografo, etc.)
   └─ Entidades de auditoría: 1 (Notificacion)

📈 Total de Relaciones: 10+
   ├─ @ManyToOne: 8
   └─ @OneToMany: 4 (bidireccionales)
```

---

## 🎨 Patrones Implementados

### 1. Patrón Repository

**Definición:**
Abstrae la lógica de acceso a datos, proporcionando una interfaz similar a una colección en memoria.

**Implementación:**
```java
@Repository
public interface OrdenDeInspeccionRepository extends JpaRepository<OrdenDeInspeccion, Long> {
    // Spring Data implementa automáticamente estos métodos
    List<OrdenDeInspeccion> findByEstadoOI_Nombre(String nombreEstado);
    Optional<OrdenDeInspeccion> findByNumeroOrden(Integer numeroOrden);
}
```

**Ventajas:**
- ✅ Código declarativo (sin SQL manual)
- ✅ Testeable (fácil de mockear)
- ✅ Cambio de BD transparente para la lógica de negocio

**Repositories Implementados:**
```
OrdenDeInspeccionRepository
EmpleadoRepository
EstacionSismologicaRepository
SismografoRepository
NotificacionRepository
EstadoOIRepository
EstadoSismografoRepository
MotivoTipoRepository
RolRepository
UsuarioRepository
SesionRepository
CambioEstadoSismografoRepository
```

### 2. Patrón Observer (Integrado con Persistencia)

**Definición:**
Permite que objetos observadores se suscriban a eventos y sean notificados automáticamente.

**Implementación en el Proyecto:**

#### Sujeto (ISujeto)
```java
public interface ISujeto {
    void agregarObservador(IObservadorCierreOI obs);
    void quitarObservador(IObservadorCierreOI obs);
    void notificar();
}
```

#### Observador (IObservadorCierreOI)
```java
public interface IObservadorCierreOI {
    void actualizarCierreOI(String textoNotificacion, String dominioNotificacion, 
                            LocalDateTime fechaHora);
}
```

#### Observadores Concretos
- `InterfazEmail` - Muestra popups con emails a notificar
- `InterfazMonitor` - Notifica a monitores de la estación

**Integración con Persistencia:**
Ver sección [Gestión de Transacciones](#-gestión-de-transacciones) para detalles de cómo las notificaciones se persisten después del commit.

### 3. Patrón DTO (Data Transfer Object)

**Propósito:**
Transferir datos entre capas sin exponer entidades JPA directamente.

**Ejemplos:**
```java
// Para mostrar datos en la UI sin lazy loading exceptions
@Data
public class DatosOrdenParaPantalla {
    private Long id;
    private Integer numeroOrden;
    private String nombreEstado;
    private LocalDateTime fechaInicio;
    private String codigoEstacion;
}

// Para recibir datos del cerrar orden vía API REST
@Data
public class CerrarOrdenRequest {
    private String observacion;
    private List<MotivoIdComentario> motivos;
}

// Para capturar motivo + comentario juntos
@Data
public class MotivoYComentario {
    private MotivoFueraServicio motivo;
    private String comentario;
}
```

---

## 🔒 Gestión de Transacciones

### Anotación @Transactional

**Ubicación:** Capa de servicio (`@Service`)

**Ejemplo:**
```java
@Service
@RequiredArgsConstructor
public class GestorCierreOI implements ISujeto {
    
    @Transactional  // Transacción completa para cerrar orden
    public boolean cerrarOrdenPorId(Long ordenId, String observacion, 
                                    List<MotivoIdComentario> motivos) {
        // 1. Buscar orden
        OrdenDeInspeccion oi = ordenRepo.findById(ordenId)
            .orElseThrow(() -> new RuntimeException("Orden no encontrada"));
        
        // 2. Validar que tenga sismógrafos con cambio de estado
        if (!oi.getEstacionSismologica().tieneSismografosConCambioEstado()) {
            return false;
        }
        
        // 3. Actualizar orden
        oi.setEstadoOI(estadoCerrada);
        oi.setFechaHoraCierre(LocalDateTime.now());
        oi.setObservacionCierre(observacion);
        ordenRepo.save(oi);  // Persist
        
        // 4. Actualizar estados de sismógrafos
        actualizarEstadosSismografos(oi, motivos);
        
        // 5. Preparar notificación (sin enviar aún)
        String textoNot = prepararNotificacion();
        String dominio = buscarEmailsResponsables();
        
        // 6. Publicar evento (se procesa DESPUÉS del commit)
        publisher.publishEvent(new NotificacionEvento(
            ordenId, textoNot, dominio, LocalDateTime.now()
        ));
        
        return true;
        // Al salir de este método, la transacción hace COMMIT
    }
}
```

### Propagación de Transacciones

**Configuraciones Utilizadas:**

| Propagación | Uso | Ejemplo en el Proyecto |
|-------------|-----|------------------------|
| `REQUIRED` (default) | Usa transacción existente o crea nueva | `@Transactional` sin propagation |
| `REQUIRES_NEW` | Siempre crea nueva transacción | `NotificacionListener` |

### Eventos Transaccionales

**Problema a resolver:**
Si notificamos a observadores DENTRO de la transacción, un error en la notificación podría hacer rollback de la orden (no deseado).

**Solución: @TransactionalEventListener**

```java
@Component
@RequiredArgsConstructor
@Slf4j
public class NotificacionListener {
    
    private final NotificacionRepository notificacionRepository;
    private final GestorCierreOI gestor;
    
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onNotificacion(NotificacionEvento ev) {
        log.info("[NotificacionListener] Evento recibido AFTER_COMMIT");
        
        // 1) Persistir notificaciones en BD
        String[] emails = ev.getDominioNotificacion().split("[,;]");
        for (String email : emails) {
            Notificacion n = Notificacion.builder()
                .orden(ordenRepo.findById(ev.getOrdenId()).orElse(null))
                .sistemaDestino("EMAIL")
                .destinatario(email.trim())
                .estado("ENVIADO")
                .intentos(1)
                .fechaEnvio(ev.getFechaHora())
                .build();
            notificacionRepository.save(n);
        }
        
        // 2) Notificar a observadores (popups)
        gestor.notificar();
    }
}
```

**Ventajas de esta estrategia:**
- ✅ La orden se guarda ANTES de notificar
- ✅ Si falla la notificación, la orden ya está cerrada (no se pierde)
- ✅ Las notificaciones se persisten en una transacción separada (auditoría)
- ✅ Los popups de JavaFX se muestran DESPUÉS de confirmar persistencia

---

## 📧 Estrategia de Notificaciones Persistidas

### Tabla `notificaciones`

**Propósito:**
Auditoría completa de todas las notificaciones enviadas por el sistema.

**Esquema:**
```sql
CREATE TABLE notificaciones (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  orden_id BIGINT,                      -- FK a ordenes_inspeccion
  sistema_destino VARCHAR(100),         -- "EMAIL" o "MONITOR"
  destinatario VARCHAR(255),            -- email o nombre del monitor
  estado VARCHAR(50),                   -- "ENVIADO", "ERROR", "REINTENTO"
  intentos INT DEFAULT 0,               -- Contador de reintentos
  last_error TEXT,                      -- Último error capturado
  fecha_envio TIMESTAMP NULL,           -- Fecha/hora del envío
  FOREIGN KEY (orden_id) REFERENCES ordenes_inspeccion(id)
);
```

### Lógica de Persistencia

**Flujo de Notificación:**

```
┌─────────────────────────────────────────────────────────┐
│ 1. Usuario cierra orden (UI o REST API)                │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│ 2. GestorCierreOI.cerrarOrdenPorId()                   │
│    - @Transactional (REQUIRED)                          │
│    - Actualiza orden y sismógrafos                      │
│    - Prepara texto de notificación                      │
│    - Publica NotificacionEvento                         │
│    - COMMIT de transacción principal                    │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│ 3. NotificacionListener.onNotificacion()                │
│    - @TransactionalEventListener(AFTER_COMMIT)          │
│    - @Transactional(REQUIRES_NEW)                       │
│    - Se ejecuta SOLO si la transacción anterior hizo    │
│      COMMIT exitoso                                     │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│ 4. Persistencia de notificaciones                       │
│    - Separa emails por coma/punto y coma                │
│    - Crea UNA fila por cada destinatario                │
│    - Asocia con la orden (FK orden_id)                  │
│    - Guarda monitores notificados                       │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│ 5. Notificación a observadores (UI)                     │
│    - InterfazEmail: muestra popups JavaFX               │
│    - InterfazMonitor: notifica monitores                │
└─────────────────────────────────────────────────────────┘
```

### Ejemplo de Datos Persistidos

**Caso:** Cerrar Orden #2 con 4 emails y 4 monitores

**Resultado en `notificaciones`:**

| id | orden_id | sistema_destino | destinatario | estado | intentos | fecha_envio |
|----|----------|-----------------|--------------|--------|----------|-------------|
| 1  | 2        | EMAIL           | empleado1@red.gov | ENVIADO | 1 | 2025-11-06 10:30:15 |
| 2  | 2        | EMAIL           | empleado2@red.gov | ENVIADO | 1 | 2025-11-06 10:30:15 |
| 3  | 2        | EMAIL           | empleado3@red.gov | ENVIADO | 1 | 2025-11-06 10:30:15 |
| 4  | 2        | EMAIL           | empleado4@red.gov | ENVIADO | 1 | 2025-11-06 10:30:15 |
| 5  | 2        | MONITOR         | Monitor Juan | ENVIADO | 1 | 2025-11-06 10:30:15 |
| 6  | 2        | MONITOR         | Monitor María | ENVIADO | 1 | 2025-11-06 10:30:15 |
| 7  | 2        | MONITOR         | Monitor Pedro | ENVIADO | 1 | 2025-11-06 10:30:15 |
| 8  | 2        | MONITOR         | Monitor Ana | ENVIADO | 1 | 2025-11-06 10:30:15 |

**Consulta para validar:**
```sql
SELECT COUNT(DISTINCT sistema_destino) AS sistemas,
       COUNT(*) AS destinatarios
FROM notificaciones
WHERE orden_id = 2;
```

**Resultado esperado:**
```
sistemas: 2  (EMAIL, MONITOR)
destinatarios: 8  (4 emails + 4 monitores)
```

### UI de Notificación

**Pantalla final después de cerrar orden:**

```
┌──────────────────────────────────────────────┐
│  ✅ Orden cerrada con éxito                  │
│                                              │
│  Se notificó a 2 sistema(s) (8 destinata-   │
│  rio(s)):                                    │
│                                              │
│  📧 EMAIL:                                   │
│     empleado1@red.gov,                       │
│     empleado2@red.gov,                       │
│     empleado3@red.gov,                       │
│     empleado4@red.gov                        │
│                                              │
│  🖥️ MONITOR:                                 │
│     Monitor Juan                             │
│     Monitor María                            │
│     Monitor Pedro                            │
│     Monitor Ana                              │
│                                              │
│            [ Aceptar ]                       │
└──────────────────────────────────────────────┘
```

---

## 📈 Ventajas del Diseño Implementado

### 1. Integridad Transaccional
- ✅ La orden se guarda primero, las notificaciones después
- ✅ Si falla una notificación, no se pierde el cierre de orden
- ✅ Auditoría completa en tabla `notificaciones`

### 2. Escalabilidad
- ✅ Cambio de H2 a MySQL sin modificar código Java
- ✅ Posibilidad de agregar PostgreSQL/Oracle con mínimos cambios
- ✅ Conexiones manejadas por HikariCP (pool de conexiones)

### 3. Mantenibilidad
- ✅ Migraciones versionadas con Flyway
- ✅ Separación de datos maestros (SQL) vs datos de prueba (Java)
- ✅ Repositories testeable sin BD (mocks)

### 4. Rendimiento
- ✅ Lazy loading de relaciones (fetch bajo demanda)
- ✅ Consultas optimizadas con JPQL cuando es necesario
- ✅ Cache de primer nivel (EntityManager) automático

### 5. Cumplimiento de Requisitos
- ✅ **Lenguaje:** Java 21 (requisito cumplido)
- ✅ **Framework:** Spring Boot (requisito cumplido)
- ✅ **Tecnología:** Escritorio con JavaFX (requisito cumplido)
- ✅ **Base de Datos:** H2/MySQL con JPA/Hibernate (requisito cumplido)

---

## 🔍 Consultas SQL Útiles

### Ver estado actual de Flyway
```sql
SELECT * FROM flyway_schema_history;
```

### Ver órdenes cerradas con notificaciones
```sql
SELECT oi.numero_orden, oi.fecha_hora_cierre,
       COUNT(DISTINCT n.sistema_destino) AS sistemas,
       COUNT(n.id) AS destinatarios
FROM ordenes_inspeccion oi
LEFT JOIN notificaciones n ON n.orden_id = oi.id
WHERE oi.estado_oi_id = (SELECT id FROM estados_oi WHERE nombre = 'Cerrada')
GROUP BY oi.id;
```

### Ver notificaciones de una orden específica
```sql
SELECT sistema_destino, destinatario, estado, fecha_envio
FROM notificaciones
WHERE orden_id = 2
ORDER BY sistema_destino, destinatario;
```

### Ver empleados responsables de inspecciones con email
```sql
SELECT e.nombre, e.apellido, e.mail, r.nombre AS rol
FROM empleados e
JOIN roles r ON e.rol_id = r.id
WHERE r.nombre IN ('ResponsableDeInspecciones', 'ResponsableEnReparacion');
```

---

## 🚀 Inicialización de la Aplicación

### Primera Ejecución

**Comandos:**
```bash
# Compilar proyecto
mvn clean compile

# Ejecutar aplicación
mvn javafx:run
```

**¿Qué sucede internamente?**

1. **Spring Boot inicia:**
   - Crea `DataSource` (conexión a H2)
   - Inicializa `EntityManagerFactory` (Hibernate)
   - Escanea entidades (`@Entity`)

2. **Flyway ejecuta:**
   - Verifica tabla `flyway_schema_history`
   - Detecta que V1__init.sql no se aplicó
   - Ejecuta `V1__init.sql` (crea esquema + datos maestros)
   - Inserta registro en `flyway_schema_history`

3. **DataInitializer carga datos de prueba:**
   - Verifica `ordenRepo.count() == 0`
   - Carga 2 órdenes de inspección
   - Carga 4 empleados de prueba
   - Carga 2 estaciones con sismógrafos

4. **JavaFX muestra menú principal**

### Ejecuciones Posteriores

- Flyway NO reaplica V1 (ya existe en `flyway_schema_history`)
- DataInitializer NO recarga datos (ya existen órdenes)
- Aplicación arranca más rápido

---

## 📝 Configuración Completa

### application.properties (Desarrollo)
```properties
# Nombre de la aplicación
spring.application.name=PPAI Red Sismica

# H2 Database (file-based, persistent)
spring.datasource.url=jdbc:h2:file:./data/ppai_sismos;AUTO_SERVER=TRUE
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA / Hibernate
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.use_sql_comments=true

# Naming strategy: camelCase -> snake_case
spring.jpa.hibernate.naming.physical-strategy=org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy

# Logging
logging.level.root=INFO
logging.level.ppai.sismos=DEBUG
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
logging.level.org.springframework.data=DEBUG

# H2 Console (opcional para desarrollo)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
```

### pom.xml (Dependencias Clave)
```xml
<!-- Spring Boot Starter -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter</artifactId>
</dependency>

<!-- Spring Data JPA -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>

<!-- H2 Database -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <version>2.2.224</version>
    <scope>runtime</scope>
</dependency>

<!-- Flyway -->
<dependency>
    <groupId>org.flywaydb</groupId>
    <artifactId>flyway-core</artifactId>
</dependency>

<!-- Lombok -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <version>1.18.30</version>
    <scope>provided</scope>
</dependency>

<!-- JavaFX -->
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-controls</artifactId>
    <version>21.0.1</version>
    <classifier>win</classifier>
</dependency>
```

---

## ✅ Checklist de Validación

Para confirmar que el diseño de persistencia está correctamente implementado:

### ✅ Base de Datos
- [ ] Archivo `./data/ppai_sismos.mv.db` existe después del primer arranque
- [ ] Tabla `flyway_schema_history` contiene registro de V1__init.sql
- [ ] 12 tablas creadas (roles, empleados, ordenes_inspeccion, notificaciones, etc.)
- [ ] Datos maestros cargados (5 roles, 4 estados OI, 10 estados sismógrafo, 5 motivos)

### ✅ Entidades JPA
- [ ] Todas las entidades tienen `@Entity`, `@Table`, `@Id`, `@GeneratedValue`
- [ ] Relaciones bidireccionales configuradas correctamente
- [ ] Nombres de columnas en snake_case (naming strategy)

### ✅ Repositories
- [ ] 12 repositories extienden `JpaRepository<T, Long>`
- [ ] Métodos de consulta personalizados funcionan (findByEstadoOI_Nombre, etc.)
- [ ] NotificacionRepository tiene `findByOrden_Id(Long)`

### ✅ Transacciones
- [ ] Métodos de servicio anotados con `@Transactional`
- [ ] NotificacionListener usa `@TransactionalEventListener(AFTER_COMMIT)`
- [ ] NotificacionListener usa `@Transactional(propagation = REQUIRES_NEW)`

### ✅ Notificaciones
- [ ] Al cerrar orden, se crean filas en tabla `notificaciones`
- [ ] Una fila por cada email (no una fila con todos los emails)
- [ ] Una fila por cada monitor
- [ ] Columna `orden_id` apunta a la orden cerrada

### ✅ UI JavaFX
- [ ] Pantalla muestra "Se notificó a X sistema(s) (Y destinatario(s))"
- [ ] Popups individuales por cada email (InterfazEmail)
- [ ] Popups por cada monitor (InterfazMonitor)

---

## 📚 Referencias y Documentación

### Tecnologías Utilizadas
- **Spring Boot:** https://spring.io/projects/spring-boot
- **Spring Data JPA:** https://spring.io/projects/spring-data-jpa
- **Hibernate ORM:** https://hibernate.org/orm/
- **Flyway:** https://flywaydb.org/
- **JavaFX:** https://openjfx.io/
- **H2 Database:** https://www.h2database.com/
- **Lombok:** https://projectlombok.org/

### Documentos Relacionados del Proyecto
- `PATRON_OBSERVER.md` - Documentación del patrón Observer implementado
- `PROYECTO_COMPLETADO.md` - Guía completa de la migración C# → Java
- `DATOS_CARGADOS.md` - Detalle de datos de prueba en DataInitializer
- `README.md` - Documentación general del proyecto

---

## 👥 Autoría

**Proyecto:** PPAI - Red Sísmica (3ra Entrega)  
**Materia:** Diseño de Sistemas de Información (DSI)  
**Migración:** C# (.NET WinForms) → Java (Spring Boot + JavaFX)  
**Fecha:** Noviembre 2025

---

## 📊 Resumen Ejecutivo Final

### Cumplimiento de Requisitos (Punto 4: Diseño de Persistencia)

| Requisito | Implementación | Estado |
|-----------|----------------|--------|
| **Lenguaje de programación** | Java 21 | ✅ |
| **Framework de programación** | Spring Boot 3.3.5 + JavaFX 21 | ✅ |
| **Tecnología** | Escritorio (Desktop Application) | ✅ |
| **Base de datos** | H2 (desarrollo) / MySQL (producción) | ✅ |
| **Framework de persistencia** | Spring Data JPA + Hibernate 6.x | ✅ |

### Características Destacadas

1. ✅ **Arquitectura en capas:** Presentación, Lógica de negocio, Persistencia
2. ✅ **Patrón Repository:** Abstracción completa del acceso a datos
3. ✅ **Patrón Observer:** Notificaciones reactivas con persistencia
4. ✅ **Eventos transaccionales:** Notificaciones AFTER_COMMIT
5. ✅ **Migraciones versionadas:** Flyway para control de esquema
6. ✅ **Auditoría completa:** Tabla `notificaciones` registra todos los envíos
7. ✅ **Separación de datos:** Maestros en Flyway, prueba en DataInitializer
8. ✅ **Integridad transaccional:** Orden guardada antes de notificar

---

**Documento actualizado:** Noviembre 6, 2025  
**Versión:** 1.0  
**Estado:** ✅ Producción
