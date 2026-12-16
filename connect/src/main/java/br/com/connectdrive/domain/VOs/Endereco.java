package br.com.connectdrive.domain.VOs;

import br.com.connectdrive.enums.UF;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Embeddable
public record Endereco(

        @NotBlank(message = "Por favor digite o cep de sua residencia!")
        @Pattern(regexp = "\\d{5}-?\\d{3}")
        String cep,

        String rua,

        String complemento,

        @NotBlank(message = "Por favor digite o numero de sua residencia!" )
        String numero,

        String bairro,

        @Enumerated(EnumType.STRING)
        UF uf,

        String cidade
) {

}
