package br.com.connectdrive.dto.resp;

import br.com.connectdrive.domain.VOs.Endereco;
import br.com.connectdrive.enums.Sexo;

import java.time.LocalDate;

public record UsuarioResponseDTO(
        String nome, LocalDate dataNasc, Sexo sexo,
        String telefone, Endereco endereco,
        String fotoUrl
) {
}
