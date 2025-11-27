package pe.edu.cibertec.tareas_api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pe.edu.cibertec.tareas_api.model.Proyecto;
import pe.edu.cibertec.tareas_api.model.Usuario;
import pe.edu.cibertec.tareas_api.repository.ProyectoRepository;
import pe.edu.cibertec.tareas_api.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class ProyectoServiceTest {

    @Mock
    private ProyectoRepository proyectoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ProyectoService proyectoService;

    private Usuario crearUsuarioActivo() {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Sashi Martinez");
        u.setEmail("sashi@gmail.com");
        u.setRol("ADMIN");
        u.setActivo(true);
        return u;
    }

    private Proyecto crearProyecto() {
        Proyecto p = new Proyecto();
        p.setId(1L);
        p.setNombre("Sistema de Ventas");
        p.setDescripcion("Proyecto de prueba");
        p.setFechaInicio(LocalDate.of(2025, 1, 10));
        p.setFechaFin(LocalDate.of(2025, 4, 10));

        Usuario u = crearUsuarioActivo();
        p.setUsuario(u);
        p.setActivo(true);

        return p;
    }

    @Test
    void listarTodos() {
        Proyecto p = crearProyecto();
        when(proyectoRepository.findAll()).thenReturn(List.of(p));

        List<Proyecto> resultado = proyectoService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(proyectoRepository, times(1)).findAll();
    }

    @Test
    void buscarPorId_Exitoso() {
        Proyecto p = crearProyecto();
        when(proyectoRepository.findById(1L)).thenReturn(Optional.of(p));

        Optional<Proyecto> resultado = proyectoService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Sistema de Ventas", resultado.get().getNombre());
    }

    @Test
    void crear_Exitoso() {
        Proyecto p = crearProyecto();
        Usuario u = p.getUsuario();

        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(u));
        when(proyectoRepository.save(any(Proyecto.class))).thenAnswer(i -> i.getArgument(0));

        Proyecto resultado = proyectoService.crear(p);

        assertNotNull(resultado);
        assertEquals(u, resultado.getUsuario());
        verify(proyectoRepository).save(p);
    }

    @Test
    void crear_FechaInvalida() {
        Usuario u = crearUsuarioActivo();

        Proyecto p = new Proyecto();
        p.setFechaInicio(LocalDate.of(2025, 5, 10));
        p.setFechaFin(LocalDate.of(2025, 5, 1)); // inválida
        p.setUsuario(u);
        p.setActivo(true);



        assertThrows(RuntimeException.class, () -> proyectoService.crear(p));
    }
}
