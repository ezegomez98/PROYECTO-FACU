# DISEÑO DE PERSISTENCIA - PPAI Red Sísmica

## 📋 Información General del Proyecto

### Lenguaje de Programación
**Java 21 (LTS - Long Term Support)**

- Versión: OpenJDK 21.0.8
- Características modernas de Java utilizadas:
  - Records (para DTOs)
  - Pattern Matching
  - Switch Expressions
  - Text Blocks (para queries SQL)

### Framework de Programación
**Spring Boot 3.3.5**

Conjunto de frameworks y herramientas utilizadas:

#### Spring Framework 6.1.14
- **Spring Core**: Contenedor IoC y Dependency Injection
- **Spring Data JPA**: Abstracción sobre JPA para acceso a datos
- **Spring Boot AutoConfiguration**: Configuración automática

#### Dependencias Principales
```xml
<dependencies>
    <!-- Spring Boot Starter -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter</artifactId>
        <version>3.3.5</version>
    </dependency>
    
    <!-- Spring Data JPA -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
        <version>3.3.5</version>
    </dependency>
    
    <!-- H2 Database -->
    <dependency>
        <groupId>com.h2database</groupId>
        <artifactId>h2</artifactId>
        <version>2.2.224</version>
        <scope>runtime</scope>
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
    </dependency>
</dependencies>
```

### Tecnología de Interfaz
**Aplicación de Escritorio con JavaFX 21.0.1**

- **Tipo**: Desktop Application (no web)
- **Framework UI**: JavaFX
- **Componentes utilizados**:
  - `javafx.application.Application`
  - `javafx.scene.Scene`
  - `javafx.scene.control.*` (Button, Label, TextField, TableView, CheckBox)
  - `javafx.scene.layout.*` (VBox, HBox, GridPane)

#### Patrón IHM Aplicado
**MVC (Model-View-Controller)**

```
┌─────────────────────────────────────────────────────────────┐
│                         USUARIO                              │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    VIEW (JavaFX)                             │
│              controllers/PantallaCierreOI.java               │
│  ┌────────────────────────────────────────────────────┐     │
│  │ - DataGrid de órdenes                              │     │
│  │ - TextBox observaciones                            │     │
│  │ - CheckBoxList motivos                             │     │
│  │ - Botones de acción                                │     │
│  └────────────────────────────────────────────────────┘     │
└────────────────────────┬────────────────────────────────────┘
                         │ Eventos UI
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                  CONTROLLER (Service)                        │
│              services/GestorCierreOI.java                    │
│  ┌────────────────────────────────────────────────────┐     │
│  │ - Lógica de negocio del caso de uso               │     │
│  │ - Validaciones                                      │     │
│  │ - Coordinación entre View y Model                  │     │
│  └────────────────────────────────────────────────────┘     │
└────────────────────────┬────────────────────────────────────┘
                         │ Consultas/Actualizaciones
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                   MODEL (Entities + Repositories)            │
│                    models/*.java                             │
│                    repository/*.java                         │
│  ┌────────────────────────────────────────────────────┐     │
│  │ Entidades JPA (@Entity)                            │     │
│  │ Spring Data Repositories                           │     │
│  └────────────────────────────────────────────────────┘     │
└────────────────────────┬────────────────────────────────────┘
                         │ JPA/Hibernate
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                    BASE DE DATOS H2                          │
│                   ./data/ppai_sismos.mv.db                   │
└─────────────────────────────────────────────────────────────┘
```

### Base de Datos

#### Sistema de Gestión de Base de Datos
**H2 Database Engine 2.2.224**

**Características:**
- **Tipo**: RDBMS (Relational Database Management System)
- **Modo de Ejecución**: Embedded + File-based
- **Persistencia**: Archivo `.mv.db` en disco
- **SQL Dialect**: Compatible con PostgreSQL/MySQL
- **Transacciones**: ACID compliant

