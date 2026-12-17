package br.com.connectdrive.Controller;

import br.com.connectdrive.Services.UsuarioService;
import br.com.connectdrive.domain.VOs.Cpf;
import br.com.connectdrive.domain.VOs.Endereco;
import br.com.connectdrive.dto.resp.UsuarioResponseDTO;
import br.com.connectdrive.enums.Sexo;
import br.com.connectdrive.enums.UF;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @Test
    void deveBuscarUsuarioPorIdERetornar200() throws Exception {
        when(usuarioService.findById(1L))
                .thenReturn(Optional.of(criarResponse()));

        mockMvc.perform(get("/usuario/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Usuario de Teste"))
                .andExpect(jsonPath("$.endereco.cidade").value("Distrito Federal"))
                .andExpect(jsonPath("$.endereco.uf").value("DF"))
                .andExpect(jsonPath("$.endereco.cep").value("70000000"));

        verify(usuarioService).findById(1L);
    }

    @Test
    void deveBuscarUsuarioPorCpfERetornar200() throws Exception {
        when(usuarioService.findByCpf( new Cpf("52998224725") ))
                .thenReturn(Optional.of(criarResponse()));

        mockMvc.perform(get("/usuario/cpf/52998224725"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Usuario de Teste"));

        verify(usuarioService).findByCpf( new Cpf("52998224725") );
    }

    @Test
    void deveBuscarUsuarioPorEmailERetornar200() throws Exception {
        when(usuarioService.findByEmail("usuario@example.com"))
                .thenReturn(Optional.of(criarResponse()));

        mockMvc.perform(get("/usuario/email/usuario@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Usuario de Teste"));

        verify(usuarioService).findByEmail("usuario@example.com");
    }

    @Test
    void deveExcluirUsuarioERetornar204() throws Exception {
        mockMvc.perform(delete("/usuario/1"))
                .andExpect(status().isNoContent());

        verify(usuarioService).deleteById(1L);
    }

    private UsuarioResponseDTO criarResponse() {
        return new UsuarioResponseDTO(
                "Usuario de Teste",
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
                null
        );
    }
}
