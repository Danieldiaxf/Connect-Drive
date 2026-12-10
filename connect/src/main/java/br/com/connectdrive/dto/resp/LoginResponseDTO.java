package br.com.connectdrive.dto.resp;

import br.com.connectdrive.enums.TipoUsuario;

public record LoginResponseDTO (
        Long id,
        String nome,
        TipoUsuario tipo
) {
}
