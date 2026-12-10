package br.com.connectdrive.Services;

import br.com.connectdrive.domain.VOs.Cpf;
import br.com.connectdrive.dto.req.LoginRequestDTO;
import br.com.connectdrive.dto.resp.LoginResponseDTO;
import br.com.connectdrive.domain.entities.Aluno;
import br.com.connectdrive.domain.entities.Instrutor;
import br.com.connectdrive.enums.TipoUsuario;
import br.com.connectdrive.exceptions.CredenciaisInvalidasException;
import br.com.connectdrive.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    public static final Cpf CPF = new Cpf("50934442860");
    private static final String SENHA = "SenhaTeste123!";
    private static final String HASH = "hash-do-banco";

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void deveAutenticarAlunoQuandoCpfESenhaEstiveremCorretos() {
        Aluno aluno = new Aluno();
        aluno.setId(1L);
        aluno.setNome("Aluno de Teste");
        aluno.setSenha(HASH);

        when(usuarioRepository.findByCpf(CPF)).thenReturn(Optional.of(aluno));
        when(passwordEncoder.matches(SENHA, HASH)).thenReturn(true);

        LoginResponseDTO resposta = authService.login(new LoginRequestDTO(CPF, SENHA));

        assertEquals(1L, resposta.id());
        assertEquals("Aluno de Teste", resposta.nome());
        assertEquals(TipoUsuario.ALUNO, resposta.tipo());
    }

    @Test
    void deveAutenticarInstrutorQuandoCpfESenhaEstiveremCorretos() {
        Instrutor instrutor = new Instrutor();
        instrutor.setId(2L);
        instrutor.setNome("Instrutor de Teste");
        instrutor.setSenha(HASH);

        when(usuarioRepository.findByCpf(CPF)).thenReturn(Optional.of(instrutor));
        when(passwordEncoder.matches(SENHA, HASH)).thenReturn(true);

        LoginResponseDTO resposta = authService.login(new LoginRequestDTO(CPF, SENHA));

        assertEquals(2L, resposta.id());
        assertEquals(TipoUsuario.INSTRUTOR, resposta.tipo());
    }

    @Test
    void deveLancarExcecaoQuandoSenhaEstiverErrada() {
        Aluno aluno = new Aluno();
        aluno.setSenha(HASH);

        when(usuarioRepository.findByCpf(CPF)).thenReturn(Optional.of(aluno));
        when(passwordEncoder.matches("senha-errada", HASH)).thenReturn(false);

        assertThrows(
                CredenciaisInvalidasException.class,
                () -> authService.login(new LoginRequestDTO(CPF, "senha-errada"))
        );
    }

    @Test
    void deveLancarExcecaoQuandoCpfNaoExistir() {
        when(usuarioRepository.findByCpf(CPF)).thenReturn(Optional.empty());

        assertThrows(
                CredenciaisInvalidasException.class,
                () -> authService.login(new LoginRequestDTO(CPF, SENHA))
        );

        verifyNoInteractions(passwordEncoder);
    }
}