package br.com.connectdrive.Services;

import br.com.connectdrive.domain.VOs.Endereco;
import br.com.connectdrive.dto.req.InstrutorRequestDTO;
import br.com.connectdrive.dto.resp.InstrutorResponseDTO;
import br.com.connectdrive.domain.entities.Instrutor;
import br.com.connectdrive.enums.Sexo;
import br.com.connectdrive.exceptions.RecursoDuplicadoException;
import br.com.connectdrive.exceptions.UserNotFound;
import br.com.connectdrive.mapper.InstrutorMapper;
import br.com.connectdrive.repository.InstrutorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@Slf4j
@Service
public class InstrutorService {

    private final InstrutorRepository repository;
    private final InstrutorMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final ViaCepService viaCepService;

    @Transactional
    public void salvarInstrutor( InstrutorRequestDTO dto ) {

        if( repository.existsByNumCnhOrCpfOrEmail( dto.numCnh( ), dto.cpf( ), dto.email( ).toLowerCase( ) ) ){
            throw new RecursoDuplicadoException(
                    "Nao foi possivel realizar o seu cadastro! Verifique os dados informados ou tente recuperar seu acesso!"
            );
        }

        log.info( "Requisicao de criar Instrutopr solicitada as {}", LocalTime.now( ) );

        Instrutor instrutor = mapper.toEntity( dto );

        Endereco enderecoViaCep = viaCepService.consultarCep( dto.enderecoRequestDTO( ).cep( ) );

        Endereco enderecoCompleto = new Endereco(
                enderecoViaCep.cep( ),
                enderecoViaCep.rua( ),
                enderecoViaCep.complemento( ),
                dto.enderecoRequestDTO( ).numero( ),
                enderecoViaCep.bairro( ),
                enderecoViaCep.uf( ),
                enderecoViaCep.cidade( )

        );

        instrutor.setEndereco( enderecoCompleto );

        instrutor.setSenha( passwordEncoder.encode( dto.senha( ) ) );

        repository.save( instrutor );

    }


    @Transactional(readOnly = true)
    public List<InstrutorResponseDTO> findAll( ){
        return mapper.toListInstrutor( repository.findAll( ) );
    }

    public Optional<InstrutorResponseDTO> findByNumCnh( String cnh ) {

        Instrutor instrutor = repository.findByNumCnh( cnh )
                .orElseThrow(() -> new UserNotFound("Instrutor não encontrado para a CNH informada."));
        return mapper.toOptionalDTO( Optional.of(instrutor) );

    }


    public List<InstrutorResponseDTO> findBySexo( Sexo sexo ) {

        return mapper.toListInstrutor( repository.findBySexo( sexo ) );

    }

    public List<InstrutorResponseDTO> findByNotaMedia( Double nota ) {

        return mapper.toListInstrutor( repository.findByNotaMedia( nota ) );

    }


}
