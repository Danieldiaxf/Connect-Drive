package br.com.connectdrive.Controller;

import br.com.connectdrive.Services.AlunoService;
import br.com.connectdrive.dto.req.AlunoRequestDTO;
import br.com.connectdrive.dto.resp.AlunoResponseDTO;
import br.com.connectdrive.enums.CategoriaPretendido;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/aluno")
@RequiredArgsConstructor
public class AlunoController {


    private final AlunoService alunoService;

    @PostMapping()
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void criarAluno( @Valid @RequestBody AlunoRequestDTO alunoDTO ) {
        alunoService.criarAluno( alunoDTO );
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<AlunoResponseDTO> listAll( ) {
        return alunoService.findAll( );
    }

    @GetMapping("/matricula/{matricula}")
    @ResponseStatus(HttpStatus.OK)
    public Optional<AlunoResponseDTO> findByMatricula(@PathVariable String matricula ) {
        return alunoService.findByMatricula( matricula );
    }

    @GetMapping("/categoria/{categoria}")
    @ResponseStatus(HttpStatus.OK)
    public List<AlunoResponseDTO> findByCategoriaPretendida( @PathVariable CategoriaPretendido categoria ) {
        return alunoService.findByCategoriaPretendida( categoria );
    }
}
