# 🔍 Guía Visual de Cambios - Diagramas UML

Esta guía te ayuda a identificar rápidamente los cambios realizados en los diagramas PlantUML originales.

---

## 🖼️ Cómo Identificar los Cambios en las Imágenes

### 1️⃣ Diagrama de Clases - DiagramaDeClasesPLANTUML.png

#### ✅ Busca estos elementos NUEVOS:

**En TODAS las entidades (12 clases):**
```
┌─────────────────┐
│   <<entity>>    │
│   NombreClase   │
├─────────────────┤
│ - id: Long      │  ⬅️ ESTE ES NUEVO - Aparece en todas las entidades
│ ...             │
└─────────────────┘
```

**En la clase `CambioEstadoSismografo`:**
```
┌──────────────────────────────────────────┐
│        <<entity>>                        │
│    CambioEstadoSismografo               │
├──────────────────────────────────────────┤
│ - id: Long                               │
│ - fechaHoraFin: DateTime?                │
│ - fechaHoraInicio: DateTime              │
│ - estadoSismografo: EstadoSismografo     │
│ - responsableInspeccion: Empleado        │ ⬅️ NUEVO
│ - sismografo: Sismografo                 │ ⬅️ NUEVO
│ - motivosFueraServicio: List<...>        │ ⬅️ NUEVO
├──────────────────────────────────────────┤
│ esActual()                               │
│ setFechaFin()                            │
│ new()                                    │
│ crearMotivosFueraServicio()              │
└──────────────────────────────────────────┘
```

**En la clase `MotivoFueraServicio`:**
```
┌──────────────────────────────────────────┐
│        <<entity>>                        │
│    MotivoFueraServicio                  │
├──────────────────────────────────────────┤
│ - id: Long                               │ ⬅️ NUEVO
│ comentario                               │
│ motivoTipo: MotivoTipo                   │
│ cambioEstadoSismografo: CambioEstado...  │ ⬅️ NUEVO
├──────────────────────────────────────────┤
│ new()                                    │
└──────────────────────────────────────────┘
```

**En la clase `OrdenDeInspeccion`:**
```
┌──────────────────────────────────────────┐
│        <<entity>>                        │
│    OrdenDeInspeccion                    │
├──────────────────────────────────────────┤
│ - id: Long                               │ ⬅️ NUEVO
│ empleado: Empleado                       │
│ ...                                      │
├──────────────────────────────────────────┤
│ getNumeroOrden(): int                    │
│ getFechaFinalizacion(): DateTime         │
│ esDeEmpleado(empleado: Empleado): bool   │
│ verificarOIRealizada(): bool             │
│ obtenerES(): EstacionSismologica         │
│ getNombreEs(): string                    │
│ getNombreEstadoOI(): string              │ ⬅️ NUEVO
│ cerrarOI()                               │
└──────────────────────────────────────────┘
```

#### ✅ Busca estas NUEVAS RELACIONES (flechas):

```
CambioEstadoSismografo --> "1" Empleado : responsableInspeccion  ⬅️ NUEVA
CambioEstadoSismografo --> "1" Sismografo                         ⬅️ NUEVA
MotivoFueraServicio --> "1" CambioEstadoSismografo                ⬅️ NUEVA
```

---

### 2️⃣ Diagrama de Secuencia - DiagramaDeSecuenciaPLANTUML.png

#### ✅ Busca estos elementos NUEVOS:

**1. Nueva llamada a `getNombreEstadoOI()` en el loop de órdenes:**
```
gestor -> oi : getFechaFinalizacion()
gestor -> oi : getNombreEstadoOI()     ⬅️ NUEVA LÍNEA
            oi -> estadoOI : getNombre()
```

**Ubicación:** En el loop "mientras existan OI", después de `getFechaFinalizacion()`

---

**2. Constructor de CambioEstadoSismografo con más parámetros:**
```
ANTES:
sismografoSeleccionado --> nuevoCambioEstado** : new()

AHORA:
sismografoSeleccionado --> nuevoCambioEstado** : new(fechaHoraInicio, 
                                                     estadoSismografo,
                                                     responsableInspeccion,  ⬅️ NUEVO
                                                     sismografo)             ⬅️ NUEVO
```

**Ubicación:** En la sección donde se pone el sismógrafo fuera de servicio

---

**3. Constructor de MotivoFueraServicio con relación bidireccional:**
```
ANTES:
nuevoCambioEstado --> motivoFueraSercio** : new()

AHORA:
nuevoCambioEstado --> motivoFueraSercio** : new(motivoTipo, 
                                                comentario, 
                                                cambioEstadoSismografo) ⬅️ NUEVO
```

**Ubicación:** En el loop "mientras existan tipoMotivo"

---

**4. Notas explicativas agregadas:**

Busca estos cuadros de notas (rectangulos con esquinas dobladas):

```
┌─ note right ────────────────────────────────────────────┐
│ CambioEstadoSismografo ahora incluye:                   │
│ - id: Long (clave primaria JPA)                         │
│ - responsableInspeccion: Empleado                       │
│ - sismografo: Sismografo (bidireccional)                │
│ - motivosFueraServicio: List (cascada)                  │
└─────────────────────────────────────────────────────────┘

┌─ note right ────────────────────────────────────────────┐
│ MotivoFueraServicio ahora tiene:                        │
│ - id: Long (clave primaria JPA)                         │
│ - cambioEstadoSismografo (bidireccional)                │
│ Relación gestionada por JPA                             │
└─────────────────────────────────────────────────────────┘
```

