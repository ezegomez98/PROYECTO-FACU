# PPAI Red Sísmica - Migración a Spring Boot

## 📋 Descripción del Proyecto

Migración del sistema de gestión de órdenes de inspección de estaciones sismológicas desde C# .NET Framework a Java con Spring Boot.

## 🛠️ Tecnologías Utilizadas

### Lenguaje de Programación
- **Java 21** (LTS)

### Framework de Programación
- **Spring Boot 3.3.5**
  - Spring Data JPA (Persistencia)
  - Spring Boot Starter (Configuración automática)
  - Hibernate 6.5.3 (ORM)

### Tecnología de Interfaz
- **JavaFX 21.0.1** (Aplicación de escritorio)

### Base de Datos y Framework de Persistencia
- **Base de Datos**: H2 Database 2.2.224 (modo archivo)
  - Ubicación: `./data/ppai_sismos.mv.db`
  - Modo: AUTO_SERVER (permite acceso concurrente)
  - Persistente (no in-memory)

- **Framework de Persistencia**: 
  - **Hibernate 6.5.3** (JPA 3.0)
  - **Spring Data JPA**
  - Estrategia de nomenclatura: CamelCase → snake_case

### Herramientas de Desarrollo
- **Lombok 1.18.30**: Reducción de código boilerplate
  - `@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`
  - `@Entity`, `@Table`, `@Column`
- **Maven 3.9+**: Gestión de dependencias y construcción

## 📁 Estructura del Proyecto

```
PPAISismosSpringBoot/
├── pom.xml                           # Configuración Maven
├── README.md                         # Este archivo
├── DISEÑO_PERSISTENCIA.md           # Documentación técnica detallada
└── src/
    └── main/
        ├── java/
        │   └── ppai/
        │       └── sismos/
        │           ├── PPAISismosApplication.java       # Clase principal Spring Boot
        │           ├── models/                          # Entidades JPA (migradas de C#)
        │           │   ├── Rol.java
        │           │   ├── Empleado.java
        │           │   ├── Usuario.java
        │           │   ├── Sesion.java
        │           │   ├── EstadoOI.java
        │           │   ├── EstadoSismografo.java
        │           │   ├── MotivoTipo.java
        │           │   ├── EstacionSismologica.java
        │           │   ├── MotivoFueraServicio.java
        │           │   ├── CambioEstadoSismografo.java
        │           │   ├── Sismografo.java
        │           │   ├── OrdenDeInspeccion.java
        │           │   └── MotivoComentario.java        # DTO auxiliar
        │           ├── repository/                       # Repositorios Spring Data JPA
        │           │   ├── RolRepository.java
        │           │   ├── EmpleadoRepository.java
        │           │   ├── UsuarioRepository.java
        │           │   ├── SesionRepository.java
        │           │   ├── EstadoOIRepository.java
        │           │   ├── EstadoSismografoRepository.java
        │           │   ├── MotivoTipoRepository.java
        │           │   ├── EstacionSismologicaRepository.java
        │           │   ├── MotivoFueraServicioRepository.java
        │           │   ├── CambioEstadoSismografoRepository.java
        │           │   ├── SismografoRepository.java
        │           │   └── OrdenDeInspeccionRepository.java
        │           ├── services/                         # Lógica de negocio
        │           │   ├── GestorCierreOI.java          # Gestor principal (migrado de C#)
        │           │   └── MotivoYComentario.java       # Clase auxiliar para UI
        │           ├── controllers/                      # Controladores JavaFX
        │           │   ├── PantallaCierreOI.java        # Interfaz gráfica (migrada de C#)
        │           │   └── IPantallaCierreOI.java       # Interfaz
        │           └── config/                           # Configuración Spring
        │               └── DataInitializer.java          # Inicialización de datos
        └── resources/
            └── application.properties                    # Configuración de la aplicación
```

## 🎯 Caso de Uso: Cerrar Orden de Inspección (OI)

### Descripción
Permite al empleado responsable cerrar una orden de inspección realizada, registrando observaciones y motivos por los cuales un sismógrafo queda fuera de servicio.

### Flujo Principal
1. El empleado inicia sesión en el sistema
2. El sistema muestra las órdenes de inspección realizadas por el empleado
3. El empleado selecciona una orden
4. El sistema solicita observaciones
5. El empleado ingresa observaciones
6. El sistema muestra los tipos de motivos disponibles
7. El empleado selecciona motivos y agrega comentarios
8. El sistema solicita confirmación
9. El empleado confirma el cierre
10. El sistema:
    - Actualiza el estado de la OI a "Cerrada"
    - Registra la fecha/hora de cierre
    - Guarda las observaciones
    - Cambia el estado del sismógrafo a "Fuera de Servicio"
    - Registra los motivos y comentarios

