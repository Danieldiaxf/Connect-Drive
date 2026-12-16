package br.com.connectdrive.Services;

import br.com.connectdrive.domain.VOs.Endereco;
import br.com.connectdrive.dto.req.AlunoRequestDTO;
import br.com.connectdrive.dto.resp.AlunoResponseDTO;
import br.com.connectdrive.domain.entities.Aluno;
import br.com.connectdrive.enums.CategoriaPretendido;
import br.com.connectdrive.exceptions.RecursoDuplicadoException;
import br.com.connectdrive.exceptions.UserNotFound;
import br.com.connectdrive.mapper.AlunoMapper;
import br.com.connectdrive.repository.AlunoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final AlunoMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final ViaCepService viaCepService;

    @Transactional
    public void criarAluno( AlunoRequestDTO alunoDTO ) {

        log.info( "Requisicao criarAluno solicitada as {}", LocalTime.now( ) );

        if( alunoRepository.existsByCpfOrEmail( alunoDTO.cpf( ), alunoDTO.email( ) ) ){
            throw new RecursoDuplicadoException( "Já existe um aluno cadastrado com o CPF ou e-mail informados." );
        }

        Aluno alunoEntity = mapper.toEntity( alunoDTO );
        alunoEntity.setSenha( passwordEncoder.encode( alunoDTO.senha( )));

        String matriculaGerada = UUID.randomUUID().toString()
                .replace("-", "")
                .substring( 0, 11 )
                .toUpperCase( );

        alunoEntity.setMatricula( matriculaGerada );

        Endereco enderecoViaCep = viaCepService.consultarCep(
                alunoDTO.enderecoRequestDTO( ).cep( )
        );

        Endereco enderecoCompleto = new Endereco(
                enderecoViaCep.cep( ),
                enderecoViaCep.rua( ),
                enderecoViaCep.complemento( ),
                alunoDTO.enderecoRequestDTO( ).numero( ),
                enderecoViaCep.bairro( ),
                enderecoViaCep.uf( ),
                enderecoViaCep.cidade( )

        );

        alunoEntity.setEndereco( enderecoCompleto );

        alunoRepository.save( alunoEntity );

        log.info( "Requisicao criarAluno feita! as {}. {}", LocalTime.now( ), alunoEntity );
    }

    @Transactional(readOnly = true)
    public List<AlunoResponseDTO> findAll( ) {
        return mapper.toListAluno( alunoRepository.findAll( ) );
    }

    public Optional<AlunoResponseDTO> findByMatricula( String matricula ) {

        Aluno aluno = alunoRepository.findByMatricula( matricula )
                .orElseThrow(() -> new UserNotFound("Aluno não encontrado para a matrícula informada."));
        return mapper.toOptionalDTO( Optional.of(aluno) );

    }

    public List<AlunoResponseDTO> findByCategoriaPretendida( CategoriaPretendido categoria ) {

        return mapper.toListAluno( alunoRepository.findByCategoriaPretendida( categoria ) );
    }

}
