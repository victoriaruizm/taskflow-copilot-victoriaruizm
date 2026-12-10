# Proyecto final · Semana 3 · GitHub Copilot

**Alumno:** `Victoria Ruiz Morales` · **Usuario de GitHub:** `victoriaruizm`

## 1. Qué construí

| | Feature | Especificación |
|---|---|---|
| [x] | `GET /tasks/search?q=` — buscar tareas por título | [`specs/search.md`](../specs/search.md) |

## 2. El pull request

- **URL del PR (mergeado):** ` https://github.com/victoriaruizm/taskflow-copilot-victoriaruizm/pull/6`
- **Commit del merge en `main`:** `d34a20b (HEAD -> main, origin/main, origin/HEAD) Merge pull request #6 from victoriaruizm/feature/search`
- **Comentarios de Copilot code review:** `0`

## 3. Cómo lo hice

| Paso | Qué hice | Evidencia |
|---|---|---|
| Rama y spec | `git switch -c feature/search` y copié la spec a `specs/` | `git log --oneline main..feature/search` (antes del merge) |
| Implementación | `copilot -p "/crear-endpoint-taskflow …"` con `gpt-6-luna` | `semana3/sesion-implementacion.md` (tiene la línea `Skill "crear-endpoint-taskflow" loaded successfully`) |
| Revisión | agente `revisor` sobre `semana3/proyecto-final.diff` | `semana3/revision.md` (termina con `Veredicto:`) |
| Tests | `mvn test` en verde | `Tests run: 87, Failures: 0, Errors: 0, Skipped: 0` |
| Comprobación REST | `verificar.ps1` con `casos-search.ps1` | sección 5 de este documento |
| Code review | Copilot en el PR | la pestaña *Files changed* del PR |

## 4. Qué hizo el agente y qué corregí yo

| # | Qué hizo mal el agente (archivo) | Quién lo detectó | Cómo quedó corregido |
|---|---|---|---|
| 1 | `Faltaban pruebas de aceptación para q=API, resultados vacíos (q=zzz), q con espacios y acceso sin token (401) — BusquedaTareasControllerTest.java.` | `El agente revisor, hallazgo #1 en revision.md.` | `Lo corrigió el agente tras un prompt de corrección: agregó esos casos y ajustó la configuración de seguridad del test. La primera configuración hizo fallar las 6 pruebas del slice; después ajustó el filtro y la suite pasó. Evidencia en correccion-revision.md. ` |

**Lo que el agente hizo bien a la primera** (una o dos líneas): `Implementó la búsqueda en el servicio y el endpoint, incluyendo recorte y validación de q, consulta al repositorio existente y orden alfabético. También creó las pruebas unitarias y los casos básicos del controlador; el revisor pidió completar los casos adicionales de aceptación.`

## 5. Comprobaciones REST

```text
Repositorio: C:\Users\Diana Ivonne\taskflow-copilot-victoriaruizm
URL de la app: http://127.0.0.1:8080
Empaquetando con Maven (mvn -q package -DskipTests), tarda unos segundos...
App arrancando (PID 28556). Esperando a que /info responda...
App lista en 19 s.
[OK]    GET /tasks/overdue devuelve solo la tarea 7
[OK]    GET /tasks/unassigned devuelve las tareas 4 y 6
[OK]    GET /projects/1/summary
[OK]    GET /projects/2/summary
[OK]    GET /projects/3/summary
[OK]    GET /projects/99/summary responde 404
[OK]    GET /projects/1/summary sin token responde 401
[OK]    GET /tasks/search?q=api devuelve 9 y 5, en ese orden
[OK]    GET /tasks/search?q=API devuelve lo mismo (no distingue mayúsculas)
[OK]    GET /tasks/search?q=zzz devuelve 200 con []
[OK]    GET /tasks/search?q=(espacios) responde 400 con el mensaje de la spec
[OK]    GET /tasks/search sin q responde 400 con el mensaje de la spec
[OK]    GET /tasks/search sin token responde 401
App detenida (PID 28556).
[OK]    App apagada: el puerto 8080 ya no responde
RESULTADO: 14/14 OK
```

## 6. Créditos de la semana

| Qué | AI credits |
|---|---|
| Usados en diciembre según github.com (incluye semanas anteriores si usaste Copilot antes) | `314` |
| Implementación con la skill (`AI Credits` del PF-2) | `0.88` |
| Revisión del `revisor` (`AI Credits` del PF-3) | `0.43` |
| Correcciones del PF-4 y del PF-6, si hubo (`AI Credits`) | `0` |
