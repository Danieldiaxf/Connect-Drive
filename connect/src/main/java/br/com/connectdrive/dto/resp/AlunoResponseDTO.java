package br.com.connectdrive.dto.resp;

import br.com.connectdrive.domain.VOs.Endereco;
import br.com.connectdrive.enums.CategoriaPretendido;
import br.com.connectdrive.enums.Sexo;

import java.time.LocalDate;

public record AlunoResponseDTO(
        String nome, LocalDate dataNasc, Sexo sexo,
        String telefone, Endereco endereco,
        String fotoUrl, String matricula, CategoriaPretendido categoriaPretendido
) {
}
