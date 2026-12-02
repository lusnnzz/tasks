# Task List — de la obsesión por los primitivos a un modelo de dominio

Aplicación de consola para gestionar tareas por proyecto. Se ha evolucionado en ciclos
*pruebas → refactorización → nueva funcionalidad* (ver `git log`).

## Comandos

| Comando | Efecto |
|---|---|
| `add project <nombre>` | Crea un proyecto |
| `add task <proyecto> [--id=<ID>] <descripción>` | Crea una tarea; sin `--id` se asigna un número secuencial |
| `check <ID>` / `uncheck <ID>` | Marca / desmarca una tarea |
| `deadline <ID> <yyyy-MM-dd>` | Asigna una fecha límite |
| `today` | Tareas pendientes cuya fecha límite es hoy |
| `delete <ID>` | Elimina la tarea |
| `view by date` / `view by deadline` / `view by project` | Vistas por fecha de creación, por fecha límite o por proyecto (sustituye a `show`) |
| `help`, `quit` | Ayuda y salida |

Un ID solo admite letras y dígitos (`[A-Za-z0-9]+`). Las tareas sin fecha límite aparecen
en el último grupo (`No deadline`) de `view by deadline`.

## Estructura

- `domain`: modelo sin dependencias técnicas.
  - Objetos de valor: `TaskId` (valida el formato), `TaskDescription`, `ProjectName`, `Day`, `Deadline`.
  - Entidades: `Task`, `Project`. Agregado: `Projects` (única puerta de entrada de los comandos).
  - Puertos propios del negocio: `Clock` (hoy) y `TaskView` (cómo organizar las tareas).
  - Vistas: `ByProject`, `ByCreationDate`, `ByDeadline`, `DueToday`.
  - Registros de solo lectura para salir del dominio: `TaskReport` y `TaskRecord`.
  - `TaskListException`: error de negocio con su mensaje.
- `infrastructure`: único lugar donde hay `String` de consola: `CommandInterpreter` (traduce texto a
  objetos de valor y llama al dominio), `ReportPrinter` (imprime los informes) y `SystemClock`.
- `TaskList`: punto de entrada; lee la consola y conecta las piezas.

## Decisiones de diseño

- **Frontera de primitivos**: los primitivos solo entran por constructores de objetos de valor y se
  quedan en campos privados. Los métodos de dominio reciben y devuelven objetos de dominio.
  Excepciones asumidas: los métodos del contrato de `Object`/`Comparable` (`equals`, `hashCode`,
  `compareTo`, `toString`; este último es el punto de serialización de los objetos de valor) y los
  registros (`TaskRecord`, `TaskReport`), que son DTO sin lógica para la infraestructura.
- **Comportamiento en los objetos de valor**: `TaskId` valida su formato; `Deadline` sabe ordenarse
  (sin plazo al final) y si vence hoy; `Day` valida y compara fechas.
- **Tell, don't ask**: `Task` no expone su estado; las consultas se resuelven con
  `ifPendingDueOn(...)` y con registros generados por la propia entidad.
- **CQS**: `check`, `uncheck`, `deadline`, `delete`, `addTask`... no devuelven nada; `report(view)` solo consulta.
  Los IDs secuenciales se generan dentro de `Projects` y nunca se reutilizan ni chocan con IDs personalizados.
- **Abierto/Cerrado**: una nueva vista es una clase que implementa `TaskView` más una línea en el
  mapa de `CommandInterpreter`.
- **Inversión de dependencias**: el dominio no conoce la consola ni el reloj del sistema; depende de `Clock`.
  Los tests usan relojes falsos para fijar la fecha.

## Pruebas

- `ApplicationTest`: pruebas de sistema (entrada/salida por consola) que blindaron el comportamiento
  original y cubren cada funcionalidad nueva.
- `domain/*Test`: pruebas unitarias rápidas del modelo (IDs, fechas, plazos, vistas, `Projects`).

Ejecutar con `mvn test`.
