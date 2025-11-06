# 🚀 Instrucciones de Ejecución - PPAI Red Sísmica Spring Boot

## ✅ Estado del Proyecto

El proyecto ha sido **compilado exitosamente** con Maven. Todos los componentes están implementados:

- ✅ **12 Entidades JPA** (models/)
- ✅ **12 Repositorios Spring Data** (repository/)
- ✅ **Servicio GestorCierreOI** (services/)
- ✅ **DataInitializer** para datos de prueba
- ✅ **Aplicación principal** con integración Spring Boot + JavaFX

## 📋 Requisitos Previos

### Software Necesario

- **Java 21 LTS** (OpenJDK 21.0.8 o superior)
- **Maven 3.9+** (viene con el wrapper incluido)
- **IDE recomendado**: IntelliJ IDEA o VS Code con Extension Pack for Java

### Verificar Instalación

```powershell
# Verificar Java
java -version
# Salida esperada: openjdk version "21.0.8" o superior

# Verificar Maven
mvn -version
# Salida esperada: Apache Maven 3.9.x o superior
```

## 🏗️ Compilación del Proyecto

Desde el directorio raíz del proyecto (`PPAISismosSpringBoot/`):

```powershell
# Limpiar y compilar
mvn clean compile

# Compilar y ejecutar tests (cuando se implementen)
mvn clean test

# Generar JAR ejecutable
mvn clean package
```

### Salida Esperada

```
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time: XX.XXX s
[INFO] Compiling 29 source files
```

## ▶️ Ejecución de la Aplicación

### Opción 1: Con Maven (Recomendado para desarrollo)

```powershell
# Ejecutar aplicación con JavaFX
mvn javafx:run
```

### Opción 2: Ejecutar JAR compilado

```powershell
# Primero generar el JAR
mvn clean package

# Luego ejecutar
java -jar target/ppai-sismos-springboot-1.0.0.jar
```

### Opción 3: Desde IDE

1. Abrir el proyecto en IntelliJ IDEA o VS Code
2. Ejecutar la clase principal: `ppai.sismos.PPAISismosApplication`
3. La aplicación iniciará el contexto Spring Boot y la ventana JavaFX

## 🗄️ Base de Datos H2

### Ubicación

- **Archivo**: `./data/ppai_sismos.mv.db`
- **Tipo**: H2 Database (archivo persistente)
- **Modo**: `create-drop` (se recrea al iniciar)

### Datos de Prueba Cargados

El `DataInitializer` crea automáticamente:

- **Usuarios**: `jperez` / `password123`
- **Empleados**: Juan Pérez (ResponsableEnReparacion)
- **Órdenes realizadas**: 3 órdenes listas para cerrar
- **Estaciones**: 2 estaciones sismológicas
- **Sismógrafos**: 3 sismógrafos operativos
- **Catálogos**: Roles, Estados, Tipos de Motivo

### Consultar Base de Datos (Opcional)

Para habilitar la consola H2 (útil para desarrollo):

1. Editar `application.properties`:
```properties
spring.h2.console.enabled=true
```

2. Reiniciar aplicación y acceder a: `http://localhost:8080/h2-console`
   - **JDBC URL**: `jdbc:h2:file:./data/ppai_sismos`
   - **Usuario**: `sa`
   - **Contraseña**: (vacío)

## 🧪 Caso de Uso Implementado

### Cerrar Orden de Inspección

El caso de uso está completamente implementado en la capa de servicios:

1. **Obtener empleado logueado** (desde sesión activa)
2. **Listar órdenes realizadas** del empleado con sus sismógrafos
3. **Seleccionar orden** a cerrar
4. **Ingresar observación** de cierre
5. **Seleccionar motivos** con comentarios
6. **Confirmar cierre**:
   - Actualiza orden con estado "Cerrada"
   - Pone sismógrafo "FueraDeServicio"
   - Registra cambio de estado con motivos

### Invocar desde Código

```java
@Autowired
private GestorCierreOI gestor;

// 1. Iniciar caso de uso
List<DatosOrdenParaPantalla> ordenes = gestor.cerrarOI();

// 2. Seleccionar orden
gestor.tomarOrdenSeleccionada(0, ordenes);

// 3. Ingresar observación
gestor.tomarObservacion("Sismógrafo con falla eléctrica detectada");

// 4. Obtener tipos de motivo
List<String> motivos = gestor.buscarTipoMotivo();

// 5. Seleccionar motivos
List<MotivoYComentario> motivosSeleccionados = List.of(
    new MotivoYComentario(0, "Cable de alimentación dañado")
);
gestor.tomarMotivosYComentarios(motivosSeleccionados);

// 6. Confirmar
boolean exito = gestor.tomarConfirmacion();
```

## 📐 Arquitectura del Proyecto

