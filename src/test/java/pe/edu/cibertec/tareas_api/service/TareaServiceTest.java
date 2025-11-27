package pe.edu.cibertec.tareas_api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pe.edu.cibertec.tareas_api.model.Tarea;
import pe.edu.cibertec.tareas_api.model.Proyecto;
import pe.edu.cibertec.tareas_api.repository.TareaRepository;
import pe.edu.cibertec.tareas_api.repository.ProyectoRepository;

@ExtendWith(MockitoExtension.class)
class TareaServiceTest {

    @Mock
    private TareaRepository tareaRepository;

    @Mock
    private ProyectoRepository proyectoRepository;

    @InjectMocks
    private TareaService tareaService;

    private Proyecto crearProyectoActivo() {
        Proyecto p = new Proyecto();
        p.setId(1L);
        p.setNombre("Inventario");
        p.setActivo(true);
        return p;
    }

    private Tarea crearTarea() {
        Tarea t = new Tarea();
        t.setId(1L);
        t.setTitulo("Implementar módulo");
        t.setDescripcion("Tarea prueba");
        t.setEstado("PENDIENTE");
        t.setPrioridad("ALTA");
        return t;
    }

    @Test
    void listarTodos() {
        Tarea t = crearTarea();
        when(tareaRepository.findAll()).thenReturn(List.of(t));

        List<Tarea> resultado = tareaService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(tareaRepository).findAll();
    }

    @Test
    void crear_Exitoso() {
        Proyecto proyecto = crearProyectoActivo();
        Tarea tarea = crearTarea();
        tarea.setProyecto(proyecto);

        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyecto));
        when(tareaRepository.save(any(Tarea.class))).thenAnswer(inv -> inv.getArgument(0));

        Tarea resultado = tareaService.crear(tarea);

        assertNotNull(resultado);
        assertEquals("PENDIENTE", resultado.getEstado());
        assertEquals(proyecto, resultado.getProyecto());
        verify(tareaRepository).save(tarea);
    }

    @Test
    void crear_EstadoInvalido() {
        Proyecto proyecto = crearProyectoActivo();
        Tarea tarea = crearTarea();
        tarea.setEstado("INVALIDO");
        tarea.setProyecto(proyecto);



        assertThrows(RuntimeException.class, () -> tareaService.crear(tarea));
    }

    @Test
    void crear_PrioridadInvalida() {
        Proyecto proyecto = crearProyectoActivo();
        Tarea tarea = crearTarea();
        tarea.setPrioridad("ERROR");
        tarea.setProyecto(proyecto);



        assertThrows(RuntimeException.class, () -> tareaService.crear(tarea));
    }

    @Test
    void crear_ProyectoInactivo() {
        Proyecto proyecto = crearProyectoActivo();
        proyecto.setActivo(false);

        Tarea tarea = crearTarea();
        tarea.setProyecto(proyecto);

        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(proyecto));

        assertThrows(RuntimeException.class, () -> tareaService.crear(tarea));
    }
}
