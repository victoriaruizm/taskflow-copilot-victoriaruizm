# Copilot CLI Session

> [!NOTE]
> - **Session ID:** `47dc9cce-5abb-483c-a08a-14d5c8e080a7`  
> - **Started:** 9/12/2026, 5:21:24 p.m.  
> - **Duration:** 21s  
> - **Exported:** 9/12/2026, 5:21:46 p.m.  

---

<sub>2s</sub>

### Warning

MCP servers: 2 still pending (taskflow, playwright). Open /mcp for details.

---

<sub>2s</sub>

### User

Revisa semana3/proyecto-final.diff contra la especificación specs/search.md.

---

<sub>4s</sub>

### `skill`

**verificar-taskflow**

<details>
<summary>Arguments</summary>

```json
{
  "skill": "verificar-taskflow"
}
```

</details>

```
Skill "verificar-taskflow" loaded successfully. Follow the instructions in the skill context.

[cost: 0% used · $0.30 left]
```


---

<sub>5s</sub>

### `view`

**view the file at C:\\Users\\Diana Ivonne\\taskflow-copilot-victoriaruizm\\semana3\\proyecto-final.diff.**

`C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\semana3\proyecto-final.diff`

<details>
<summary>195 lines</summary>

```diff
diff --git a/src/main/java/com/taskflow/controller/TaskController.java b/src/main/java/com/taskflow/controller/TaskController.java
index 21e422b..7ce18b9 100644
--- a/src/main/java/com/taskflow/controller/TaskController.java
+++ b/src/main/java/com/taskflow/controller/TaskController.java
@@ -88,6 +88,15 @@ public class TaskController {
         return taskService.sinResponsable().stream().map(TaskMapper::aResponse).toList();
     }
 
+    /** GET /tasks/search — busca tareas por fragmento del título. */
+    @Operation(summary = "Busca tareas por título",
+            description = "Devuelve las tareas cuyo título contiene el parámetro q, sin distinguir mayúsculas.")
+    @GetMapping("/tasks/search")
+    public List<TaskResponse> searchTasks(@RequestParam(name = "q", required = false) String q)
+            throws TaskValidationException {
+        return taskService.buscarPorTitulo(q).stream().map(TaskMapper::aResponse).toList();
+    }
+
     /** GET /tasks/{id} — 200 con TaskResponse, o 404 uniforme (orElseThrow -> advice). */
     @Operation(summary = "Obtiene una tarea por id",
             description = "200 con el TaskResponse; 404 uniforme si el id no existe.")
diff --git a/src/main/java/com/taskflow/service/TaskService.java b/src/main/java/com/taskflow/service/TaskService.java
index 77f73d7..159eca3 100644
--- a/src/main/java/com/taskflow/service/TaskService.java
+++ b/src/main/java/com/taskflow/service/TaskService.java
@@ -120,6 +120,16 @@ public class TaskService {
                 .toList();
     }
 
+    /** Busca por fragmento de título sin distinguir mayúsculas y ordena alfabéticamente. */
+    public List<Task> buscarPorTitulo(String q) throws TaskValidationException {
+        if (q == null || q.strip().isEmpty()) {
+            throw new TaskValidationException("El parámetro 'q' es obligatorio.");
+        }
+        return repository.findByTitleContainingIgnoreCase(q.strip()).stream()
+                .sorted(TaskOrders.POR_TITULO)
+                .toList();
+    }
+
     /** Filtra las tareas por estado (?status=). '==' entre enums es seguro. */
     public List<Task> porEstado(TaskStatus status) {
         return repository.findAll().stream()
diff --git a/src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java b/src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java
new file mode 100644
index 0000000..ddad3b1
--- /dev/null
+++ b/src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java
@@ -0,0 +1,73 @@
+package com.taskflow.slice;
+
+import com.taskflow.controller.TaskController;
+import com.taskflow.exception.TaskValidationException;
+import com.taskflow.model.Priority;
+import com.taskflow.model.Task;
+import com.taskflow.model.TaskStatus;
+import com.taskflow.security.JwtAuthenticationFilter;
+import com.taskflow.service.ProjectService;
+import com.taskflow.service.TaskService;
+import org.junit.jupiter.api.Test;
+import org.springframework.beans.factory.annotation.Autowired;
+import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
+import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
+import org.springframework.test.context.bean.override.mockito.MockitoBean;
+import org.springframework.test.web.servlet.MockMvc;
+
+import java.util.List;
+
+import static org.mockito.Mockito.when;
+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
+
+/** Pruebas web del contrato HTTP de búsqueda de tareas. */
+@WebMvcTest(TaskController.class)
+@AutoConfigureMockMvc(addFilters = false)
+class BusquedaTareasControllerTest {
+
+    @Autowired
+    private MockMvc mockMvc;
+
+    @MockitoBean
+    private TaskService taskService;
+
+    @MockitoBean
+    private ProjectService projectService;
+
+    @MockitoBean
+    private JwtAuthenticationFilter jwtAuthenticationFilter;
+
+    @Test
+    void buscarTareas_conCoincidencias_devuelve200ConIdsYTitulosEnOrden() throws Exception {
+        when(taskService.buscarPorTitulo("api")).thenReturn(List.of(
+                tarea(9L, "Documentar la API con Swagger"),
+                tarea(5L, "Optimizar consultas de la API")));
+
+        mockMvc.perform(get("/tasks/search").param("q", "api"))
+                .andExpect(status().isOk())
+                .andExpect(jsonPath("$[0].id").value(9))
+                .andExpect(jsonPath("$[0].title").value("Documentar la API con Swagger"))
+                .andExpect(jsonPath("$[1].id").value(5))
+                .andExpect(jsonPath("$[1].title").value("Optimizar consultas de la API"));
+    }
+
+    @Test
+    void buscarTareas_sinParametro_devuelve400ConMensajeUniforme() throws Exception {
+        when(taskService.buscarPorTitulo(null))
+                .thenThrow(new TaskValidationException("El parámetro 'q' es obligatorio."));
+
+        mockMvc.perform(get("/tasks/search"))
+                .andExpect(status().isBadRequest())
+                .andExpect(jsonPath("$.message").value("El parámetro 'q' es obligatorio."));
+    }
+
+    private Task tarea(Long id, String title) {
+        try {
+            return new Task(id, title, "Descripción", TaskStatus.TODO, Priority.MED, 1L, null, null);
+        } catch (TaskValidationException e) {
+            throw new IllegalStateException("dato de prueba inválido", e);
+        }
+    }
+}
diff --git a/src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java b/src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java
new file mode 100644
index 0000000..cf34775
--- /dev/null
+++ b/src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java
@@ -0,0 +1,70 @@
+package com.taskflow.unit;
+
+import com.taskflow.exception.TaskValidationException;
+import com.taskflow.model.Priority;
+import com.taskflow.model.Task;
+import com.taskflow.model.TaskStatus;
+import com.taskflow.repository.TaskRepository;
+import com.taskflow.service.TaskService;
+import org.junit.jupiter.api.Test;
+import org.junit.jupiter.api.extension.ExtendWith;
+import org.mockito.InjectMocks;
+import org.mockito.Mock;
+import org.mockito.junit.jupiter.MockitoExtension;
+
+import java.util.List;
+
+import static org.junit.jupiter.api.Assertions.assertEquals;
+import static org.junit.jupiter.api.Assertions.assertThrows;
+import static org.mockito.Mockito.never;
+import static org.mockito.Mockito.verify;
+import static org.mockito.Mockito.when;
+
+/** Pruebas unitarias de la búsqueda de tareas por título. */
+@ExtendWith(MockitoExtension.class)
+class BusquedaTareasServiceTest {
+
+    @Mock
+    private TaskRepository repository;
+
+    @InjectMocks
+    private TaskService service;
+
+    @Test
+    void buscarPorTitulo_ordenaAlfabeticamente() throws TaskValidationException {
+        Task zebra = tarea(1L, "Zebra documenta la API");
+        Task api = tarea(2L, "Documentar la API");
+        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of(zebra, api));
+
+        List<Task> resultado = service.buscarPorTitulo("api");
+
+        assertEquals(List.of(2L, 1L), resultado.stream().map(Task::getId).toList());
+    }
+
+    @Test
+    void buscarPorTitulo_recortaConsultaAntesDeLlamarAlRepositorio() throws TaskValidationException {
+        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of());
+
+        service.buscarPorTitulo("  api ");
+
+        verify(repository).findByTitleContainingIgnoreCase("api");
+    }
+
+    @Test
+    void buscarPorTitulo_nulo_lanzaValidacionYNoConsulta() {
+        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo(null));
+
+        verify(repository, never()).findByTitleContainingIgnoreCase(org.mockito.ArgumentMatchers.anyString());
+    }
+
+    @Test
+    void buscarPorTitulo_vacio_lanzaValidacionYNoConsulta() {
+        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo("   "));
+
+        verify(repository, never()).findByTitleContainingIgnoreCase(org.mockito.ArgumentMatchers.anyString());
+    }
+
+    private Task tarea(Long id, String title) throws TaskValidationException {
+        return new Task(id, title, "Descripción", TaskStatus.TODO, Priority.MED, 1L, null, null);
+    }
+}


[cost: 0% used · $0.30 left]
```

