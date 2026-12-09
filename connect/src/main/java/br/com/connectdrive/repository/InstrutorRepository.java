package br.com.connectdrive.repository;

import br.com.connectdrive.domain.VOs.Cpf;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.connectdrive.domain.entities.Instrutor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import br.com.connectdrive.enums.StatusVerificacao;
import br.com.connectdrive.enums.CategoriaCNH;
import org.springframework.stereotype.Repository;
import br.com.connectdrive.enums.Sexo;


@Repository
public interface InstrutorRepository extends JpaRepository<Instrutor, Long> {

    Optional<Instrutor> findByNumCnh(String numCnh);

    boolean existsByNumCnhOrCpfOrEmail(String numCnh, Cpf cpf, String email);


    List<Instrutor> findByNotaMedia(double notaMedia);
    List<Instrutor> findByPrecoHoraBetween(BigDecimal precoIni, BigDecimal precoFim);
    List<Instrutor> findByCidadeContainingIgnoreCase(String cidade);
    List<Instrutor> findByCarroContainingIgnoreCase(String carro);
    List<Instrutor> findByNomeContainingIgnoreCase(String nome);
    List<Instrutor> findBySexo(Sexo sexo);
    List<Instrutor> findByStatusVerificacao(StatusVerificacao status);

    List<Instrutor> findByStatusVerificacaoAndCidadeContainingIgnoreCase(StatusVerificacao status, String cidade);
    List<Instrutor> findByStatusVerificacaoAndCategoriaCnh(StatusVerificacao status, CategoriaCNH categoria);


}
