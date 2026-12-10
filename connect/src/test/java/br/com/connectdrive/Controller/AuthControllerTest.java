package br.com.connectdrive.Controller;

import br.com.connectdrive.Services.AuthService;
import br.com.connectdrive.dto.req.LoginRequestDTO;
import br.com.connectdrive.dto.resp.LoginResponseDTO;
import br.com.connectdrive.enums.TipoUsuario;
import br.com.connectdrive.exceptions.CredenciaisInvalidasException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @Test
    void deveRetornar200ComOsDadosDoUsuarioQuandoLoginForValido() throws Exception {
        when(authService.login(new LoginRequestDTO("52998224725", "SenhaTeste123!")))
                .thenReturn(new LoginResponseDTO(1L, "Aluno de Teste", TipoUsuario.ALUNO));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "cpf": "52998224725", "senha": "SenhaTeste123!" }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Aluno de Teste"))
                .andExpect(jsonPath("$.tipo").value("ALUNO"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void deveRetornar401QuandoCredenciaisForemInvalidas() throws Exception {
        when(authService.login(new LoginRequestDTO("52998224725", "errada")))
                .thenThrow(new CredenciaisInvalidasException());

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "cpf": "52998224725", "senha": "errada" }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("CREDENCIAIS_INVALIDAS"))
                .andExpect(jsonPath("$.mensagem").value("CPF ou senha inválidos."));
    }

    @Test
    void deveRetornar400SemChamarOServiceQuandoCamposEstiveremVazios() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "cpf": "", "senha": "" }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACAO_DADOS"));

        verifyNoInteractions(authService);
    }

    @Test
    void deveRetornar400QuandoOCorpoDaRequisicaoNaoForEnviado() throws Exception {
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REQUISICAO_INVALIDA"));

        verifyNoInteractions(authService);
    }
}