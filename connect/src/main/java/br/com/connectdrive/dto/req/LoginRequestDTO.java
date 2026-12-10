package br.com.connectdrive.dto.req;

import br.com.connectdrive.domain.VOs.Cpf;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequestDTO (
    
    @NotBlank(message = "Por favor, informe o seu CPF")
    @Size(max = 11, message = "deve ter no máximo 11 caracteres")
    Cpf cpf,

    @NotBlank(message = "Por favor, informe a sua senha")
    @Size(max = 72, message = "deve ter no máximo 72 caracteres")
    String senha
){
}
