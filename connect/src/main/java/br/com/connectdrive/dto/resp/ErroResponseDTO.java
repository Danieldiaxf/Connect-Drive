package br.com.connectdrive.dto.resp;

import java.time.Instant;

public record ErroResponseDTO(
        String codigo,
        String mensagem,
        Instant timestamp
) {
}