---

## 🎨 Colores en las Imágenes

**Para identificar actores y entidades rápidamente:**

- 🟧 **Naranja** = Entidades importantes en el flujo (OrdenDeInspeccion, Sismografo, etc.)
- ⬜ **Blanco** = Activaciones de métodos
- ⬛ **Negro** = Texto y líneas

---

## 📊 Checklist de Verificación Visual

### Para Diagrama de Clases:
- [ ] ¿Ves `- id: Long` en Sesion?
- [ ] ¿Ves `- id: Long` en Usuario?
- [ ] ¿Ves `- id: Long` en Empleado?
- [ ] ¿Ves `- id: Long` en Rol?
- [ ] ¿Ves `- id: Long` en OrdenDeInspeccion?
- [ ] ¿Ves `- id: Long` en EstadoOI?
- [ ] ¿Ves `- id: Long` en EstacionSismologica?
- [ ] ¿Ves `- id: Long` en Sismografo?
- [ ] ¿Ves `- id: Long` en EstadoSismografo?
- [ ] ¿Ves `- id: Long` en CambioEstadoSismografo?
- [ ] ¿Ves `- id: Long` en MotivoTipo?
- [ ] ¿Ves `- id: Long` en MotivoFueraServicio?
- [ ] ¿Ves `- responsableInspeccion: Empleado` en CambioEstadoSismografo?
- [ ] ¿Ves `- sismografo: Sismografo` en CambioEstadoSismografo?
- [ ] ¿Ves `- motivosFueraServicio: List<MotivoFueraServicio>` en CambioEstadoSismografo?
- [ ] ¿Ves `cambioEstadoSismografo: CambioEstadoSismografo` en MotivoFueraServicio?
- [ ] ¿Ves `getNombreEstadoOI(): string` en OrdenDeInspeccion?
- [ ] ¿Ves flecha desde CambioEstadoSismografo hacia Empleado con etiqueta "responsableInspeccion"?
- [ ] ¿Ves flecha desde CambioEstadoSismografo hacia Sismografo?
- [ ] ¿Ves flecha desde MotivoFueraServicio hacia CambioEstadoSismografo?

**Si marcaste todas: ✅ Los cambios están correctamente reflejados**

---

### Para Diagrama de Secuencia:
- [ ] ¿Ves `gestor -> oi : getNombreEstadoOI()` en el loop de órdenes?
- [ ] ¿Ves `oi -> estadoOI : getNombre()` después de getNombreEstadoOI()?
- [ ] ¿El constructor de nuevoCambioEstado tiene 4 parámetros (fechaHoraInicio, estadoSismografo, responsableInspeccion, sismografo)?
- [ ] ¿El constructor de motivoFueraSercio tiene 3 parámetros (motivoTipo, comentario, cambioEstadoSismografo)?
- [ ] ¿Ves una nota explicativa sobre CambioEstadoSismografo?
- [ ] ¿Ves una nota explicativa sobre MotivoFueraServicio?

**Si marcaste todas: ✅ Los cambios están correctamente reflejados**

---

## 🔍 Comparación Rápida

### ¿Dónde están los cambios más importantes?

| Ubicación | Qué buscar | Página aproximada |
|-----------|------------|-------------------|
| **Parte superior del diagrama de clases** | `id: Long` en Sesion, Usuario, Empleado, Rol | Arriba |
| **Centro del diagrama de clases** | `id: Long` en OrdenDeInspeccion, EstadoOI, EstacionSismologica | Centro |
| **Parte inferior del diagrama de clases** | `id: Long` en Sismografo, EstadoSismografo | Centro-abajo |
| **Zona de CambioEstadoSismografo** | Nuevos atributos: responsableInspeccion, sismografo, motivosFueraServicio | Abajo |
| **Zona de MotivoFueraServicio** | Nuevo atributo: cambioEstadoSismografo | Abajo |
| **Inicio del diagrama de secuencia** | Loop "mientras existan OI" → buscar getNombreEstadoOI() | Principio |
| **Final del diagrama de secuencia** | Construcción de nuevoCambioEstado y motivoFueraSercio con más parámetros | Final |

---

## 🎯 Resumen Visual

```
📊 DIAGRAMA DE CLASES:
   ├─ 12 entidades con "- id: Long" agregado
   ├─ CambioEstadoSismografo con 3 atributos nuevos
   ├─ MotivoFueraServicio con 1 atributo nuevo
   ├─ OrdenDeInspeccion con 1 método nuevo
   └─ 3 relaciones bidireccionales nuevas

🔄 DIAGRAMA DE SECUENCIA:
   ├─ 1 llamada nueva: getNombreEstadoOI()
   ├─ 2 constructores actualizados con más parámetros
   └─ 2 notas explicativas agregadas
```

---

## ✅ Validación Final

**Para confirmar que estás viendo la versión actualizada:**

1. Abre `DiagramaDeClasesPLANTUML.png`
2. Busca la clase `MotivoFueraServicio` (abajo a la derecha)
3. ¿Ves `- id: Long` como primer atributo?
4. ¿Ves `cambioEstadoSismografo: CambioEstadoSismografo` en los atributos?

**Si ves ambos:** ✅ Estás viendo la versión actualizada (Noviembre 2, 2025 - 20:31)

---

**Última actualización:** Noviembre 2, 2025 - 20:31
