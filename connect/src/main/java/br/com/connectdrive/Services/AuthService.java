package br.com.connectdrive.Services;


import br.com.connectdrive.domain.entities.Aluno;
import br.com.connectdrive.domain.entities.Instrutor;
import br.com.connectdrive.domain.entities.Usuario;
import br.com.connectdrive.dto.req.LoginRequestDTO;
import br.com.connectdrive.dto.resp.LoginResponseDTO;
import br.com.connectdrive.enums.TipoUsuario;
import br.com.connectdrive.exceptions.CredenciaisInvalidasException;
import br.com.connectdrive.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@RequiredArgsConstructor
@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginResponseDTO login(LoginRequestDTO dto){
        Usuario usuario = usuarioRepository.findByCpf(dto.cpf())
                .filter(u -> passwordEncoder.matches(dto.senha(), u.getSenha()))
                .orElseThrow(CredenciaisInvalidasException::new);

        log.info("Login realizado para o usuario {}", usuario.getId());

        return new LoginResponseDTO( usuario.getId( ), usuario.getNome( ), tipoDe( usuario ) );
    }

    private TipoUsuario tipoDe(Usuario usuario ) {

        if ( usuario instanceof Aluno) {
            return TipoUsuario.ALUNO;
        }
        if ( usuario instanceof Instrutor) {
            return TipoUsuario.INSTRUTOR;
        }
        throw new IllegalStateException( "Tipo de usuario desconhecido" );
    }
}
