package br.com.connectdrive.dto.req;

import br.com.connectdrive.enums.CategoriaCNH;
import br.com.connectdrive.enums.Sexo;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InstrutorRequestDTO(
        @NotBlank(message = "é obrigatório")
        @Size(max = 120, message = "deve ter no máximo 120 caracteres")
        String nome,

        @NotBlank(message = "é obrigatório")
        @Size(max = 11, message = "deve ter no máximo 11 caracteres")
        String cpf,

        @NotNull(message = "é obrigatória")
        LocalDate dataNasc,

        @NotNull(message = "é obrigatório")
        Sexo sexo,

        @NotBlank(message = "é obrigatório")
        @Email(message = "deve ser um e-mail válido")
        @Size(max = 160, message = "deve ter no máximo 160 caracteres")
        String email,

        @NotBlank(message = "é obrigatória")
        @Size(max = 255, message = "deve ter no máximo 255 caracteres")
        String senha,

        @NotBlank(message = "é obrigatório")
        @Size(max = 20, message = "deve ter no máximo 20 caracteres")
        String telefone,

        @NotBlank(message = "é obrigatória")
        @Size(max = 100, message = "deve ter no máximo 100 caracteres")
        String cidade,

        @NotBlank(message = "é obrigatória")
        @Size(max = 2, message = "deve ter no máximo 2 caracteres")
        String uf,

        @Size(max = 500, message = "deve ter no máximo 500 caracteres")
        String fotoUrl,

        @NotBlank(message = "é obrigatório")
        @Size(max = 20, message = "deve ter no máximo 20 caracteres")
        String numCnh,

        @NotNull(message = "é obrigatória")
        CategoriaCNH categoriaCnh,

        @NotBlank(message = "é obrigatório")
        @Size(max = 100, message = "deve ter no máximo 100 caracteres")
        String carro,

        @NotBlank(message = "é obrigatória")
        @Size(max = 10, message = "deve ter no máximo 10 caracteres")
        String placaCarro,

        @NotNull(message = "é obrigatório")
        @Digits(integer = 8, fraction = 2, message = "deve ter até 8 dígitos inteiros e 2 decimais")
        BigDecimal precoHora,

        @Size(max = 1000, message = "deve ter no máximo 1000 caracteres")
        String bio,

        @NotNull(message = "é obrigatório")
        Integer anosExperiencia
) {
}
