# Informe de calidad de software - Aplicación Fashotf

**Fecha:** 4 de diciembre de 2026

## 1. Resumen ejecutivo

Fashotf es una aplicación Java con Spring Boot para pedidos y domicilios. El repositorio implementa autenticación por roles, catálogo, pedidos transaccionales, seguimiento, administración, PQRS, correo y carga masiva CSV. La evidencia disponible muestra una base técnica amplia y una suite automatizada verde:

- 60 archivos Java principales y 3.757 líneas Java en `src/main`.
- 8 archivos de prueba Java y 911 líneas Java en `src/test`.
- 34 pruebas detectadas después de añadir la mejora de seguridad.
- 33 pruebas ejecutadas con resultado exitoso y 1 omitida.
- Cobertura de líneas medida con JaCoCo: 60,49 % (1.032 líneas cubiertas y 674 no cubiertas).
- Compilación y verificación exitosas con Java 25.

No se proporcionaron: descripción funcional detallada del público objetivo, tamaño de equipo y módulos, hosting definitivo, volumen de usuarios, carga esperada, tiempos de respuesta, número real de defectos o registros de disponibilidad. Estos datos no se han estimado como hechos.

## 2. Diagnóstico ISO/IEC 25010

| Característica | Puntaje | Justificación breve |
|---|---:|---|
| Adecuación funcional | 8/10 | Hay flujos completos para registro, login, roles, pedidos, entrega, administración, soporte y reportes. |
| Eficiencia del desempeño | 5/10 | No hay pruebas de carga ni medición de tiempos de respuesta; por ello no puede demostrarse carga menor a 3 segundos. |
| Compatibilidad | 7/10 | Soporta H2 y MySQL/MariaDB, además de perfiles distintos de conexión y correo. |
| Usabilidad | 5/10 | Existe navegación y validación HTML, pero no hay métricas de aprendizaje, eficacia, tareas de usuario ni pruebas de navegador. **ALERTA** |
| Fiabilidad | 6/10 | Hay manejo de errores, transacciones y pruebas de integración; faltan MTBF, métricas en producción y recuperación frente a fallos externos. |
| Seguridad | 8/10 | BCrypt, CSRF, autorización por roles, cabeceras de seguridad y manejo de errores sin filtrar detalles técnicos. Falta MFA y evidencia externa de hardening. |
| Mantenibilidad | 6/10 | Arquitectura MVC por capas y cobertura medida, pero no hay CI y quedan 674 líneas sin cubrir según JaCoCo. |
| Portabilidad | 7/10 | Funciona con perfiles H2/MySQL y configuración por variables de entorno; no hay despliegue automatizado ni matriz Windows/Linux/nube probada. |

La característica **usabilidad** es la ALERTA principal porque no existe evidencia objetiva de tareas reales de usuario ni prueba E2E en navegador. Se recomienda reforzarla antes de añadir nuevas funcionalidades.

## 3. Cruce con McCall y Boehm

### Checklist McCall

| Perspectiva | Cumple | No cumple todavía |
|---|---|---|
| Operación | ✔ Corrección demostrada en gran parte por pruebas; ✔ fiabilidad funcional básica; ✔ interfaces y autorización por roles; ✔ manejo seguro de errores. | ✘ Rendimiento medido; ✘ integridad con pruebas de carga y integridad continua; ✘ métricas de usabilidad. |
| Revisión / mantenimiento | ✔ Separación MVC y arquitectura por capas; ✔ suite JUnit/Spring; ✔ manejo centralizado de errores. | ✘ CI; ✘ cobertura alta; ✘ medición continua de complejidad y defectos. |
| Transición / entornos | ✔ Configuración por variables; ✔ H2 y MySQL/MariaDB. | ✘ automatización de despliegue; ✘ pruebas entre sistemas operativos y nubes. |

### Checklist Boehm

| Pregunta | Estado | Evidencia |
|---|---|---|
| ¿El software es útil? | ✔ | Implementa el flujo principal de pedidos y domicilios. |
| ¿Es fácil de mantener? | Parcial | Hay paquetes separados y pruebas, pero falta cobertura y procesos cuantitativos. |
| ¿Puede adaptarse a otros entornos? | ✔/✘ | ✔ perfiles de base de datos y propiedades; ✘ CI, contenedores o despliegue probado. |

## 4. Calidad del producto y calidad del proceso

### Calidad del producto

- Hay control de roles y protección CSRF.
- Los errores inesperados no muestran detalles técnicos.
- Los pedidos descuentan stock y calculan impuesto.
- La carga CSV valida tamaño, encabezado y datos por fila.
- Existen resultados de prueba verde y cobertura lineal.
- No se verificaron carga, latencia, usabilidad real, portabilidad completa ni disponibilidad continua.

### Calidad del proceso

- Existe uso local de Git y pruebas automatizadas.
- No se encontró CI/CD, revisión obligatoria ni umbral de cobertura.
- La documentación contiene instrucciones de ejecución.
- No existe registro cuantitativo de defectos, MTBF, tiempos de ciclo ni resultados históricos.
- La clasificación más cercana es CMMI nivel 2, Gestionado: hay planificación y pruebas, pero no estandarización organizacional ni medición continua.

Para subir al nivel 3 hace falta: proceso único documentado, Definition of Done, revisión de código obligatoria, suite CI en cada cambio, entorno reproducible, criterios de aceptación por característica y registro de defectos.

## 5. Métricas vitales

### Densidad de defectos

`número de defectos / tamaño del software`

Con el tamaño medido de 3.757 líneas Java principales y sin registro de defectos:

`0 defectos conocidos / 3757 LOC = 0,000 defecto por LOC`

