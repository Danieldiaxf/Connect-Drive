package br.com.connectdrive.Controller;

import br.com.connectdrive.Services.InstrutorService;
import br.com.connectdrive.dto.req.InstrutorRequestDTO;
import br.com.connectdrive.dto.resp.InstrutorResponseDTO;
import br.com.connectdrive.enums.Sexo;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/instrutor")
public class InstrutorController {

    private final InstrutorService service;

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void salvarInstrutor( @Valid @RequestBody InstrutorRequestDTO instrutor ){
        service.salvarInstrutor( instrutor );
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<InstrutorResponseDTO> ListAll( ) {
        return service.findAll( );
    }

    @GetMapping("/cnh/{cnh}")
    @ResponseStatus(HttpStatus.OK)
    public Optional<InstrutorResponseDTO> findByNumCnh( @PathVariable String cnh ) {
        return service.findByNumCnh( cnh );
    }

    @GetMapping("/sexo/{sexo}")
    @ResponseStatus(HttpStatus.OK)
    public List<InstrutorResponseDTO> findBySexo( @PathVariable Sexo sexo ) {
        return service.findBySexo( sexo );
    }

    @GetMapping("/nota/{nota}")
    @ResponseStatus(HttpStatus.OK)
    public List<InstrutorResponseDTO> findByNotaMedia( @PathVariable Double nota ) {
        return service.findByNotaMedia( nota );
    }

}