**Configuración:**
```properties
# application.properties
spring.datasource.url=jdbc:h2:file:./data/ppai_sismos;AUTO_SERVER=TRUE
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# JPA/Hibernate
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

**Ubicación de Datos:**
- Archivo: `./data/ppai_sismos.mv.db`
- Directorio creado automáticamente si no existe
- Persistencia entre ejecuciones

**Modo AUTO_SERVER:**
- Permite acceso concurrente desde múltiples conexiones
- Un proceso puede ejecutar la aplicación mientras otro accede con H2 Console

#### Framework de Persistencia

**Hibernate 6.5.3.Final + Spring Data JPA**

**Stack de Persistencia:**
```
┌─────────────────────────────────────────────────┐
│        Spring Data JPA Repositories             │
│  (Interface-based, no implementation needed)    │
└────────────────┬────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────┐
│         JPA 3.0 (Jakarta Persistence)           │
│          (API estándar de persistencia)         │
└────────────────┬────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────┐
│            Hibernate 6.5.3 ORM                  │
│     (Implementación de JPA, mapeo O/R)          │
└────────────────┬────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────┐
│              JDBC Driver (H2)                   │
└────────────────┬────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────┐
│           H2 Database Engine                    │
└─────────────────────────────────────────────────┘
```

**Características de Hibernate Utilizadas:**

1. **ORM (Object-Relational Mapping)**
   - Mapeo automático de clases Java a tablas SQL
   - Conversión automática de tipos de datos
   - Manejo de relaciones (OneToMany, ManyToOne, etc.)

2. **Anotaciones JPA**
   ```java
   @Entity                    // Marca clase como entidad
   @Table(name = "tabla")     // Nombre de tabla personalizado
   @Id                        // Clave primaria
   @GeneratedValue           // Generación automática de IDs
   @Column                   // Configuración de columnas
   @ManyToOne / @OneToMany   // Relaciones
   @JoinColumn               // Foreign keys
   ```

3. **Estrategia de Nomenclatura**
   ```java
   @Configuration
   public class HibernateConfig {
       @Bean
       public PhysicalNamingStrategy physicalNamingStrategy() {
           return new CamelCaseToUnderscoresNamingStrategy();
       }
   }
   ```
   - `FechaHoraInicio` → `fecha_hora_inicio`
   - `IdentificadorSismografo` → `identificador_sismografo`

4. **DDL Auto Generation**
   - `spring.jpa.hibernate.ddl-auto=create-drop`
   - Crea esquema al inicio
   - Elimina al finalizar (para desarrollo)
   - Producción: `validate` o `update`

5. **Lazy Loading**
   ```java
   @ManyToOne(fetch = FetchType.LAZY)
   private EstacionSismologica estacionSismologica;
   ```
   - Carga bajo demanda para optimizar rendimiento
   - Evita N+1 queries con JOIN FETCH

**Spring Data JPA Repositories:**

```java
public interface OrdenDeInspeccionRepository 
    extends JpaRepository<OrdenDeInspeccion, Long> {
    
    // Queries derivadas del nombre del método
    List<OrdenDeInspeccion> findByEmpleado(Empleado empleado);
    
    // Queries JPQL personalizadas
    @Query("SELECT o FROM OrdenDeInspeccion o " +
           "WHERE o.empleado = :empleado " +
           "AND o.estadoOI.nombre = 'Realizada'")
    List<OrdenDeInspeccion> findOrdenesPendientes(
        @Param("empleado") Empleado empleado);
    
    // Query con JOIN FETCH
    @Query("SELECT DISTINCT o FROM OrdenDeInspeccion o " +
           "LEFT JOIN FETCH o.estacionSismologica " +
           "LEFT JOIN FETCH o.empleado")
    List<OrdenDeInspeccion> findAllWithRelations();
}
```

**Ventajas de Spring Data JPA:**
- No necesitas escribir implementaciones
- Queries automáticas por convención de nombres
- Soporte para paginación y sorting
- Integración con transacciones Spring

## 🗄️ Modelo de Datos Detallado

### Esquema de Base de Datos

#### Tabla: `roles`
```sql
CREATE TABLE roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL UNIQUE,
    descripcion_rol VARCHAR(255)
);
```

**Entidad Java:**
```java
@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rol {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String nombre;
    
    @Column(name = "descripcion_rol")
    private String descripcionRol;
}
```

#### Tabla: `empleados`
```sql
CREATE TABLE empleados (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL,
    apellido VARCHAR(255) NOT NULL,
    mail VARCHAR(255) UNIQUE,
    telefono VARCHAR(255),
    rol_id BIGINT,
    FOREIGN KEY (rol_id) REFERENCES roles(id)
);
```

**Entidad Java:**
```java
@Entity
@Table(name = "empleados")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Empleado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String nombre;
    
    @Column(nullable = false)
    private String apellido;
    
    @Column(unique = true)
    private String mail;
    
    private String telefono;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rol_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Rol rol;
}
```

#### Tabla: `usuarios`
```sql
CREATE TABLE usuarios (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre_usuario VARCHAR(255) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    empleado_id BIGINT,
    FOREIGN KEY (empleado_id) REFERENCES empleados(id)
);
```

#### Tabla: `sesiones`
```sql
CREATE TABLE sesiones (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    fecha_inicio TIMESTAMP NOT NULL,
    fecha_fin TIMESTAMP,
    usuario_id BIGINT,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);
