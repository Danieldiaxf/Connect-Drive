package br.com.connectdrive.dto.resp;

import br.com.connectdrive.enums.CategoriaPretendido;
import br.com.connectdrive.enums.Sexo;
import br.com.connectdrive.enums.UF;

import java.time.LocalDate;

public record AlunoResponseDTO(
        String nome, LocalDate dataNasc, Sexo sexo,
        String telefone, String cidade, UF uf,
        String fotoUrl, String matricula, CategoriaPretendido categoriaPretendido
) {
}
