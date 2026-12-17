package br.com.connectdrive.Controller;

import br.com.connectdrive.Services.InstrutorService;
import br.com.connectdrive.domain.VOs.Cpf;
import br.com.connectdrive.domain.VOs.Endereco;
import br.com.connectdrive.dto.req.EnderecoRequestDTO;
import br.com.connectdrive.dto.req.InstrutorRequestDTO;
import br.com.connectdrive.dto.resp.InstrutorResponseDTO;
import br.com.connectdrive.enums.CategoriaCNH;
import br.com.connectdrive.enums.Sexo;
import br.com.connectdrive.enums.UF;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InstrutorController.class)
class InstrutorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InstrutorService instrutorService;

    @Test
    void deveSalvarInstrutorERetornar201() throws Exception {
        mockMvc.perform(post("/instrutor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "nome": "Instrutor de Teste",
                              "cpf": "52998224725",
                              "dataNasc": "1990-05-20",
                              "sexo": "MASCULINO",
                              "email": "instrutor@example.com",
                              "senha": "SenhaTeste123!",
                              "telefone": "61999990000",
                              "enderecoRequestDTO": {
                                  "cep": "01001000",
                                  "numero": "01"
                              },
                              "numCnh": "12345678901",
                              "categoriaCnh": "A",
                              "carro": "Fiat Argo",
                              "placaCarro": "ABC1D23",
                              "precoHora": 100.00,
                              "bio": "Instrutor de direcao",
                              "anosExperiencia": 5
                            }
                            """))
                .andExpect(status().isCreated());

        verify(instrutorService).salvarInstrutor(criarRequestValido());
    }

    @Test
    void deveBuscarInstrutorPorCnhERetornar200() throws Exception {
        when(instrutorService.findByNumCnh("12345678901"))
                .thenReturn(Optional.of(criarResponse()));

        mockMvc.perform(get("/instrutor/cnh/12345678901"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Instrutor de Teste"))
                .andExpect(jsonPath("$.categoriaCNH").value("B"));

        verify(instrutorService).findByNumCnh("12345678901");
    }

    @Test
    void deveListarInstrutoresPorSexoERetornar200() throws Exception {
        when(instrutorService.findBySexo(Sexo.MASCULINO))
                .thenReturn(List.of(criarResponse()));

        mockMvc.perform(get("/instrutor/sexo/MASCULINO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Instrutor de Teste"));

        verify(instrutorService).findBySexo(Sexo.MASCULINO);
    }

    @Test
    void deveListarInstrutoresPorNotaERetornar200() throws Exception {
        when(instrutorService.findByNotaMedia(4.5))
                .thenReturn(List.of(criarResponse()));

        mockMvc.perform(get("/instrutor/nota/4.5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Instrutor de Teste"));

        verify(instrutorService).findByNotaMedia(4.5);
    }

    @Test
    void deveRetornar400QuandoSexoForInvalido() throws Exception {
        mockMvc.perform(get("/instrutor/sexo/INVALIDO"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(instrutorService);
    }

    @Test
    void deveRejeitarCategoriaInvalidaNoCadastroDeInstrutor() throws Exception {
        mockMvc.perform(post("/instrutor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"categoriaCnh": "INVALIDA"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REQUISICAO_INVALIDA"))
                .andExpect(jsonPath("$.mensagem").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isString());

        verifyNoInteractions(instrutorService);
    }

    @Test
    void deveRetornarErroInternoSemExporDetalhesDaExcecao() throws Exception {
        doThrow(new IllegalStateException("detalhe técnico secreto"))
                .when(instrutorService).salvarInstrutor(any(InstrutorRequestDTO.class));

        mockMvc.perform(post("/instrutor")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Instrutor de Teste",
                                  "cpf": "52998224725",
                                  "dataNasc": "1990-05-20",
                                  "sexo": "MASCULINO",
                                  "email": "instrutor@example.com",
                                  "senha": "SenhaTeste123!",
                                  "telefone": "61999990000",
                                  "cidade": "Brasilia",
                                  "uf": "DF",
                                  "numCnh": "12345678901",
                                  "categoriaCnh": "B",
                                  "carro": "Fiat Argo",
                                  "placaCarro": "ABC1D23",
                                  "precoHora": 100.00,
                                  "anosExperiencia": 5
                                }
                                """))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.codigo").value("ERRO_INTERNO"))
                .andExpect(jsonPath("$.mensagem").value("Erro interno do servidor."))
                .andExpect(jsonPath("$.timestamp").isString());
    }

    private InstrutorRequestDTO criarRequestValido() {
        return new InstrutorRequestDTO(
                "Instrutor de Teste",
                new Cpf( "52998224725" ),
                LocalDate.of(1990, 5, 20),
                Sexo.MASCULINO,
                "instrutor@example.com",
                "SenhaTeste123!",
                "61999990000",
                new EnderecoRequestDTO(
                        "01001000", "01" ),
                null,
                "12345678901",
                CategoriaCNH.A,
                "Fiat Argo",
                "ABC1D23",
                new BigDecimal("100.00"),
                "Instrutor de direcao",
                5
        );
    }

    private InstrutorResponseDTO criarResponse() {
        return new InstrutorResponseDTO(
                "Instrutor de Teste",
                LocalDate.of(1990, 5, 20),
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
                CategoriaCNH.B,
                "Fiat Argo",
                new BigDecimal("100.00"),
                "Instrutor de direcao",
                5,
                4.5
        );
    }
}
