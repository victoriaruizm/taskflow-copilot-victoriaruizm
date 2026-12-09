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
