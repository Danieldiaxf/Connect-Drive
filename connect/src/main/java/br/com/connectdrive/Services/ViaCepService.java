package br.com.connectdrive.Services;

import br.com.connectdrive.domain.VOs.Endereco;
import br.com.connectdrive.dto.resp.ViaCepResponseDTO;
import br.com.connectdrive.enums.UF;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
public class ViaCepService {

    private final RestClient viaCepRestClient;

    public Endereco consultarCep( String cep ){

        if (cep == null || !cep.matches("\\d{8}")) {
            throw new IllegalArgumentException("O CEP deve conter exatamente 8 dígitos numéricos!");
        }

        ViaCepResponseDTO resposta = viaCepRestClient.get( )
                .uri( "/{cep}/json/", cep )
                .retrieve( )
                .body( ViaCepResponseDTO.class );

        if( resposta == null || Boolean.TRUE.equals( resposta.erro( ) ) ){
            throw new IllegalArgumentException( "CEP não encontrado!" );
        }

        return converterParaEndereco( resposta );
    }

    private Endereco converterParaEndereco( ViaCepResponseDTO resposta ){

        return new Endereco(
                resposta.cep().replaceAll("\\D", ""),
                resposta.rua( ),
                resposta.complemento( ),
                null,
                resposta.bairro( ),
                UF.valueOf( resposta.uf( ) ),
                resposta.cidade( )
        );

    }


}
