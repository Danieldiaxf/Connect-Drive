package br.com.connectdrive.Controller.Web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FrontendControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new FrontendController()).build();
    }

    @Test
    void deveEncaminharRaizParaIndex() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
    }

    @Test
    void deveEncaminharRotaDeLoginParaIndex() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
    }

    @Test
    void deveEncaminharRotasDeAlunosParaIndex() throws Exception {
        mockMvc.perform(get("/alunos"))
                .andExpect(forwardedUrl("/index.html"));

        mockMvc.perform(get("/alunos/cadastro"))
                .andExpect(forwardedUrl("/index.html"));
    }

    @Test
    void deveEncaminharRotasDeInstrutoresParaIndex() throws Exception {
        mockMvc.perform(get("/instrutores"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));

        mockMvc.perform(get("/instrutores/novo"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
    }
}