Esto no debe interpretarse como cero defectos reales. Falta un registro de incidencias abiertas/cerradas en producción o QA.

### Cobertura de pruebas

`líneas probadas / líneas totales × 100`

Resultado medido: `(1032 / (1032 + 674)) × 100 = 60,49 %`.

Comando: `.\mvnw.cmd clean verify`

Reporte: `target/site/jacoco/index.html`

### MTBF

`horas operando correctamente sin interrupción / número de fallos`

No puede calcularse sin logs de producción ni fecha de cada interrupción.

Herramientas sugeridas: Prometheus + Grafana, Azure Monitor o Application Insights.

Ejemplo: `MTBF = 240 horas operadas / 3 fallos = 80 horas`.

### Complejidad ciclomática

No puede calcularse con precisión sin ejecutar una herramienta de complejidad. Recomendación: PMD o SonarQube, con búsqueda de métodos cuyo valor sea mayor o igual a 10.

Ejemplo Maven/PMD:

```powershell
.\mvnw.cmd pmd:pmd
```

Reporte esperado: `target/site/pmd.html`.

## 6. Taller integrador

| Síntoma observado o riesgo verificado | Característica que falla | Modelo que lo explica | Prescripción |
|---|---|---|---|
| Cobertura medible solo en 60,49 % | Mantenibilidad / facilidad de prueba | McCall: revisión; ISO 25010 | Mantener JaCoCo en verify y exigir umbral mínimo, empezando por módulos críticos. |
| Sin pruebas ni métricas de navegador | Usabilidad / fiabilidad | McCall: operación; Boehm: utilidad | Ejecutar Playwright o MockMvc E2E sobre registro, login, pedido y administración; medir tiempo de tarea. |
| Sin MTBF ni telemetría | Fiabilidad | McCall: operación; ISO 25010 | Exponer `/actuator/health` sin detalles y centralizar logs y métricas. |
| CI, Docker y Node no disponibles en el entorno probado | Portabilidad / mantenibilidad del proceso | McCall: transición; CMMI nivel 2→3 | Crear pipeline CI, contener bases de datos y automatizar Java/Node. |
| Prueba SMTP omitida por defecto | Fiabilidad / compatibilidad | ISO 25010 | Mantener prueba explícita con Mailtrap/MailHog y condición documentada para que no se omita silenciosamente. |
| Una configuración de MySQL usa `ddl-auto=update` | Fiabilidad / mantenibilidad | Boehm: mantenimiento | Introducir migraciones versionadas con Flyway antes de producción. |

## 7. Plan de mejora priorizado

| Orden | Acción | Impacto sobre la calidad | Esfuerzo |
|---:|---|---|---|
| 1 | Crear pruebas E2E de usuario y definir métricas de usabilidad/tarea | Usabilidad | Medio |
| 2 | Elevar cobertura a 70 % mínimo y registrar cobertura en CI | Mantenibilidad y fiabilidad | Medio |
| 3 | Añadir autorización negativa completa y hardening de seguridad | Seguridad | Bajo |
| 4 | Configurar `/actuator/health`, logs centrales y dashboards | Fiabilidad | Medio |
| 5 | Medir MTBF, latencia y disponibilidad reales | Fiabilidad y eficiencia | Medio |
| 6 | Crear pipeline CI con Java 25, pruebas y reporte JaCoCo | CMMI nivel 3 | Medio |
| 7 | Migrar `ddl-auto=update` a migraciones Flyway versionadas | Fiabilidad y mantenibilidad | Alto |
| 8 | Ejecutar pruebas de carga y publicar tiempos P50/P95 | Eficiencia | Medio |
| 9 | Añadir despliegue reproducible y matriz H2/MySQL/Linux | Portabilidad | Alto |

## 8. Cambios aplicados

### 8.1 Cobertura JaCoCo

Se añadió al `pom.xml` el plugin:

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.16</version>
    <executions>
        <execution>
            <id>prepare-agent</id>
            <goals><goal>prepare-agent</goal></goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>verify</phase>
            <goals><goal>report</goal></goals>
        </execution>
    </executions>
</plugin>
```

### 8.2 Observabilidad básica

Se añadió `spring-boot-starter-actuator` y se limitaron los endpoints expuestos:

```properties
management.endpoints.web.exposure.include=health,info
management.endpoint.health.show-details=never
```

### 8.3 Prueba de seguridad

Se añadió una prueba de MockMvc para verificar que usuarios anónimos no acceden a páginas protegidas:

```java
@Test
void unauthenticatedUserCannotOpenProtectedPages() throws Exception {
    mockMvc.perform(get("/account"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login"));
    mockMvc.perform(get("/orders"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login"));
    mockMvc.perform(get("/admin"))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/login"));
}
```

### 8.4 Validación realizada

```text
VERIFY_EXIT=0
TESTS=34
FAILURES=0
ERRORS=0
SKIPPED=1
LINE_COVERAGE=60.49%
```

El JDK instalado para esta validación fue Java 25 Temurin. Docker y Node.js no estuvieron disponibles, por lo que no pudo medirse E2E de navegador ni infraestructura con contenedores.

## 9. Conclusión

Fashotf tiene una arquitectura funcional clara, controles de autorización, manejo de errores y una suite automatizada verde. La principal debilidad observable es la falta de evidencia cuantitativa de usabilidad y proceso: no hay pruebas de navegador, carga, disponibilidad ni dashboard de calidad.

El proyecto se estima en CMMI nivel 2. Para avanzar al nivel 3 debe estandarizar revisión, CI, cobertura, registro de defectos y criterios de aceptación. La siguiente prioridad práctica es añadir pruebas E2E alrededor del flujo principal, consolidar JaCoCo en CI y comenzar el registro de métricas reales de rendimiento y fiabilidad.
