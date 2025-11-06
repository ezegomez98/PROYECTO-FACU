============================================
ARCHIVOS NO UTILIZADOS PARA EJECUCIÓN
============================================

Esta carpeta contiene archivos que NO son necesarios para ejecutar el programa,
pero que sirven como documentación del proyecto.

CONTENIDO:
----------

1. Diagramas/
   - Diagramas de clases y secuencia en PlantUML
   - Documentación visual del diseño
   - Guías de cambios realizados
   - Enunciados del proyecto

2. DATOS_CARGADOS.md
   - Documentación de los datos iniciales cargados en la BD

3. DISEÑO_PERSISTENCIA.md
   - Documentación del diseño de persistencia JPA/Hibernate

4. INSTRUCCIONES.md
   - Instrucciones del proyecto original

5. PROYECTO_COMPLETADO.md
   - Documentación de finalización del proyecto


ARCHIVOS ESENCIALES QUE QUEDARON EN LA RAÍZ:
--------------------------------------------

✓ pom.xml - Configuración Maven (NECESARIO)
✓ README.md - Documentación principal (RECOMENDADO)
✓ src/ - Código fuente (NECESARIO)
✓ data/ - Base de datos H2 (NECESARIO para runtime)
✓ target/ - Archivos compilados (GENERADO por Maven)
✓ .git/ - Control de versiones Git


PARA EJECUTAR EL PROGRAMA:
--------------------------

Solo necesitas:
1. pom.xml
2. src/
3. data/ (se crea automáticamente si no existe)

Comando: mvn clean package -DskipTests
Luego: java -jar target/ppai-sismos-springboot-1.0.0.jar

============================================