</details>


---

<sub>5s</sub>

### `view`

**view the file at C:\\Users\\Diana Ivonne\\taskflow-copilot-victoriaruizm\\specs\\search.md.**

`C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\specs\search.md`

<details>
<summary>70 lines</summary>

````
# Especificación — `GET /tasks/search?q=`

## Qué

Un endpoint que busca tareas por su título, en todos los proyectos, para encontrar una tarea sin
recorrer la lista completa. «api» encuentra «Documentar la API con Swagger».

```
GET /tasks/search?q=api
Authorization: Bearer <token>
```

## Reglas

1. Coincide toda tarea cuyo `title` **contiene** `q`, sin distinguir mayúsculas de minúsculas. La
   consulta ya existe en el repositorio: `TaskRepository.findByTitleContainingIgnoreCase(String)`.
   Úsala; no escribas SQL, `@Query` ni un filtro sobre `findAll()`.
2. Antes de buscar, `q` se recorta con `strip()`: `"  api "` busca `"api"`.
3. `q` es obligatorio. Si falta, o si después de recortarlo queda vacío, responde **`400`** con el
   `ErrorResponse` uniforme de siempre y el mensaje `El parámetro 'q' es obligatorio.`. Para eso el
   servicio lanza `TaskValidationException`, que el `GlobalExceptionHandler` ya convierte en 400.
