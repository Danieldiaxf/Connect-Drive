package br.com.connectdrive.dto.resp;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ViaCepResponseDTO(

        String cep,

        @JsonProperty("logradouro")
        String rua,

        String complemento,

        String numero,

        String bairro,

        String uf,

        @JsonProperty("localidade")
        String cidade,

        Boolean erro

) {
}
