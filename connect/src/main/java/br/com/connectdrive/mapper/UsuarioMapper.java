package br.com.connectdrive.mapper;

import br.com.connectdrive.domain.entities.Instrutor;
import br.com.connectdrive.dto.resp.InstrutorResponseDTO;
import br.com.connectdrive.dto.resp.UsuarioResponseDTO;
import br.com.connectdrive.domain.entities.Usuario;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.Optional;

@Mapper( componentModel = "spring" )
public interface UsuarioMapper {

    UsuarioResponseDTO toDTO( Usuario usuario );

    List<UsuarioResponseDTO> toListDTO( List<Usuario> usuarioList );

    default Optional<UsuarioResponseDTO> toOptionalDTO( Optional<Usuario> usuarioOptional ) {
        return usuarioOptional.map(this::toDTO);
    }

}
