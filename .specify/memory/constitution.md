<!--
Sync Impact Report
- Version change: [TEMPLATE] → 1.0.0 (ratificación inicial)
- Principios modificados: N/A (primera versión concreta del documento)
- Principios añadidos:
  - I. Arquitectura Limpia (Clean Architecture)
  - II. Desarrollo Guiado por Comportamiento (BDD) en todos los niveles de prueba
  - III. Buenas Prácticas de Ingeniería (SOLID, YAGNI, DRY)
  - IV. API First con Contrato OpenAPI
  - V. Cobertura de Pruebas Medible (JaCoCo)
- Secciones añadidas:
  - Stack Tecnológico y Herramientas Obligatorias
  - Flujo de Trabajo y Puertas de Calidad
  - Governance
- Secciones eliminadas: ninguna
- Templates que requieren actualización:
  - ✅ .specify/templates/plan-template.md (Constitution Check ya referencia el archivo de constitución de forma genérica; no requiere cambios estructurales)
  - ✅ .specify/templates/spec-template.md (sin referencias directas a principios; compatible sin cambios)
  - ✅ .specify/templates/tasks-template.md (sección de tests ya soporta contract/integration/unit; se recomienda usarla para BDD, sin cambios estructurales requeridos)
  - ⚠ README.md / docs/quickstart.md: no existen en el repo aún; pendiente de creación futura para documentar cómo aplicar estos principios (arquitectura limpia, OpenAPI, JaCoCo)
- TODOs diferidos:
  - TODO(RATIFICATION_DATE): se usa la fecha de esta sesión (2026-07-02) como fecha de ratificación por no existir una fecha previa documentada del proyecto.
-->

# Medicos Service Constitution

## Core Principles

### I. Arquitectura Limpia (Clean Architecture)

El proyecto MUST estructurarse siguiendo la Arquitectura Limpia propuesta por Robert C. Martin.
Las capas MUST mantenerse desacopladas y con dependencias apuntando siempre hacia el interior:

- **Entidades**: reglas de negocio empresariales, sin dependencias de frameworks, UI o infraestructura.
- **Casos de Uso**: reglas de negocio de la aplicación; orquestan entidades y definen puertos (interfaces)
  que la infraestructura debe implementar.
- **Adaptadores de Interfaz**: controladores, presentadores y mappers que traducen datos entre casos de uso
  y el mundo exterior (HTTP, mensajería, persistencia).
- **Frameworks e Infraestructura**: detalles externos (base de datos, framework web, clientes HTTP) que MUST
  ser intercambiables sin afectar las capas internas.

La Regla de Dependencia es NON-NEGOTIABLE: el código fuente de una capa interna NUNCA MUST depender de código
de una capa externa. Toda comunicación hacia afuera se realiza mediante interfaces (puertos) definidas en las
capas internas e implementadas por adaptadores externos (inversión de dependencias).

**Rationale**: Esta separación permite que la lógica de negocio sea independiente de frameworks, bases de datos
y mecanismos de entrega, facilitando pruebas aisladas, mantenibilidad a largo plazo y sustitución de tecnología
sin reescribir reglas de negocio.

### II. Desarrollo Guiado por Comportamiento (BDD)

Todo comportamiento del sistema MUST especificarse y verificarse usando el enfoque BDD (Given/When/Then) en
los tres niveles de prueba:

- **Pruebas Unitarias**: verifican una unidad de comportamiento aislada (entidad o caso de uso) con
  dependencias externas dobladas (mocks/stubs), expresadas en escenarios Given/When/Then.
- **Pruebas de Integración**: verifican la colaboración entre un caso de uso y sus adaptadores reales
  (persistencia, clientes externos), validando contratos entre capas.
- **Pruebas Funcionales**: verifican flujos completos de negocio de punta a punta desde la interfaz expuesta
  (API), validando el comportamiento observable por el consumidor final.

Los escenarios BDD MUST redactarse en lenguaje declarativo y orientado al comportamiento (no a implementación),
de forma que sean legibles por personas no técnicas involucradas en la definición del negocio.

**Rationale**: BDD asegura que las pruebas documenten el comportamiento esperado del sistema desde la
perspectiva del negocio, reduce ambigüedad en los requisitos y mantiene la trazabilidad entre especificación
y verificación en todos los niveles.

### III. Buenas Prácticas de Ingeniería (SOLID, YAGNI, DRY)

Todo el código MUST cumplir los principios SOLID (Responsabilidad Única, Abierto/Cerrado, Sustitución de
Liskov, Segregación de Interfaces, Inversión de Dependencias), aplicando especialmente la inversión de
dependencias para sostener la Arquitectura Limpia.

El desarrollo MUST aplicar YAGNI ("You Aren't Gonna Need It"): no se MUST implementar funcionalidad,
abstracciones o flexibilidad especulativa que no esté respaldada por un requisito actual y verificable.

El código MUST aplicar DRY ("Don't Repeat Yourself"): la duplicación de lógica de negocio o de conocimiento
del dominio MUST eliminarse mediante abstracciones apropiadas, evitando a la vez sobre-ingeniería contraria
al principio YAGNI.

