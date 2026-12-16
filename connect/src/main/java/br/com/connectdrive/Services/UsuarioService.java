package br.com.connectdrive.Services;

import br.com.connectdrive.domain.VOs.Cpf;
import br.com.connectdrive.dto.resp.UsuarioResponseDTO;
import br.com.connectdrive.domain.entities.Usuario;
import br.com.connectdrive.exceptions.UserNotFound;
import br.com.connectdrive.mapper.UsuarioMapper;
import br.com.connectdrive.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;


@Slf4j
@RequiredArgsConstructor
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper mapper;

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> findAll() {

        return mapper.toListDTO( usuarioRepository.findAll(  ) );

    }

    public Optional<UsuarioResponseDTO> findById( Long id ) {

        log.info( "Requisicao findById solicitada as {} para o id {}", LocalTime.now( ), id );

        Usuario usuario = usuarioRepository.findById( id )
                .orElseThrow(() -> new UserNotFound("Usuário não encontrado para o ID informado."));
        return mapper.toOptionalDTO( Optional.of(usuario) );
    }

    public Optional<UsuarioResponseDTO> findByCpf( Cpf cpf ) {

        log.info( "Requisicao findByCpf solicitada as {} para o usuario {}", LocalTime.now( ), cpf );

        Usuario usuario = usuarioRepository.findByCpf( cpf )
                .orElseThrow(() -> new UserNotFound("Usuário não encontrado para o CPF informado."));
        return mapper.toOptionalDTO( Optional.of(usuario) );

    }

    public Optional<UsuarioResponseDTO> findByEmail( String email ) {

        log.info( "Requisicao findByEmail solicitada as {} para o usuario {}", LocalTime.now( ), email );

        Usuario usuario = usuarioRepository.findByEmail( email )
                .orElseThrow(() -> new UserNotFound("Usuário não encontrado para o e-mail informado."));
        return mapper.toOptionalDTO( Optional.of(usuario) );
    }

    @Transactional
    public void deleteById( Long id ) {

        log.info( "Requisicao deleteById solicitada as {} para o id {}", LocalTime.now( ), id );

        boolean existe = usuarioRepository.existsById( id );

        if ( !existe ) {
            throw new UserNotFound( "Usuário não encontrado para o ID informado." );
        }

        usuarioRepository.deleteById( id );

        log.info( "Usuário com id {} deletado do sistema com sucesso!", id );
    }
}