```

#### Tabla: `estados_oi`
```sql
CREATE TABLE estados_oi (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL UNIQUE
);
```

**Valores:**
- "Realizada"
- "Cerrada"

#### Tabla: `estados_sismografo`
```sql
CREATE TABLE estados_sismografo (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL UNIQUE
);
```

**Valores:**
- "Operativo"
- "FueraDeServicio"

#### Tabla: `estaciones_sismologicas`
```sql
CREATE TABLE estaciones_sismologicas (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    codigo_estacion INTEGER UNIQUE,
    nombre VARCHAR(255) NOT NULL,
    latitud DOUBLE,
    longitud DOUBLE,
    nro_certificacion_adquisicion VARCHAR(255),
    documento_certificacion_adquirido VARCHAR(255)
);
```

#### Tabla: `ordenes_inspeccion`
```sql
CREATE TABLE ordenes_inspeccion (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    numero_orden INTEGER UNIQUE,
    fecha_hora_inicio TIMESTAMP,
    fecha_hora_finalizacion TIMESTAMP,
    fecha_hora_cierre TIMESTAMP,
    observacion_cierre VARCHAR(1000),
    empleado_id BIGINT,
    estado_oi_id BIGINT,
    estacion_sismologica_id BIGINT,
    FOREIGN KEY (empleado_id) REFERENCES empleados(id),
    FOREIGN KEY (estado_oi_id) REFERENCES estados_oi(id),
    FOREIGN KEY (estacion_sismologica_id) REFERENCES estaciones_sismologicas(id)
);
```

**Entidad Java:**
```java
@Entity
@Table(name = "ordenes_inspeccion")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenDeInspeccion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "numero_orden", unique = true)
    private Integer numeroOrden;
    
    @Column(name = "fecha_hora_inicio")
    private LocalDateTime fechaHoraInicio;
    
    @Column(name = "fecha_hora_finalizacion")
    private LocalDateTime fechaHoraFinalizacion;
    
    @Column(name = "fecha_hora_cierre")
    private LocalDateTime fechaHoraCierre;
    
    @Column(name = "observacion_cierre", length = 1000)
    private String observacionCierre;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empleado_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Empleado empleado;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estado_oi_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private EstadoOI estadoOI;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estacion_sismologica_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private EstacionSismologica estacionSismologica;
    
    // Métodos de negocio (migrados de C#)
    public boolean esDeEmpleado(Empleado emp) {
        return this.empleado != null && this.empleado.equals(emp);
    }
    
    public boolean verificarOIRealizada() {
        return this.estadoOI != null && 
               "Realizada".equals(this.estadoOI.getNombre());
    }
    
    public EstacionSismologica obtenerES() {
        return this.estacionSismologica;
    }
    
    public String getNombreES() {
        return this.estacionSismologica != null ? 
               this.estacionSismologica.getNombre() : "";
    }
    
    public LocalDateTime getFechaFinalizacion() {
        return this.fechaHoraFinalizacion;
    }
    
    public String getNombreEstadoOI() {
        return this.estadoOI != null ? this.estadoOI.getNombre() : "";
    }
    
    public void cerrarOI(EstadoOI estadoCerrada, 
                         LocalDateTime fechaCierre, 
                         String observacion) {
        this.estadoOI = estadoCerrada;
        this.fechaHoraCierre = fechaCierre;
        this.observacionCierre = observacion;
    }
}
```

#### Tabla: `sismografos`
```sql
CREATE TABLE sismografos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    identificador_sismografo INTEGER UNIQUE,
    nro_serie VARCHAR(255),
    fecha_adquisicion DATE,
    estacion_sismologica_id BIGINT,
    FOREIGN KEY (estacion_sismologica_id) REFERENCES estaciones_sismologicas(id)
);
```

#### Tabla: `motivos_tipo`
```sql
CREATE TABLE motivos_tipo (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    descripcion VARCHAR(255) NOT NULL
);
```

#### Tabla: `cambios_estado_sismografo`
```sql
CREATE TABLE cambios_estado_sismografo (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    fecha_hora_inicio TIMESTAMP NOT NULL,
    fecha_hora_fin TIMESTAMP,
    estado_sismografo_id BIGINT,
    responsable_id BIGINT,
    sismografo_id BIGINT,
    FOREIGN KEY (estado_sismografo_id) REFERENCES estados_sismografo(id),
    FOREIGN KEY (responsable_id) REFERENCES empleados(id),
    FOREIGN KEY (sismografo_id) REFERENCES sismografos(id)
);
```

**Entidad Java:**
```java
@Entity
@Table(name = "cambios_estado_sismografo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CambioEstadoSismografo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "fecha_hora_inicio", nullable = false)
    private LocalDateTime fechaHoraInicio;
    
    @Column(name = "fecha_hora_fin")
    private LocalDateTime fechaHoraFin;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estado_sismografo_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private EstadoSismografo estadoSismografo;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Empleado responsableInspeccion;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sismografo_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Sismografo sismografo;
    
    @OneToMany(
        mappedBy = "cambioEstadoSismografo", 
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<MotivoFueraServicio> motivosFueraDeServicio = new ArrayList<>();
}
```

#### Tabla: `motivos_fuera_servicio`
```sql
CREATE TABLE motivos_fuera_servicio (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    comentario VARCHAR(255),
    motivo_tipo_id BIGINT,
    cambio_estado_id BIGINT,
    FOREIGN KEY (motivo_tipo_id) REFERENCES motivos_tipo(id),
    FOREIGN KEY (cambio_estado_id) REFERENCES cambios_estado_sismografo(id)
);
```

### Diagrama Entidad-Relación

```
┌─────────────┐
│    Rol      │
│─────────────│
│ id (PK)     │
│ nombre      │
│ descripción │
└──────┬──────┘
       │
       │ 1
       │
       │ N
┌──────▼───────────┐         ┌──────────────────┐
│    Empleado      │────1────│    Usuario       │
│──────────────────│    N    │──────────────────│
│ id (PK)          │         │ id (PK)          │
│ nombre           │         │ nombreUsuario    │
│ apellido         │         │ contrasena       │
│ mail             │         │ empleado_id (FK) │
│ telefono         │         └────────┬─────────┘
│ rol_id (FK)      │                  │
└──────┬───────────┘                  │ 1
       │                              │
       │ 1                            │ N
       │                        ┌─────▼─────────┐
       │                        │    Sesion     │
       │                        │───────────────│
       │                        │ id (PK)       │
       │                        │ fechaInicio   │
       │                        │ fechaFin      │
       │                        │ usuario_id    │
       │                        └───────────────┘
       │
       │ N                      ┌─────────────────────┐
       ├────────────────────────│ OrdenDeInspeccion   │
       │                        │─────────────────────│
       │                        │ id (PK)             │
       │                        │ numeroOrden         │
       │                        │ fechaHoraInicio     │
       │                        │ fechaHoraFinaliz... │
       │                        │ fechaHoraCierre     │
       │                        │ observacionCierre   │
       │                        │ empleado_id (FK)    │
       │                        │ estadoOI_id (FK)    │
       │                        │ estacionSismolog... │
       │                        └──────┬──────┬───────┘
       │                               │      │
       │ N                             │ N    │ N
       │                     ┌─────────▼──┐   │
       └─────────────────────│  EstadoOI  │   │
                             │────────────│   │
                             │ id (PK)    │   │
                             │ nombre     │   │
                             └────────────┘   │
                                              │
                      ┌───────────────────────▼──────────┐
                      │    EstacionSismologica           │
                      │──────────────────────────────────│
                      │ id (PK)                          │
                      │ codigoEstacion                   │
                      │ nombre                           │
                      │ latitud                          │
                      │ longitud                         │
                      │ nroCertificacionAdquisicion      │
                      │ documentoCertificacionAdquirido  │
                      └────────────────┬─────────────────┘
                                       │
                                       │ 1
                                       │
                                       │ N
                              ┌────────▼────────┐
                              │   Sismografo    │
                              │─────────────────│
                              │ id (PK)         │
                              │ identificador   │
                              │ nroSerie        │
                              │ fechaAdquisic.. │
                              │ estacionSism... │
                              └────────┬────────┘
                                       │
                                       │ 1
                                       │
                                       │ N
                    ┌──────────────────▼────────────────────┐
                    │   CambioEstadoSismografo              │
                    │───────────────────────────────────────│
                    │ id (PK)                               │
                    │ fechaHoraInicio                       │
                    │ fechaHoraFin                          │
                    │ estadoSismografo_id (FK)              │
                    │ responsable_id (FK) → Empleado        │
                    │ sismografo_id (FK)                    │
                    └────────┬────────────┬─────────────────┘
                             │            │
                             │ N          │ 1
                 ┌───────────▼──┐  ┌──────▼──────────────┐
                 │  EstadoSismo │  │   MotivoTipo        │
                 │──────────────│  │─────────────────────│
                 │ id (PK)      │  │ id (PK)             │
                 │ nombre       │  │ descripcion         │
                 └──────────────┘  └──────┬──────────────┘
                                          │
                                          │ 1
                                          │
                                          │ N
                              ┌───────────▼─────────────┐
                              │ MotivoFueraServicio     │
                              │─────────────────────────│
                              │ id (PK)                 │
                              │ comentario              │
                              │ motivoTipo_id (FK)      │
                              │ cambioEstado_id (FK)    │
                              └─────────────────────────┘
```

### Índices y Constraints

**Claves Primarias:**
- Todas las tablas tienen `id BIGINT AUTO_INCREMENT PRIMARY KEY`

**Claves Únicas:**
- `roles.nombre`
- `empleados.mail`
- `usuarios.nombre_usuario`
- `estados_oi.nombre`
- `estados_sismografo.nombre`
- `estaciones_sismologicas.codigo_estacion`
- `ordenes_inspeccion.numero_orden`
- `sismografos.identificador_sismografo`

**Foreign Keys con Cascade:**
```java
@OneToMany(
    mappedBy = "cambioEstadoSismografo",
    cascade = CascadeType.ALL,    // Propaga operaciones
    orphanRemoval = true           // Elimina huérfanos
)
private List<MotivoFueraServicio> motivosFueraDeServicio;
```

## 🔄 Flujo de Datos: Cerrar Orden de Inspección

### 1. Inicio del Caso de Uso

**JavaFX → Service:**
```java
// PantallaCierreOI.java
@FXML
private void onCerrarOIClick() {
    gestorCierreOI.cerrarOI();
}
```

**Service → Repository:**
```java
// GestorCierreOI.java
public void cerrarOI() {
    // 1. Obtener sesión actual
    Sesion sesion = sesionRepository.findTopByFechaFinIsNullOrderByFechaInicioDesc()
        .orElseThrow(() -> new RuntimeException("No hay sesión activa"));
    
    // 2. Obtener empleado logueado
    Empleado empleado = sesion.getUsuario().getEmpleado();
    
    // 3. Buscar órdenes realizadas
    obtenerOrdenesRealizadasDeEmpleado(empleado);
    
    // 4. Mostrar en pantalla
    pantallaCierreOI.solicitarSeleccionOI(listaParaPantalla);
}
```

**Repository → Database:**
```sql
-- Hibernate genera automáticamente:
SELECT s.* FROM sesiones s
LEFT JOIN usuarios u ON s.usuario_id = u.id
LEFT JOIN empleados e ON u.empleado_id = e.id
WHERE s.fecha_fin IS NULL
ORDER BY s.fecha_inicio DESC
LIMIT 1;
```

### 2. Obtener Órdenes Realizadas

**Service:**
```java
public void obtenerOrdenesRealizadasDeEmpleado(Empleado empleado) {
    ordenesRealizadasConSismografoYEstacion = new ArrayList<>();
    listaParaPantalla = new ArrayList<>();
    
    // Cargar todas las órdenes
    List<OrdenDeInspeccion> todasLasOrdenes = 
        ordenDeInspeccionRepository.findAll();
    
    // Cargar todos los sismógrafos
    List<Sismografo> sismografos = sismografoRepository.findAll();
    
    for (OrdenDeInspeccion oi : todasLasOrdenes) {
        // Verificar que sea del empleado y esté realizada
        if (oi.esDeEmpleado(empleado) && oi.verificarOIRealizada()) {
            EstacionSismologica es = oi.obtenerES();
            String nombreES = oi.getNombreES();
            int nroOrden = oi.getNumeroOrden();
            LocalDateTime fechaFin = oi.getFechaFinalizacion();
            
            // Buscar sismógrafo de la estación
            for (Sismografo sismoargrafo : sismografos) {
                if (sismografo.esTuES(es)) {
                    int idSismografo = sismografo.getIdentificador();
                    
                    ordenesRealizadasConSismografoYEstacion.add(
                        new OrdenConDatos(oi, sismografo, nombreES)
                    );
                    
                    listaParaPantalla.add(
                        new DatosOrdenParaPantalla(
                            nroOrden, fechaFin, nombreES, idSismografo
                        )
                    );
                }
            }
        }
    }
    
    ordenarListaOIPorFechaFinalizacion();
}
```

### 3. Confirmación y Persistencia

**Service → Repository (Actualización):**
```java
public void tomarConfirmacion() {
    if (validarDatosMinimos()) {
        // 1. Buscar estado "Cerrada"
        EstadoOI estadoCerrada = estadoOIRepository
            .findByNombre("Cerrada")
            .orElseThrow();
        
        // 2. Fecha actual
        LocalDateTime fechaActual = LocalDateTime.now();
        
        // 3. Actualizar orden
        OrdenDeInspeccion orden = ordenSeleccionada.getOrden();
        orden.cerrarOI(estadoCerrada, fechaActual, observacionIngresada);
        ordenDeInspeccionRepository.save(orden);  // Persist
        
        // 4. Buscar estado sismógrafo "FueraDeServicio"
        EstadoSismografo estadoFS = estadoSismografoRepository
            .findByNombre("FueraDeServicio")
            .orElseThrow();
        
        // 5. Actualizar sismógrafo
        Sismografo sismografo = ordenSeleccionada.getSismografo();
        sismografo.ponerSismografoFueraServicio(
            estadoFS,
            fechaActual,
            motivosSeleccionadosConComentarios,
            empleadoLogueado
        );
        sismografoRepository.save(sismografo);  // Persist con cascade
        
        pantallaCierreOI.mostrarExito();
    }
}
```

**SQL Generado por Hibernate:**
```sql
-- 1. Actualizar orden de inspección
UPDATE ordenes_inspeccion
SET estado_oi_id = ?,
    fecha_hora_cierre = ?,
    observacion_cierre = ?
WHERE id = ?;

-- 2. Insertar cambio de estado sismógrafo
INSERT INTO cambios_estado_sismografo 
    (fecha_hora_inicio, estado_sismografo_id, responsable_id, sismografo_id)
VALUES (?, ?, ?, ?);

-- 3. Insertar motivos (con cascade)
INSERT INTO motivos_fuera_servicio 
    (comentario, motivo_tipo_id, cambio_estado_id)
VALUES (?, ?, ?);
-- Se repite para cada motivo

-- 4. Commit de transacción
COMMIT;
```

## 📊 Patrones y Buenas Prácticas

### 1. Repository Pattern
```java
@Repository
public interface EmpleadoRepository 
    extends JpaRepository<Empleado, Long> {
    
    Optional<Empleado> findByMail(String mail);
}
```

**Ventajas:**
- Abstracción sobre persistencia
- Queries automáticas
- Transacciones gestionadas por Spring

### 2. Dependency Injection
```java
@Service
@RequiredArgsConstructor  // Lombok genera constructor
public class GestorCierreOI {
    
    // Final = inmutable, inyectado por constructor
    private final OrdenDeInspeccionRepository ordenRepository;
    private final SismografoRepository sismografoRepository;
    private final EstadoOIRepository estadoOIRepository;
    // ... más repositorios
}
```

### 3. Lombok para Reducir Boilerplate
```java
@Data                    // Getters, setters, equals, hashCode, toString
@NoArgsConstructor       // Constructor sin argumentos (JPA lo necesita)
@AllArgsConstructor      // Constructor con todos los argumentos
@Builder                 // Patrón Builder
public class Empleado {
    // Solo campos, sin métodos
}

// Uso:
Empleado emp = Empleado.builder()
    .nombre("Juan")
    .apellido("Pérez")
    .mail("juan@example.com")
    .build();
```

### 4. Evitar N+1 Queries con JOIN FETCH
```java
@Query("SELECT DISTINCT o FROM OrdenDeInspeccion o " +
       "LEFT JOIN FETCH o.empleado e " +
       "LEFT JOIN FETCH e.rol " +
       "LEFT JOIN FETCH o.estadoOI " +
       "LEFT JOIN FETCH o.estacionSismologica")
List<OrdenDeInspeccion> findAllWithRelations();
```

### 5. Manejo de Transacciones
```java
@Service
@Transactional  // Todas las operaciones en una transacción
public class GestorCierreOI {
    
    @Transactional(readOnly = true)  // Optimización para consultas
    public List<OrdenDeInspeccion> getOrdenes() {
        return ordenRepository.findAll();
    }
    
    @Transactional  // Escritura
    public void cerrarOrden(Long id) {
        // Atomicidad garantizada
        // Rollback automático en caso de excepción
    }
}
```

## 🚀 Inicialización de Datos

**DataInitializer.java:**
```java
@Component
@RequiredArgsConstructor
public class DataInitializer {
    
    private final RolRepository rolRepository;
    private final EmpleadoRepository empleadoRepository;
    // ... más repositorios
    
    @PostConstruct  // Se ejecuta después de la inyección
    @Transactional
    public void init() {
        if (rolRepository.count() == 0) {
            cargarDatosIniciales();
        }
    }
    
    private void cargarDatosIniciales() {
        // 1. Roles
        Rol inspector = rolRepository.save(Rol.builder()
            .nombre("Inspector")
            .descripcionRol("Realiza inspecciones")
            .build());
        
        // 2. Empleados
        Empleado emp1 = empleadoRepository.save(Empleado.builder()
            .nombre("Germán")
            .apellido("Vélez")
            .mail("german.velez@sismos.gov")
            .rol(inspector)
            .build());
        
        // 3. Usuarios
        usuarioRepository.save(Usuario.builder()
            .nombreUsuario("gvelez")
            .contrasena("password123")
            .empleado(emp1)
            .build());
        
        // 4. Estados, estaciones, sismógrafos, etc.
        // ...
    }
}
```

## 📝 Conclusión

Este diseño de persistencia combina:
- **Tecnología moderna**: Java 21, Spring Boot 3.3.5, JavaFX 21
- **Buenas prácticas**: Repository Pattern, DI, transacciones
- **Productividad**: Lombok, Spring Data JPA (queries automáticas)
- **Mantenibilidad**: Código limpio, separación de capas
- **Respeto al original**: Nombres en español, lógica idéntica al C#

La migración preserva completamente la funcionalidad del sistema original en C# mientras aprovecha las ventajas del ecosistema Spring y las características modernas de Java.