4. Orden: alfabético por título, con el comparador que ya existe, `TaskOrders.POR_TITULO`.
5. Respuesta: `200` con una lista de `TaskResponse` (el mismo DTO que `GET /tasks`, con el mapper que
   ya existe, `TaskMapper.aResponse`). Si nada coincide, `200` con `[]`.
6. Seguridad: igual que el resto de `/tasks` (sin token → `401`). No cambies `SecurityConfig`.

## Dónde

- **Sin DTO ni mapper nuevos**: la respuesta es una lista del `TaskResponse` que ya existe.
- Método nuevo en `TaskService`:
  `public List<Task> buscarPorTitulo(String q) throws TaskValidationException`.
- Endpoint nuevo en `TaskController`: `@GetMapping("/tasks/search")`, con
  `@RequestParam(name = "q", required = false) String q`. El `required = false` es a propósito: así
  el «falta `q`» llega al servicio y sale con el mismo 400 uniforme que el «`q` vacío».
- Hoy `GET /tasks/search` responde `400` con «El parámetro 'id' tiene un valor ilegible»: lo atrapa
  `GET /tasks/{id}`. Con el endpoint nuevo, Spring prefiere la ruta literal `/tasks/search` sin
  importar en qué orden declares los métodos. No escribas un comentario que diga lo contrario.

> **Por qué no se reutiliza `ReportService.buscarPorTitulo`**, que hace casi lo mismo: habría que
> inyectar `ReportService` en `TaskController`, y el slice `TaskControllerTest` (que no puedes tocar)
> dejaría de arrancar. Medido: sus 10 tests fallan con `No qualifying bean of type
> 'com.taskflow.service.ReportService'`. Es la regla «no agregues dependencias nuevas al constructor
> de un controller que ya existe» de la skill `crear-endpoint-taskflow`.

## Tests que deben existir al terminar

Los dos en **clases nuevas** (las que ya existen no se tocan):

- **Unit** `src/test/java/com/taskflow/unit/BusquedaTareasServiceTest.java`, con
  `@Mock TaskRepository` e `@InjectMocks TaskService`:
  - el repositorio devuelve dos tareas en orden **no** alfabético y el servicio las regresa ordenadas
    por título (el test falla si quitas el orden);
  - `"  api "` llama al repositorio con `"api"` (`verify`);
  - `null` y `"   "` lanzan `TaskValidationException` y el repositorio **nunca** se llama.
- **Slice** `src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java`, con
  `@WebMvcTest(TaskController.class)`, `@AutoConfigureMockMvc(addFilters = false)` y `@MockitoBean`
  de `TaskService`, `ProjectService` (el constructor de `TaskController` recibe los dos) y
  `JwtAuthenticationFilter`:
  - `GET /tasks/search?q=api` → `200` y el JSON trae los ids y títulos que devolvió el servicio, en
    ese orden;
  - `GET /tasks/search` sin `q`, con el servicio lanzando `TaskValidationException` → `400` y
    `$.message` = `El parámetro 'q' es obligatorio.`.

## Resultado esperado con la semilla

Con la app arrancada con el perfil `h2` y el token de `ana`:

| Petición | Resultado |
|---|---|
| `GET /tasks/search?q=api` | `200`, ids `[9, 5]`: «Documentar la API con Swagger» y «Optimizar consultas de la API», en ese orden |
| `GET /tasks/search?q=API` | lo mismo: `[9, 5]` |
| `GET /tasks/search?q=zzz` | `200` con `[]` |
| `GET /tasks/search?q=%20%20` | `400` con `message` = `El parámetro 'q' es obligatorio.` |
| `GET /tasks/search` | `400` con el mismo mensaje |
| `GET /tasks/search?q=api` sin token | `401` |

## Restricciones para el agente

- No modifiques, borres ni desactives ningún test existente.
- No toques archivos fuera de `TaskService.java`, `TaskController.java` y las dos clases de test
  nuevas.
- Al terminar, `mvn -q test` tiene que pasar completo.

El pull request del proyecto final lleva además `semana3/`, `.github/skills/verificar-taskflow/casos-search.ps1`
y una línea nueva en `verificar.ps1`. Esos archivos los agregas tú en el proceso (PF-2 a PF-7 de la guía),
no el agente: no cuentan contra esta restricción.


[cost: 0% used · $0.30 left]
````

</details>


---

