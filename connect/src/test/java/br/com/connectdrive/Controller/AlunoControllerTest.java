package br.com.connectdrive.Controller;

import br.com.connectdrive.Services.AlunoService;
import br.com.connectdrive.domain.VOs.Cpf;
import br.com.connectdrive.domain.VOs.Endereco;
import br.com.connectdrive.dto.req.AlunoRequestDTO;
import br.com.connectdrive.dto.req.EnderecoRequestDTO;
import br.com.connectdrive.dto.resp.AlunoResponseDTO;
import br.com.connectdrive.enums.CategoriaPretendido;
import br.com.connectdrive.enums.Sexo;
import br.com.connectdrive.enums.UF;
import br.com.connectdrive.exceptions.UserNotFound;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AlunoController.class)
class AlunoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AlunoService alunoService;

    @Test
    void deveCriarAlunoERetornar201() throws Exception {
        mockMvc.perform(post("/aluno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Aluno de Teste",
                                  "cpf": "52998224725",
                                  "dataNasc": "2000-01-15",
                                  "sexo": "MASCULINO",
                                  "email": "aluno@example.com",
                                  "senha": "SenhaTeste123!",
                                  "telefone": "61999990000",
                                  "enderecoRequestDTO": {
                                    "cep" : "01001000",
                                    "numero" : "01"
                                  },
                                  "fotoUrl": null,
                                  "categoriaPretendida": "B"
                                }
                                """))
                .andExpect(status().isCreated());

        verify(alunoService).criarAluno(criarRequestValido());
    }

    @Test
    void deveBuscarAlunoPorMatriculaERetornar200() throws Exception {
        when(alunoService.findByMatricula("ABC12345678"))
                .thenReturn(Optional.of(criarResponse()));

        mockMvc.perform(get("/aluno/matricula/ABC12345678"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Aluno de Teste"))
                .andExpect(jsonPath("$.matricula").value("ABC12345678"))
                .andExpect(jsonPath("$.categoriaPretendido").value("A"))
                .andExpect(jsonPath("$.endereco.cidade").value("Distrito Federal"))
                .andExpect(jsonPath("$.endereco.uf").value("DF"))
                .andExpect(jsonPath("$.endereco.cep").value("70000000"));

        verify(alunoService).findByMatricula("ABC12345678");
    }

    @Test
    void deveRetornar404QuandoMatriculaNaoForEncontrada() throws Exception {
        when(alunoService.findByMatricula("NAOEXISTE"))
                .thenThrow(new UserNotFound("Aluno não encontrado para a matrícula informada."));

        mockMvc.perform(get("/aluno/matricula/NAOEXISTE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("USUARIO_NAO_ENCONTRADO"))
                .andExpect(jsonPath("$.mensagem").value("Aluno não encontrado para a matrícula informada."))
                .andExpect(jsonPath("$.timestamp").isString());
    }

    @Test
    void deveListarAlunosPorCategoriaERetornar200() throws Exception {
        when(alunoService.findByCategoriaPretendida(CategoriaPretendido.B))
                .thenReturn(List.of(criarResponse()));

        mockMvc.perform(get("/aluno/categoria/B"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].matricula").value("ABC12345678"))
                .andExpect(jsonPath("$[0].categoriaPretendido").value("A"))
                .andExpect(jsonPath("$[0].endereco.cidade").value("Distrito Federal"))
                .andExpect(jsonPath("$[0].endereco.uf").value("DF"))
                .andExpect(jsonPath("$[0].endereco.cep").value("70000000"));
    }

    @Test
    void deveRetornar400QuandoCategoriaForInvalida() throws Exception {
        mockMvc.perform(get("/aluno/categoria/INVALIDA"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(alunoService);
    }

    @Test
    void deveRejeitarCategoriaInvalidaNoCadastroDeAluno() throws Exception {
        mockMvc.perform(post("/aluno")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoriaPretendida": "INVALIDA"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REQUISICAO_INVALIDA"))
                .andExpect(jsonPath("$.mensagem").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isString());

        verifyNoInteractions(alunoService);
    }

    private AlunoRequestDTO criarRequestValido() {
        return new AlunoRequestDTO(
                "Aluno de Teste",
                new Cpf("52998224725"),
                LocalDate.of(2000, 1, 15),
                Sexo.MASCULINO,
                "aluno@example.com",
                "SenhaTeste123!",
                "61999990000",
                new EnderecoRequestDTO(
                        "01001000", "01" ),
                null,
                CategoriaPretendido.B
        );
    }

    private AlunoResponseDTO criarResponse() {
        return new AlunoResponseDTO(
                "Aluno de Teste",
                LocalDate.of(2000, 1, 15),
                Sexo.MASCULINO,
                "61999990000",
                new Endereco(
                        "70000000",
                        "Rua de Teste",
                        "Complemento",
                        "Centro",
                        "Brasília",
                        UF.DF,
                        "Distrito Federal"
                ),
                null,
                "ABC12345678",
                CategoriaPretendido.A);
    }
}