```
PPAISismosSpringBoot/
├── src/main/java/ppai/sismos/
│   ├── models/                 # 12 Entidades JPA
│   │   ├── Rol.java
│   │   ├── Empleado.java
│   │   ├── Usuario.java
│   │   ├── Sesion.java
│   │   ├── EstadoOI.java
│   │   ├── EstadoSismografo.java
│   │   ├── MotivoTipo.java
│   │   ├── EstacionSismologica.java
│   │   ├── MotivoFueraServicio.java
│   │   ├── CambioEstadoSismografo.java
│   │   ├── Sismografo.java
│   │   └── OrdenDeInspeccion.java
│   │
│   ├── repository/             # 12 Repositorios Spring Data
│   │   ├── RolRepository.java
│   │   ├── EmpleadoRepository.java
│   │   ├── UsuarioRepository.java
│   │   ├── SesionRepository.java
│   │   ├── EstadoOIRepository.java
│   │   ├── EstadoSismografoRepository.java
│   │   ├── MotivoTipoRepository.java
│   │   ├── EstacionSismologicaRepository.java
│   │   ├── MotivoFueraServicioRepository.java
│   │   ├── CambioEstadoSismografoRepository.java
│   │   ├── SismografoRepository.java
│   │   └── OrdenDeInspeccionRepository.java
│   │
│   ├── services/               # Lógica de negocio
│   │   ├── GestorCierreOI.java
│   │   ├── MotivoYComentario.java
│   │   └── DatosOrdenParaPantalla.java
│   │
│   ├── config/                 # Configuración
│   │   └── DataInitializer.java
│   │
│   └── PPAISismosApplication.java  # Clase principal
│
├── src/main/resources/
│   └── application.properties  # Configuración Spring Boot
│
├── pom.xml                     # Dependencias Maven
├── README.md                   # Documentación principal
├── DISEÑO_PERSISTENCIA.md      # Respuestas enunciado
└── INSTRUCCIONES.md            # Este archivo
```

## 🔍 Verificación de Logs

Al iniciar la aplicación, verás logs como:

```
===========================================
PPAI Red Sísmica - Aplicación iniciada
===========================================
Spring Boot Context: ...
Beans disponibles: XXX
===========================================

Inicializando base de datos con datos de prueba...
✓ Roles creados
✓ Empleados creados
✓ Usuarios creados
✓ Sesión activa creada
...
✓✓✓ Base de datos inicializada exitosamente
===========================================
Datos de prueba:
  - Usuario: jperez / password123
  - Empleado: Juan Pérez (ResponsableEnReparacion)
  - Órdenes realizadas: 3 (listas para cerrar)
  - Estaciones: 2
  - Sismógrafos: 3
===========================================
```

## 🐛 Solución de Problemas

### Error: "Java version incompatible"

```powershell
# Verificar que Java 21 esté instalado
java -version

# Si no está, descargar desde:
# https://adoptium.net/temurin/releases/?version=21
```

### Error: "JAVA_HOME not set"

```powershell
# Windows PowerShell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
```

### Error: "Port 8080 already in use"

Cambiar puerto en `application.properties`:

```properties
server.port=8081
```

### Error de compilación Lombok

Maven debería procesar Lombok automáticamente. Si hay problemas:

```powershell
# Limpiar y recompilar
mvn clean compile -U
```

## 📚 Documentación Adicional

- **README.md**: Visión general del proyecto, tecnologías, estructura
- **DISEÑO_PERSISTENCIA.md**: Respuestas completas al enunciado (lenguaje, framework, tecnología, BD, persistencia)
- **Diagramas**: En carpeta `PPAISismos/PPAISismos/Diagramas/`

## 🎯 Próximos Pasos

### Implementación Interfaz JavaFX

Para completar la UI desktop:

1. Crear `PantallaCierreOI.java` en `controllers/`
2. Crear archivo FXML en `src/main/resources/fxml/`
3. Integrar con `GestorCierreOI` vía inyección de dependencias
4. Implementar TableView, TextField, CheckBox para motivos, Buttons

### Tests Unitarios

```java
@SpringBootTest
class GestorCierreOITest {
    @Autowired
    private GestorCierreOI gestor;
    
    @Test
    void testCerrarOI() {
        // Implementar tests
    }
}
```

## 📝 Notas Importantes

- ✅ **Todos los nombres en español** preservados del proyecto C# original
- ✅ **Lombok** reduce boilerplate (getters/setters/constructores)
- ✅ **JPA/Hibernate** maneja persistencia automáticamente
- ✅ **Spring Data JPA** elimina necesidad de SQL manual
- ✅ **Transacciones** gestionadas con `@Transactional`
- ✅ **Logs** con SLF4J para debugging

## 📞 Soporte

Para problemas o dudas:

1. Revisar logs en consola
2. Verificar archivo de BD: `./data/ppai_sismos.mv.db`
3. Consultar documentación en README.md y DISEÑO_PERSISTENCIA.md

---

**Última actualización**: 2025-11-02  
**Versión**: 1.0.0  
**Estado**: ✅ Proyecto compilado y listo para ejecución