<sub>9s</sub>

### `view`

**view the file at C:\\Users\\Diana Ivonne\\taskflow-copilot-victoriaruizm\\src\\main\\java\\com\\taskflow\\controller\\TaskController.java.**

`C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\main\java\com\taskflow\controller\TaskController.java`

<details>
<summary>150 lines</summary>

```
package com.taskflow.controller;

import com.taskflow.dto.TaskRequest;
import com.taskflow.dto.TaskResponse;
import com.taskflow.dto.TaskStatusUpdateRequest;
import com.taskflow.exception.ProjectNotFoundException;
import com.taskflow.exception.TaskNotFoundException;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.mapper.TaskMapper;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.service.ProjectService;
import com.taskflow.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * TaskController — la PUERTA HTTP de las tareas: CRUD completo, y la entidad Task NO sale por la
 * puerta: toda firma habla en DTOs (TaskRequest / TaskResponse).
 *
 * Contrato de responsabilidades: el controller traduce HTTP <-> dominio y delega. Además de
 * TaskService, inyecta ProjectService para el cableo Task↔Project (validar que el
 * proyecto exista al crear una tarea bajo su path).
 *
 * La checked TaskValidationException se declara con throws y SUBE al GlobalExceptionHandler (que la
 * mapea a 400). No se atrapa aquí porque tiene un handler global esperándola: una excepción se
 * maneja en la capa que PUEDE hacer algo con ella, y ésa es el advice.
 */
@RestController
@Tag(name = "Tasks", description = "CRUD de tareas: crear bajo un proyecto, leer, reemplazar, cambiar estado y borrar.")
public class TaskController {

    private final TaskService taskService;
    private final ProjectService projectService;

    public TaskController(TaskService taskService, ProjectService projectService) {
        this.taskService = taskService;
        this.projectService = projectService;
    }

    /** GET /tasks — todas o filtradas por ?status= / ?priority=. Devuelve TaskResponse. */
    @Operation(summary = "Lista tareas",
            description = "Todas las tareas, o filtradas por ?status= / ?priority=. Devuelve TaskResponse.")
    @GetMapping("/tasks")
    public List<TaskResponse> getTasks(
            @RequestParam(name = "status", required = false) TaskStatus status,
            @RequestParam(name = "priority", required = false) Priority priority) {
        List<Task> tareas;
        if (status != null) {
            tareas = taskService.porEstado(status);
        } else if (priority != null) {                 // mismo patrón que ?status=
            tareas = taskService.porPrioridad(priority);
        } else {
            tareas = taskService.listar();
        }
        return tareas.stream().map(TaskMapper::aResponse).toList();
    }

    /** GET /tasks/overdue — todas las tareas vencidas, ordenadas por fecha límite ascendente. */
    @Operation(summary = "Lista las tareas vencidas",
            description = "Devuelve las tareas vencidas de todos los proyectos, primero la más antigua.")
    @GetMapping("/tasks/overdue")
    public List<TaskResponse> getOverdueTasks() {
        return taskService.vencidas().stream().map(TaskMapper::aResponse).toList();
    }

    /** GET /tasks/unassigned — todas las tareas sin responsable. */
    @Operation(summary = "Lista las tareas sin responsable",
            description = "Devuelve las tareas sin responsable de todos los proyectos, ordenadas por fecha límite.")
    @GetMapping("/tasks/unassigned")
    public List<TaskResponse> getUnassignedTasks() {
        return taskService.sinResponsable().stream().map(TaskMapper::aResponse).toList();
    }

    /** GET /tasks/search — busca tareas por fragmento del título. */
    @Operation(summary = "Busca tareas por título",
            description = "Devuelve las tareas cuyo título contiene el parámetro q, sin distinguir mayúsculas.")
    @GetMapping("/tasks/search")
    public List<TaskResponse> searchTasks(@RequestParam(name = "q", required = false) String q)
            throws TaskValidationException {
        return taskService.buscarPorTitulo(q).stream().map(TaskMapper::aResponse).toList();
    }

    /** GET /tasks/{id} — 200 con TaskResponse, o 404 uniforme (orElseThrow -> advice). */
    @Operation(summary = "Obtiene una tarea por id",
            description = "200 con el TaskResponse; 404 uniforme si el id no existe.")
    @GetMapping("/tasks/{id:\\d+}")
    public TaskResponse getTaskPorId(@PathVariable("id") Long id) {
        Task task = taskService.buscarPorId(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        return TaskMapper.aResponse(task);
    }

    /**
     * POST /projects/{projectId}/tasks — crea una tarea bajo un proyecto. 201 + header Location
     * apuntando a donde el recurso SE LEE (/tasks/{id}), no a la URL de creación. @Valid dispara Bean
     * Validation (400 si falla). Cableo: si el proyecto no existe -> 404 (ProjectNotFoundException).
     */
    @Operation(summary = "Crea una tarea dentro de un proyecto",
            description = "El proyecto debe existir (404 si no). La tarea nace en estado TODO.")
    @PostMapping("/projects/{projectId}/tasks")
    public ResponseEntity<TaskResponse> createTask(@PathVariable("projectId") Long projectId,
                                                   @Valid @RequestBody TaskRequest request)
            throws TaskValidationException {
        projectService.buscarPorId(projectId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
        Task creada = taskService.crear(request, projectId);
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/tasks/{id}")
                .buildAndExpand(creada.getId())
                .toUri();
        return ResponseEntity.created(location).body(TaskMapper.aResponse(creada));
    }

    /** PUT /tasks/{id} — reemplazo COMPLETO. 200 con TaskResponse; 404 si no existe. */
    @Operation(summary = "Reemplaza una tarea por completo",
            description = "Semántica PUT: conserva id, status y projectId; el resto viene del cuerpo.")
    @PutMapping("/tasks/{id}")
    public TaskResponse updateTask(@PathVariable("id") Long id,
                                   @Valid @RequestBody TaskRequest request)
            throws TaskValidationException {
        Task actualizada = taskService.reemplazar(id, request);
        return TaskMapper.aResponse(actualizada);
    }

    /** DELETE /tasks/{id} — 204 No Content; 404 uniforme si no existe (advice). */
    @Operation(summary = "Borra una tarea",
            description = "204 No Content; 404 uniforme si la tarea no existe.")
    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable("id") Long id) {
        taskService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * PATCH /tasks/{id}/status — cambia SOLO el estado. 200 con TaskResponse; 404 si no existe; y
     * 422 si la regla de estado lo prohíbe (DONE sin assignee), vía TaskStateException.
     */
    @Operation(summary = "Cambia el estado de una tarea",
            description = "TODO/IN_PROGRESS/DONE. Pasar a DONE sin responsable responde 422.")
    @PatchMapping("/tasks/{id}/status")
    public TaskResponse patchStatus(@PathVariable("id") Long id,
                                    @Valid @RequestBody TaskStatusUpdateRequest request) {
        Task actualizada = taskService.cambiarStatus(id, request.status());
        return TaskMapper.aResponse(actualizada);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>9s</sub>

### `view`

**view the file at C:\\Users\\Diana Ivonne\\taskflow-copilot-victoriaruizm\\src\\main\\java\\com\\taskflow\\service\\TaskService.java.**

`C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\main\java\com\taskflow\service\TaskService.java`

<details>
<summary>135 lines</summary>

```
package com.taskflow.service;

