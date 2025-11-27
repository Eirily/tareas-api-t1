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

import pe.edu.cibertec.tareas_api.model.Usuario;
import pe.edu.cibertec.tareas_api.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario crearUsuario() {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Sashi");
        u.setEmail("sashi@gmail.com");
        u.setRol("USER");
        u.setActivo(true);
        return u;
    }

    @Test
    void listarTodos() {
        Usuario u = crearUsuario();
        when(usuarioRepository.findAll()).thenReturn(List.of(u));

        List<Usuario> resultado = usuarioService.listarTodos();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(usuarioRepository).findAll();
    }

    @Test
    void buscarPorId_Exitoso() {
        Usuario u = crearUsuario();
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(u));

        Optional<Usuario> resultado = usuarioService.buscarPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Sashi", resultado.get().getNombre());
    }

    @Test
    void crear_Exitoso() {
        Usuario u = crearUsuario();
        when(usuarioRepository.save(u)).thenReturn(u);

        Usuario resultado = usuarioService.crear(u);

        assertNotNull(resultado);
        assertEquals("Sashi", resultado.getNombre());
        verify(usuarioRepository).save(u);
    }
}
