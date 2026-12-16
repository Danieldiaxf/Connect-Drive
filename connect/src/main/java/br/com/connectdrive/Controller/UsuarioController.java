package br.com.connectdrive.Controller;

import br.com.connectdrive.Services.UsuarioService;
import br.com.connectdrive.domain.VOs.Cpf;
import br.com.connectdrive.dto.resp.UsuarioResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@RestController
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<UsuarioResponseDTO> listAll( ) {
        return usuarioService.findAll( );
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Optional<UsuarioResponseDTO> findById( @PathVariable Long id ) {
        return usuarioService.findById( id );
    }

    @GetMapping("/cpf/{cpf}")
    @ResponseStatus(HttpStatus.OK)
    public Optional<UsuarioResponseDTO> findByCpf( @PathVariable Cpf cpf ) {
        return usuarioService.findByCpf( cpf );
    }

    @GetMapping("/email/{email}")
    @ResponseStatus(HttpStatus.OK)
    public Optional<UsuarioResponseDTO> findByEmail( @PathVariable String email ) {
        return usuarioService.findByEmail( email );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUsuarioById(@PathVariable Long id ) {
        usuarioService.deleteById( id );
    }
}
