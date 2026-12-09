package br.com.connectdrive.dto.req;

import br.com.connectdrive.enums.CategoriaPretendido;
import br.com.connectdrive.enums.Sexo;
import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDate;

public record AlunoRequestDTO(
        @NotBlank(message = "Por favor, informe o seu nome")
        @Size(max = 120, message = "deve ter no máximo 120 caracteres")
        String nome,

        @Pattern(regexp = "\\d{11}", message = "O CPF deve conter apenas 11 dígitos numéricos")
        @NotBlank(message = "Por favor, informe o seu CPF")
        @CPF(message = "deve ser um CPF válido")
        String cpf,

        @NotNull(message = "Por favor, informe a sua data de nascimento do aluno")
        @Past(message = "A data de nascimento deve ser inferior a data atual!")
        LocalDate dataNasc,

        @NotNull(message = "Por favor, informe o seu sexo")
        Sexo sexo,

        @NotBlank(message = "Por favor, informe o seu e-mail")
        @Email(regexp = "^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$", message = "Deve ser um e-mail válido")
        @Size(max = 160, message = "deve ter no máximo 160 caracteres")
        String email,

        @NotBlank(message = "Por favor, informe a sua senha")
        @Size(min = 8, max = 72, message = "A senha deve ter entre 8 e 72 caracteres")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).*$",
                message = "A senha deve conter pelo menos uma letra maiúscula, uma minúscula e um número"
        )
        String senha,

        @NotBlank(message = "Por favor, informe o seu telefone de contato")
        @Size(max = 20, message = "deve ter no máximo 20 caracteres")
        String telefone,

        @NotBlank(message = "Por favor, informe a sua cidade")
        @Size(max = 100, message = "deve ter no máximo 100 caracteres")
        String cidade,

        @NotBlank(message = "Por favor, informe a sua UF")
        @Size(max = 2, message = "deve ter no máximo 2 caracteres")
        String uf,

        @Size(max = 500, message = "sua foto de perfil deve ter no máximo 500 caracteres")
        String fotoUrl,

        @NotNull(message = "Por favor, informe a categoria pretendida do aluno")
        CategoriaPretendido categoriaPretendida
) {

        @AssertTrue(message = "A idade mínima é 18 anos!")
        public boolean IsIdadeMinimaValida( ){
                if( dataNasc == null ){
                        return true;
                }
                return !dataNasc.isAfter( LocalDate.now( ).minusYears( 21 ) );
        }

}