**Rationale**: Estas prácticas mantienen el código simple, extensible y libre de deuda técnica innecesaria,
equilibrando la eliminación de duplicación con la simplicidad de no construir para necesidades hipotéticas.

### IV. API First con Contrato OpenAPI

Toda API MUST diseñarse bajo el enfoque API First: el contrato se define antes de escribir la implementación.

- Cada API MUST tener un contrato OpenAPI (versión 3.x) versionado en el repositorio, que sea la fuente de
  verdad del diseño de la API.
- El contrato OpenAPI MUST revisarse y aprobarse como parte del diseño de la funcionalidad, antes de iniciar
  la implementación del código de negocio.
- La generación de código (interfaces de controladores, DTOs/modelos, y clientes cuando aplique) MUST
  realizarse mediante `openapi-generator` a partir del contrato, evitando la escritura manual de artefactos
  que dupliquen lo ya definido en el contrato.
- Cualquier cambio en el comportamiento de una API MUST reflejarse primero en el contrato OpenAPI y luego
  propagarse al código generado.

**Rationale**: API First garantiza consistencia entre el diseño y la implementación, habilita la generación
automática de código y documentación, y permite que consumidores de la API trabajen en paralelo a partir de un
contrato estable.

### V. Cobertura de Pruebas Medible (JaCoCo)

La calidad del sistema MUST verificarse mediante métricas de cobertura de pruebas generadas con JaCoCo:

- Cobertura por clase MUST ser mayor al 80% (> 80%).
- Cobertura global del proyecto MUST ser mayor o igual al 80% (>= 80%).
- Los reportes de cobertura MUST generarse con JaCoCo como parte del proceso de construcción (build) y
  MUST estar disponibles para revisión antes de fusionar cambios a la rama principal.
- Cualquier clase o módulo que no alcance el umbral requerido MUST justificarse explícitamente o completarse
  con pruebas adicionales antes de la integración.

**Rationale**: Un umbral de cobertura medible y verificado automáticamente asegura que el comportamiento
descrito en los principios BDD (Principio II) esté efectivamente cubierto por pruebas, y provee una puerta de
calidad objetiva y auditable.

## Stack Tecnológico y Herramientas Obligatorias

- **Arquitectura**: Clean Architecture (Robert C. Martin) con separación explícita de capas
  (Entidades, Casos de Uso, Adaptadores de Interfaz, Frameworks/Infraestructura).
- **Pruebas**: Framework de pruebas con soporte BDD (Given/When/Then) para pruebas unitarias, de
  integración y funcionales.
- **Contrato de API**: OpenAPI 3.x como fuente de verdad; `openapi-generator` como herramienta obligatoria
  de generación de código a partir del contrato.
- **Cobertura de Pruebas**: JaCoCo como herramienta obligatoria de generación de reportes de cobertura.

## Flujo de Trabajo y Puertas de Calidad

- Toda nueva funcionalidad de API MUST iniciar con la definición o actualización del contrato OpenAPI
  correspondiente antes de escribir código de implementación (Principio IV).
- Toda nueva funcionalidad MUST incluir escenarios BDD (Given/When/Then) para los niveles de prueba
  aplicables (unitario, integración, funcional) antes de considerarse completa (Principio II).
- Ninguna Pull Request MUST fusionarse si:
  - No cumple con la separación de capas de Arquitectura Limpia (Principio I).
  - No incluye o actualiza el contrato OpenAPI cuando modifica una API (Principio IV).
  - La cobertura por clase reportada por JaCoCo es menor o igual al 80%, o la cobertura global es menor
    al 80% (Principio V), salvo justificación documentada y aprobada.
  - Introduce violaciones evidentes a SOLID, YAGNI o DRY sin justificación registrada (Principio III).
- Las revisiones de código MUST verificar explícitamente el cumplimiento de estos principios como parte
  del checklist de revisión.

## Governance

Esta Constitución prevalece sobre cualquier otra práctica, guía o convención del proyecto en caso de
conflicto. Toda enmienda a este documento MUST:

1. Documentarse mediante una propuesta que describa el cambio, su motivación y su impacto en artefactos
   dependientes (plantillas de especificación, plan, tareas y checklists).
2. Ser aprobada explícitamente antes de aplicarse.
3. Incrementar la versión de la Constitución según versionado semántico:
   - **MAYOR**: eliminación o redefinición incompatible de principios existentes.
   - **MENOR**: adición de un nuevo principio o expansión material de una guía existente.
   - **PARCHE**: aclaraciones, correcciones de redacción o refinamientos no semánticos.
4. Propagarse a las plantillas dependientes (`.specify/templates/*.md`) cuando el cambio afecte su
   contenido, dejando constancia en el Sync Impact Report al inicio de este archivo.

Toda Pull Request y revisión de código MUST verificar cumplimiento con los principios de esta Constitución.
La complejidad técnica que se aparte de estos principios (por ejemplo, capas adicionales no justificadas o
abstracciones prematuras) MUST justificarse explícitamente en la documentación del diseño (p. ej., sección
"Complexity Tracking" del plan de implementación).

**Version**: 1.0.0 | **Ratified**: 2026-07-02 | **Last Amended**: 2026-07-02
