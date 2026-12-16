package br.com.connectdrive.dto.req;

import jakarta.validation.constraints.NotBlank;

public record EnderecoRequestDTO(

        @NotBlank(message = "Informe o CEP!")
        String cep,

        @NotBlank(message = "Informe o número da residência!")
        String numero

) {
}
