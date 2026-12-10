package br.com.connectdrive.dto.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequestDTO (
    
    @NotBlank(message = "Por favor, informe o seu CPF")
    @Size(max = 11, message = "deve ter no máximo 11 caracteres")
    String cpf,

    @NotBlank(message = "Por favor, informe a sua senha")
    @Size(max = 72, message = "deve ter no máximo 72 caracteres")
    String senha
){
}
