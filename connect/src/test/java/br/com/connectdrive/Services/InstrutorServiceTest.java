package br.com.connectdrive.Services;

import br.com.connectdrive.domain.VOs.Cpf;
import br.com.connectdrive.domain.VOs.Endereco;
import br.com.connectdrive.domain.entities.Instrutor;
import br.com.connectdrive.dto.req.EnderecoRequestDTO;
import br.com.connectdrive.dto.req.InstrutorRequestDTO;
import br.com.connectdrive.enums.CategoriaCNH;
import br.com.connectdrive.enums.Sexo;
import br.com.connectdrive.enums.UF;
import br.com.connectdrive.mapper.InstrutorMapper;
import br.com.connectdrive.repository.InstrutorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InstrutorServiceTest {

    @Mock
    private InstrutorRepository repository;

    @Mock
    private InstrutorMapper mapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ViaCepService viaCepService;

    @InjectMocks
    private InstrutorService service;

    @Test
    void deveSalvarInstrutorQuandoDadosForemValidos() {
        InstrutorRequestDTO dto = criarRequestValido();
        Instrutor instrutor = new Instrutor();
        Endereco endereco = criarEnderecoValido();

        when(mapper.toEntity(dto)).thenReturn(instrutor);
        when(passwordEncoder.encode("SenhaTeste123!")).thenReturn("hash-falso");
        when(viaCepService.consultarCep("01001000")).thenReturn(endereco);

        service.salvarInstrutor(dto);

        assertEquals("hash-falso", instrutor.getSenha());
        verify(mapper).toEntity(dto);
        verify(viaCepService).consultarCep("01001000");
        verify(repository).save(instrutor);
    }

    @Test
    void deveLancarExcecaoSemSalvarQuandoMapeamentoFalhar() {
        InstrutorRequestDTO dto = criarRequestValido();

        IllegalStateException erro = new IllegalStateException("Falha no mapeamento");
        when(mapper.toEntity(dto)).thenThrow(erro);

        IllegalStateException excecao = assertThrows(
                IllegalStateException.class,
                () -> service.salvarInstrutor(dto)
        );

        assertSame(erro, excecao);
        verify(repository, never()).save(any(Instrutor.class));
    }

    @Test
    void deveLancarExcecaoQuandoPersistenciaFalhar() {
        InstrutorRequestDTO dto = criarRequestValido();
        Instrutor instrutor = new Instrutor();
        Endereco endereco = criarEnderecoValido();

        when(mapper.toEntity(dto)).thenReturn(instrutor);
        when(viaCepService.consultarCep("01001000")).thenReturn(endereco);

        IllegalStateException erro = new IllegalStateException("Falha na persistência");
        when(repository.save(instrutor)).thenThrow(erro);

        IllegalStateException excecao = assertThrows(
                IllegalStateException.class,
                () -> service.salvarInstrutor(dto)
        );

        assertSame(erro, excecao);
        verify(repository).save(instrutor);
    }

    private Endereco criarEnderecoValido() {
        return new Endereco(
                "01001000",
                "Praça da Sé",
                "lado ímpar",
                "01",
                "Sé",
                UF.SP,
                "São Paulo"
        );
    }

    private InstrutorRequestDTO criarRequestValido() {
        return new InstrutorRequestDTO(
                "Instrutor de Teste",
                new Cpf("52998224725"),
                LocalDate.of(1990, 5, 20),
                Sexo.MASCULINO,
                "instrutor@example.com",
                "SenhaTeste123!",
                "61999990000",
                new EnderecoRequestDTO("01001000", "01"),
                null,
                "12345678901",
                CategoriaCNH.B,
                "Fiat Argo",
                "ABC1D23",
                new BigDecimal("100.00"),
                "Instrutor de direção",
                5
        );
    }
}
