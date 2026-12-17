package br.com.connectdrive.dto.resp;

import br.com.connectdrive.domain.VOs.Endereco;
import br.com.connectdrive.enums.CategoriaCNH;
import br.com.connectdrive.enums.Sexo;
import br.com.connectdrive.enums.UF;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InstrutorResponseDTO(
        String nome, LocalDate dataNasc, Sexo sexo,
        String telefone, Endereco endereco,
        String fotoUrl, CategoriaCNH categoriaCNH, String carro,
        BigDecimal precoHora, String bio, int anosExperiencia,
        double notaMedia
) {
}
