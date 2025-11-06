# Datos Cargados - Proyecto Original C#

## ✅ Estado: COMPLETADO

Se han migrado exitosamente **TODOS** los datos del proyecto original C# (`PPAISismos/PPAISismos/Data/Data.cs`) al proyecto Spring Boot.

## Datos Inicializados

### 👤 Usuarios (4)
- **germanvelez** / 0001 → Germán Vélez (ResponsableDeInspecciones)
- **marcelacattaneo** / 0002 → Marcela Cattaneo (ResponsableDeInspecciones)
- **salvadorbarbera** / 0003 → Salvador Barbera (AnalistaSupervisor)
- **federicomizzau** / 0004 → Federico Mizzau (EncargadoDeInstalaciones)

### 👨‍💼 Empleados (4)
1. **Germán Vélez** - mail@gmail.com - 3891234 - ResponsableDeInspecciones
2. **Marcela Cattaneo** - mail@gmail.com - 3891234 - ResponsableDeInspecciones
3. **Salvador Barbera** - mail@gmail.com - 3891234 - AnalistaSupervisor
4. **Federico Mizzau** - mail@gmail.com - 3891234 - EncargadoDeInstalaciones

### 🔐 Sesión Activa
- Usuario logueado: **Germán Vélez** (germanvelez)
- Fecha inicio: *Actual*
- Fecha fin: `null` (sesión activa)

### 🏢 Roles (4)
1. ResponsableDeInspecciones
2. AnalistaEnSismos
3. AnalistaSupervisor
4. EncargadoDeInstalaciones

### 📊 Estados OI (4)
1. Realizada
2. Cerrada
3. PendienteDeRealizacion
4. ParcialmenteRealizada

### 🔧 Estados Sismógrafo (10)
1. EnEsperaDeCertificacion
2. EnInstalacion
3. EnLinea
4. DeBaja
5. Disponible
6. FueraDeServicio
7. HabilitadoASerIncluido
8. IncluidoEnPlanDeConstruccion
9. InhabilitadoPorInspeccion
10. Reclamado

### ⚠️ Motivos Tipo (5)
1. Averia por vibracion
2. Desgaste de componente
3. Fallo en el sistema de registro
4. Vandalismo
5. Fallo en la fuente de alimentacion

### 📍 Estaciones Sismológicas (3)
| ID | Nombre | Código | Coordenadas | Certificación |
|----|--------|--------|-------------|---------------|
| 1 | Estacion1 | 1 | (1.0, 1.0) | "true" |
| 2 | Estacion2 | 2 | (2.0, 2.0) | "true" |
| 3 | Estacion3 | 3 | (3.0, 3.0) | "true" |

### 📟 Sismógrafos (3)
| ID | Nro. Serie | Fecha Adquisición | Estación |
|----|-----------|-------------------|----------|
| 1 | 1001 | 2022-04-05 | Estacion1 |
| 2 | 1002 | 2022-04-05 | Estacion2 |
| 3 | 1003 | 2022-04-05 | Estacion3 |

### 🔄 Cambios de Estado Sismógrafo (9)
**Cada sismógrafo tiene 3 cambios de estado:**

#### Sismógrafo 1:
1. EnInstalacion: 2025-03-05 → 2025-04-05
2. EnLinea: 2025-04-05 → 2025-05-05
3. InhabilitadoPorInspeccion: 2025-05-05 → *null* (actual)

#### Sismógrafo 2:
1. EnInstalacion: 2025-03-05 → 2025-04-05
2. EnLinea: 2025-04-05 → 2025-05-05
3. InhabilitadoPorInspeccion: 2025-05-05 → *null* (actual)

#### Sismógrafo 3:
1. EnInstalacion: 2025-03-05 → 2025-04-05
2. EnLinea: 2025-04-05 → 2025-05-05
3. InhabilitadoPorInspeccion: 2025-05-05 → *null* (actual)

### 📋 Órdenes de Inspección (10)

#### Órdenes **REALIZADAS** (6) - Listas para cerrar:
| # | Empleado | Estación | Inicio | Fin | Estado |
|---|----------|----------|--------|-----|--------|
| 1 | Germán Vélez | Estacion1 | 2025-04-05 | 2025-05-05 | Realizada |
| 2 | Germán Vélez | Estacion2 | 2025-04-05 | 2025-06-06 | Realizada |
| 3 | Marcela Cattaneo | Estacion1 | 2025-04-05 | 2025-05-05 | Realizada |
| 4 | Marcela Cattaneo | Estacion1 | 2025-04-05 | 2025-05-05 | Realizada |
| 9 | Germán Vélez | Estacion1 | 2025-04-05 | 2025-03-05 | Realizada |
| 10 | Germán Vélez | Estacion3 | 2025-04-05 | 2025-09-05 | Realizada |

#### Órdenes **CERRADAS** (4) - Ya procesadas:
| # | Empleado | Estación | Inicio | Fin | Observación | Estado |
|---|----------|----------|--------|-----|-------------|--------|
| 5 | Germán Vélez | Estacion1 | 2025-04-05 | 2025-07-07 | Observacion1 | Cerrada |
| 6 | Germán Vélez | Estacion2 | 2025-04-05 | 2025-08-08 | Observacion2 | Cerrada |
| 7 | Marcela Cattaneo | Estacion1 | 2025-04-05 | 2025-07-07 | Observacion3 | Cerrada |
| 8 | Marcela Cattaneo | Estacion1 | 2025-04-05 | 2025-07-07 | Observacion4 | Cerrada |

## 🎯 Caso de Uso: Cerrar Orden de Inspección

### Resultado de la Ejecución:
```
Empleado logueado: Germán Vélez

Órdenes encontradas: 4
  - Orden #10 | Estación: Estacion3 | Sismógrafo: 3 | Fecha: 2025-09-05T00:00
  - Orden #2 | Estación: Estacion2 | Sismógrafo: 2 | Fecha: 2025-06-06T00:00
  - Orden #1 | Estación: Estacion1 | Sismógrafo: 1 | Fecha: 2025-05-05T00:00
  - Orden #9 | Estación: Estacion1 | Sismógrafo: 1 | Fecha: 2025-03-05T00:00

Motivos disponibles: 
  - Averia por vibracion
  - Desgaste de componente
  - Fallo en el sistema de registro
  - Vandalismo
  - Fallo en la fuente de alimentacion
```

## ✅ Validación

Todos los datos del archivo original `Data.cs` han sido migrados correctamente:
- ✅ Nombres exactos respetados (Germán, Marcela, Salvador, Federico)
- ✅ Contraseñas originales (0001, 0002, 0003, 0004)
- ✅ Fechas originales preservadas
- ✅ Relaciones entre entidades mantenidas
- ✅ Estados y motivos con nombres idénticos
- ✅ Estructura de órdenes replicada fielmente

## 🚀 Ejecución

Para ver los datos cargados:
```bash
mvn spring-boot:run
```

La aplicación mostrará:
1. Resumen de datos inicializados
2. Demostración del caso de uso "Cerrar OI"
3. Órdenes disponibles para el empleado logueado (Germán Vélez)
4. Motivos disponibles para selección