### Patrón de Diseño Aplicado
- **MVC (Model-View-Controller)** adaptado a Spring Boot:
  - **Model**: Entidades JPA en `models/`
  - **View**: JavaFX en `controllers/PantallaCierreOI.java`
  - **Controller**: Lógica de negocio en `services/GestorCierreOI.java`
- **Repository Pattern**: Spring Data JPA para persistencia
- **Dependency Injection**: Inyección de dependencias con Spring

## 🚀 Ejecución del Proyecto

### Requisitos Previos
- Java 21 o superior
- Maven 3.9+

### Compilar el Proyecto
```bash
mvn clean compile
```

### Ejecutar la Aplicación
```bash
mvn javafx:run
```

### Ejecutar como JAR
```bash
mvn clean package
java -jar target/ppai-sismos-springboot-1.0.0.jar
```

## 📊 Modelo de Datos

### Entidades Principales
1. **Rol**: Roles de empleados
2. **Empleado**: Datos de empleados (inspector, supervisor)
3. **Usuario**: Credenciales de acceso
4. **Sesion**: Sesiones activas de usuarios
5. **OrdenDeInspeccion**: Órdenes de inspección de estaciones
6. **EstacionSismologica**: Estaciones sismológicas
7. **Sismografo**: Sismógrafos instalados en estaciones
8. **CambioEstadoSismografo**: Historial de cambios de estado
9. **MotivoFueraServicio**: Motivos de falla de sismógrafos
10. **MotivoTipo**: Catálogo de tipos de motivos
11. **EstadoOI**: Estados de órdenes (Realizada, Cerrada)
12. **EstadoSismografo**: Estados de sismógrafos (Operativo, FueraDeServicio)

### Relaciones
- Empleado → Rol (ManyToOne)
- Usuario → Empleado (ManyToOne)
- Sesion → Usuario (ManyToOne)
- OrdenDeInspeccion → Empleado, EstacionSismologica, EstadoOI (ManyToOne)
- Sismografo → EstacionSismologica (ManyToOne)
- CambioEstadoSismografo → Sismografo, EstadoSismografo, Empleado (ManyToOne)
- MotivoFueraServicio → CambioEstadoSismografo, MotivoTipo (ManyToOne)

## 📝 Respeto a Nombres Originales del C#

✅ **Todos los nombres de clases, atributos y métodos fueron migrados manteniendo:**
- Nombres en español
- Convenciones de nomenclatura originales
- Lógica de negocio idéntica
- Estructura de datos equivalente

### Ejemplos de Migración

| C# Original | Java Migrado |
|------------|--------------|
| `List<OrdenDeInspeccion>` | `List<OrdenDeInspeccion>` |
| `obtenerOrdenesRealizadasDeEmpleado()` | `obtenerOrdenesRealizadasDeEmpleado()` |
| `ponerSismografoFueraServicio()` | `ponerSismografoFueraServicio()` |
| `FechaHoraFinalizacion` | `fechaHoraFinalizacion` |
| `EstacionSismologica` | `EstacionSismologica` |

## 🔍 Diferencias Técnicas C# vs Java

### Persistencia
- **C#**: `Data.cs` con carga manual de datos
- **Java**: Spring Data JPA con `@Entity` y repositorios

### Inyección de Dependencias
- **C#**: Constructor manual `new GestorCierreOI(pantalla)`
- **Java**: `@Autowired` / `@RequiredArgsConstructor` de Spring

### Tuplas
- **C#**: `(OrdenDeInspeccion, Sismografo, string)`
- **Java**: Clases internas `OrdenConDatos`, `DatosOrdenParaPantalla`

### UI
- **C#**: Windows Forms
- **Java**: JavaFX 21

## 📌 Notas Importantes

1. **Base de Datos Persistente**: Los datos se guardan en `./data/ppai_sismos.mv.db`
2. **Inicialización Automática**: `DataInitializer` carga datos de prueba al inicio
3. **Lombok**: Reduce código boilerplate significativamente
4. **Spring Boot**: Simplifica configuración y despliegue
5. **H2 Console**: Disponible en `http://localhost:8080/h2-console` (si se habilita)

## 👥 Autor

Migración realizada para el curso de Diseño de Sistemas de Información (DSI)
- **Proyecto Original**: C# .NET Framework con Windows Forms
- **Migración a**: Java 21 + Spring Boot 3.3.5 + JavaFX 21

## 📄 Licencia

Proyecto educativo - Universidad [Nombre]
