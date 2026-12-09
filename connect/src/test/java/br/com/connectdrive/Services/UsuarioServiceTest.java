package br.com.connectdrive.Services;

import br.com.connectdrive.domain.VOs.Cpf;
import br.com.connectdrive.domain.entities.Aluno;
import br.com.connectdrive.exceptions.UserNotFound;
import br.com.connectdrive.mapper.UsuarioMapper;
import br.com.connectdrive.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {
    @Mock
    private UsuarioRepository repository;

    @Mock
    private UsuarioMapper mapper;

    @InjectMocks
    private UsuarioService service;

    @Test
    void deveLancarExcecaoEspecificaNasConsultasSemResultado() {
        assertThrows(UserNotFound.class, () -> service.findById(1L));
        assertThrows(UserNotFound.class, () -> service.findByCpf( new Cpf( "52998224725" ) ));
        assertThrows(UserNotFound.class, () -> service.findByEmail("teste@example.com"));
        verifyNoInteractions(mapper);
    }

    @Test
    void naoDeveExcluirUsuarioInexistente() {
        assertThrows(UserNotFound.class, () -> service.deleteById(1L));
        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void deveExcluirUsuarioExistente() {
        when(repository.existsById(1L)).thenReturn(true);
        service.deleteById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void deveEncaminharUsuarioExistenteAoMapper() {
        Aluno usuario = new Aluno();
        when(repository.findById(1L)).thenReturn(Optional.of(usuario));
        service.findById(1L);
        verify(mapper).toOptionalDTO(Optional.of(usuario));
    }
}