import com.taskflow.dto.TaskRequest;
import com.taskflow.exception.TaskNotFoundException;
import com.taskflow.exception.TaskStateException;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.mapper.TaskMapper;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * TaskService — la capa de negocio de las tareas. Orquesta; las reglas viven en Task (título 3-120,
 * projectId obligatorio, dueDate no en el pasado al crear, no DONE sin assignee).
 *
 * Piezas clave:
 *   - crear(...) recibe el projectId del PATH (no un id fijo) y arma la entidad con el TaskMapper
 *     (que pasa por la factory Task.crear).
 *   - reemplazar (PUT), eliminar (DELETE) y cambiarStatus (PATCH); completar(...) DELEGA en
 *     cambiarStatus.
 *   - cambiarStatus TRADUCE la checked TaskValidationException que lanza setStatus a la unchecked
 *     TaskStateException -> el advice la mapea a 422. Sin tocar el dominio.
 *
 * La existencia del proyecto al crear (404) se valida en el controller (contra ProjectService): este
 * service no depende del repositorio de proyectos, y así el filtrado por proyecto vive solo en
 * ProjectService.tareasDe.
 */
@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    /**
     * Crea una tarea a partir del DTO de entrada y el projectId del PATH. El TaskMapper pasa por la
     * factory Task.crear (status=TODO, id=null, regla "dueDate no en el pasado"); el repositorio le
     * asigna el id en save. La checked sube al advice si el título o la fecha no cumplen (-> 400).
     */
    public Task crear(TaskRequest request, Long projectId) throws TaskValidationException {
        Task nueva = TaskMapper.aEntidadNueva(request, projectId);
        return repository.save(nueva);
    }

    /**
     * Reemplazo COMPLETO (PUT): busca la tarea (404 si no existe), y arma una tarea rehidratada con el
     * MISMO id, conservando status y projectId actuales; el resto viene del request. save hace upsert.
     */
    public Task reemplazar(Long id, TaskRequest request) throws TaskValidationException {
        Task actual = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        Task reemplazo = TaskMapper.aReemplazo(id, actual.getStatus(), actual.getProjectId(), request);
        return repository.save(reemplazo);
    }

    /**
     * Elimina una tarea (DELETE): existe -> borra (204 en el controller); no existe -> TaskNotFound
     * -> el advice responde 404. El findById previo hace explícito el "no existe" (vía Optional).
     */
    public void eliminar(Long id) {
        repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        repository.deleteById(id);
    }

    /**
     * Cambia el estado (PATCH): busca la tarea (404 si no existe) y aplica setStatus, que puede lanzar
     * la CHECKED TaskValidationException por la regla "no DONE sin assignee". La CAPTURA y la TRADUCE
     * a la unchecked TaskStateException -> el advice la mapea a 422. El dominio (setStatus) no se toca.
     */
    public Task cambiarStatus(Long id, TaskStatus nuevoStatus) {
        Task task = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        try {
            task.setStatus(nuevoStatus);
        } catch (TaskValidationException e) {
            throw new TaskStateException(e.getMessage());
        }
        return repository.save(task);
    }

    /**
     * Completa una tarea (la pasa a DONE). DELEGA en cambiarStatus(id, DONE): un
     * solo camino para "cambiar de estado", que además hereda la traducción a 422.
     */
    public Task completar(Long id) {
        return cambiarStatus(id, TaskStatus.DONE);
    }

    /**
     * Lista todas las tareas ordenadas con la estrategia POR_URGENCIA (reuso LITERAL de la Strategy de
     * TaskOrders): vencidas primero, luego prioridad HIGH->LOW, luego fecha ascendente (nulls al final).
     */
    public List<Task> listar() {
        return repository.findAll().stream()
                .sorted(TaskOrders.POR_URGENCIA)
                .toList();
    }

    /** Lista únicamente las tareas vencidas, ordenadas por fecha límite ascendente. */
    public List<Task> vencidas() {
        return repository.findAll().stream()
                .filter(Task::estaVencida)
                .sorted(TaskOrders.POR_FECHA)
                .toList();
    }

    /** Lista las tareas sin responsable, ordenadas por fecha límite ascendente. */
    public List<Task> sinResponsable() {
        return repository.findAll().stream()
                .filter(ReportService.SIN_ASIGNAR)
                .sorted(TaskOrders.POR_FECHA)
                .toList();
    }

    /** Busca por fragmento de título sin distinguir mayúsculas y ordena alfabéticamente. */
    public List<Task> buscarPorTitulo(String q) throws TaskValidationException {
        if (q == null || q.strip().isEmpty()) {
            throw new TaskValidationException("El parámetro 'q' es obligatorio.");
        }
        return repository.findByTitleContainingIgnoreCase(q.strip()).stream()
                .sorted(TaskOrders.POR_TITULO)
                .toList();
    }

    /** Filtra las tareas por estado (?status=). '==' entre enums es seguro. */
    public List<Task> porEstado(TaskStatus status) {
        return repository.findAll().stream()
                .filter(t -> t.getStatus() == status)
                .toList();
    }

    /** Busca una tarea por id: delega en el repositorio y deja subir el Optional TAL CUAL. */
    public Optional<Task> buscarPorId(Long id) {
        return repository.findById(id);
    }

    /** Filtro por prioridad (?priority=): MISMO patrón que porEstado. */
    public List<Task> porPrioridad(Priority priority) {
        return repository.findAll().stream()
                .filter(t -> t.getPriority() == priority)
                .toList();
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>9s</sub>

### `view`

**view the file at C:\\Users\\Diana Ivonne\\taskflow-copilot-victoriaruizm\\src\\test\\java\\com\\taskflow\\slice\\BusquedaTareasControllerTest.java.**

`C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\slice\BusquedaTareasControllerTest.java`

<details>
<summary>61 lines</summary>

```
package com.taskflow.slice;

import com.taskflow.controller.TaskController;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.security.JwtAuthenticationFilter;
import com.taskflow.service.ProjectService;
import com.taskflow.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas web del contrato HTTP de búsqueda de tareas. */
@WebMvcTest(TaskController.class)
@AutoConfigureMockMvc(addFilters = false)
class BusquedaTareasControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void buscarTareas_conCoincidencias_devuelve200ConIdsYTitulosEnOrden() throws Exception {
        when(taskService.buscarPorTitulo("api")).thenReturn(List.of(
                tarea(9L, "Documentar la API con Swagger"),
                tarea(5L, "Optimizar consultas de la API")));

        mockMvc.perform(get("/tasks/search").param("q", "api"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(9))
                .andExpect(jsonPath("$[0].title").value("Documentar la API con Swagger"))
                .andExpect(jsonPath("$[1].id").value(5))
                .andExpect(jsonPath("$[1].title").value("Optimizar consultas de la API"));
    }

    @Test
    void buscarTareas_sinParametro_devuelve400ConMensajeUniforme() throws Exception {
        when(taskService.buscarPorTitulo(null))
                .thenThrow(new TaskValidationException("El parámetro 'q' es obligatorio."));

        mockMvc.perform(get("/tasks/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El parámetro 'q' es obligatorio."));
    }

    private Task tarea(Long id, String title) {
        try {
            return new Task(id, title, "Descripción", TaskStatus.TODO, Priority.MED, 1L, null, null);
        } catch (TaskValidationException e) {
            throw new IllegalStateException("dato de prueba inválido", e);
        }
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>9s</sub>

### `view`

**view the file at C:\\Users\\Diana Ivonne\\taskflow-copilot-victoriaruizm\\src\\test\\java\\com\\taskflow\\unit\\BusquedaTareasServiceTest.java.**

`C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java`

<details>
<summary>54 lines</summary>

```
package com.taskflow.unit;

import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.TaskRepository;
import com.taskflow.service.TaskService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas unitarias de la búsqueda de tareas por título. */
@ExtendWith(MockitoExtension.class)
class BusquedaTareasServiceTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskService service;

    @Test
    void buscarPorTitulo_ordenaAlfabeticamente() throws TaskValidationException {
        Task zebra = tarea(1L, "Zebra documenta la API");
        Task api = tarea(2L, "Documentar la API");
        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of(zebra, api));

        List<Task> resultado = service.buscarPorTitulo("api");

        assertEquals(List.of(2L, 1L), resultado.stream().map(Task::getId).toList());
    }

    @Test
    void buscarPorTitulo_recortaConsultaAntesDeLlamarAlRepositorio() throws TaskValidationException {
        when(repository.findByTitleContainingIgnoreCase("api")).thenReturn(List.of());

        service.buscarPorTitulo("  api ");

        verify(repository).findByTitleContainingIgnoreCase("api");
    }

    @Test
    void buscarPorTitulo_nulo_lanzaValidacionYNoConsulta() {
        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo(null));

        verify(repository, never()).findByTitleContainingIgnoreCase(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void buscarPorTitulo_vacio_lanzaValidacionYNoConsulta() {
        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo("   "));

        verify(repository, never()).findByTitleContainingIgnoreCase(org.mockito.ArgumentMatchers.anyString());
    }

    private Task tarea(Long id, String title) throws TaskValidationException {
        return new Task(id, title, "Descripción", TaskStatus.TODO, Priority.MED, 1L, null, null);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>9s</sub>

### `view`

**view the file at C:\\Users\\Diana Ivonne\\taskflow-copilot-victoriaruizm\\src\\main\\java\\com\\taskflow\\repository\\TaskRepository.java.**

`C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\main\java\com\taskflow\repository\TaskRepository.java`

<details>
<summary>34 lines</summary>

```
package com.taskflow.repository;

import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * TaskRepository — extiende JpaRepository&lt;Task, Long&gt;: save/findById/findAll/deleteById VIENEN
 * GRATIS (+ count/existsById/etc.). NO se implementa nadie: un PROXY de runtime lo hace (la misma
 * "magia" de la inyección de dependencias).
 *
 * La paga de programar contra una interfaz: TaskService/ReportService dependen de ESTE contrato, y
 * sus firmas (Optional&lt;Task&gt; findById, void deleteById) son las de Spring Data. Si cambiara la
 * implementación, el servicio no se tocaría: depende de la interfaz, no de JPA.
 *
 * DERIVED QUERIES: el NOMBRE del método es la query. Gramática findBy + propiedad + And/Not/
 * Containing/IgnoreCase/OrderBy, y countBy. Se validan AL ARRANCAR: un nombre con una propiedad que
 * no existe (p.ej. findByEstado) lanza QueryCreationException y la app NO levanta — error de arranque,
 * no de runtime. Estas seis se prueban en TaskRepositoryTest (@DataJpaTest).
 */
public interface TaskRepository extends JpaRepository<Task, Long> {

    /** Tareas en un estado dado (hoy la usan los tests; queda para vistas por estado). */
    List<Task> findByStatus(TaskStatus status);

    /** Tareas de un proyecto (por la columna project_id). La consume ProjectService.tareasDe. */
    List<Task> findByProjectId(Long projectId);

    /** Combina dos criterios con And: tareas de un asignado en un estado. */
    List<Task> findByAssigneeIdAndStatus(Long assigneeId, TaskStatus status);

    /** LIKE case-insensitive: título que CONTIENE el fragmento (la BD hace el filtrado). */
    List<Task> findByTitleContainingIgnoreCase(String fragment);

    /** El complemento de findByStatus: todas MENOS las de ese estado (Not). Sirve a "pendientes". */
    List<Task> findByStatusNot(TaskStatus status);

    /** Cuenta en la BD (no trae filas para contarlas): conteo por estado. */
    long countByStatus(TaskStatus status);
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>9s</sub>

### `rg`

**class TaskOrders|POR\_TITULO|class GlobalExceptionHandler|@ExceptionHandler\\(TaskValidationException**

`"class TaskOrders|POR_TITULO|class GlobalExceptionHandler|@ExceptionHandler\(TaskValidationException" (src\main\java)`

<details>
<summary>36 matches</summary>

```
[grep content: 16 matches across 3 file(s) under C:/Users/Diana Ivonne/taskflow-copilot-victoriaruizm/src/main/java/com/taskflow; delimited groups]

service/TaskService.java (1 match(es)):
  129:                 .sorted(TaskOrders.POR_TITULO)
  130-                 .toList();
  131-     }
  132- 
  133-     /** Filtra las tareas por estado (?status=). '==' entre enums es seguro. */
  134-     public List<Task> porEstado(TaskStatus status) {

advice/GlobalExceptionHandler.java (2 match(es)):
  42: public class GlobalExceptionHandler {
  43- 
  44-     /** 404 — recurso inexistente. Un solo handler para las dos excepciones de "no encontrado". */
  45-     @ExceptionHandler({TaskNotFoundException.class, ProjectNotFoundException.class})
  46-     public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException ex) {
  47-         return construir(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
  55:     @ExceptionHandler(TaskValidationException.class)
  56-     public ResponseEntity<ErrorResponse> handleTaskValidation(TaskValidationException ex) {
  57-         return construir(HttpStatus.BAD_REQUEST, ex.getMessage(), List.of());
  58-     }
  59- 
  60-     /**

service/TaskOrders.java (13 match(es)):
  19: public final class TaskOrders {
  20- 
  21-     private TaskOrders() {
  22-         // no instanciable: es un catálogo de constantes
  23-     }
  24- 
  33:     /** POR_TITULO — orden alfabético por título, sin distinguir mayúsculas/minúsculas. */
  34:     public static final Comparator<Task> POR_TITULO =
  35-             Comparator.comparing(Task::getTitle, String.CASE_INSENSITIVE_ORDER);
  36- 
  37-     /**
  38-      * POR_URGENCIA — la estrategia compuesta, encadenando comparing/thenComparing:
  39-      *   1) las VENCIDAS primero (estaVencida() == true antes que false),

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>16s</sub>

### `rg`

**searchTasks|buscarPorTitulo|buscarTareas\_conCoincidencias|buscarTareas\_sinParametro|buscarPorTitulo\_ordenaAlfabeticamente|buscarPorTitulo\_recortaConsultaAntes|buscarPorTitulo\_nulo|buscarPorTitulo\_vacio**

`"searchTasks|buscarPorTitulo|buscarTareas_conCoincidencias|buscarTareas_sinParametro|buscarPorTitulo_ordenaAlfabeticamente|buscarPorTitulo_recortaConsultaAntes|buscarPorTitulo_nulo|buscarPorTitulo_vacio" (src\main\java\com\taskflow\controller\TaskController.java, src\main\java\com\taskflow\service\TaskService.java, src\test\java\com\taskflow\slice\BusquedaTareasControllerTest.java, src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java)`

<details>
<summary>16 matches</summary>

```
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java:34:    void buscarPorTitulo_ordenaAlfabeticamente() throws TaskValidationException {
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java:39:        List<Task> resultado = service.buscarPorTitulo("api");
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java:45:    void buscarPorTitulo_recortaConsultaAntesDeLlamarAlRepositorio() throws TaskValidationException {
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java:48:        service.buscarPorTitulo("  api ");
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java:54:    void buscarPorTitulo_nulo_lanzaValidacionYNoConsulta() {
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java:55:        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo(null));
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java:61:    void buscarPorTitulo_vacio_lanzaValidacionYNoConsulta() {
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\unit\BusquedaTareasServiceTest.java:62:        assertThrows(TaskValidationException.class, () -> service.buscarPorTitulo("   "));
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\slice\BusquedaTareasControllerTest.java:43:    void buscarTareas_conCoincidencias_devuelve200ConIdsYTitulosEnOrden() throws Exception {
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\slice\BusquedaTareasControllerTest.java:44:        when(taskService.buscarPorTitulo("api")).thenReturn(List.of(
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\slice\BusquedaTareasControllerTest.java:57:    void buscarTareas_sinParametro_devuelve400ConMensajeUniforme() throws Exception {
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\test\java\com\taskflow\slice\BusquedaTareasControllerTest.java:58:        when(taskService.buscarPorTitulo(null))
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\main\java\com\taskflow\service\TaskService.java:124:    public List<Task> buscarPorTitulo(String q) throws TaskValidationException {
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\main\java\com\taskflow\controller\TaskController.java:95:    public List<TaskResponse> searchTasks(@RequestParam(name = "q", required = false) String q)
C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm\src\main\java\com\taskflow\controller\TaskController.java:97:        return taskService.buscarPorTitulo(q).stream().map(TaskMapper::aResponse).toList();

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>21s</sub>

### Copilot

| # | Gravedad | Archivo:línea | Punto de la checklist | Qué pasa | Qué harías |
|---|---|---|---|---|---|
| 1 | Sugerencia | `src/test/java/com/taskflow/slice/BusquedaTareasControllerTest.java:43-67` | Tests que prueban algo | Los tests requeridos en la especificación están presentes, pero no se comprueban todos los resultados de la tabla de aceptación: `q=API`, resultados vacíos (`q=zzz`), espacios en blanco a través del endpoint y acceso sin token (`401`). | Añadir pruebas para esos casos; el test slice actual desactiva los filtros. |

Casos sin test: `q=API` devuelve los mismos resultados; `q=zzz` devuelve `[]`; `q=%20%20` responde `400` con el mensaje uniforme en HTTP; sin token responde `401`.

Veredicto: CAMBIOS PEDIDOS

---

<sub>Generated by [GitHub Copilot CLI](https://github.com/features/copilot/cli)</sub>
