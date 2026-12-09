package br.com.connectdrive.repository;

import br.com.connectdrive.domain.VOs.Cpf;
import org.springframework.data.jpa.repository.JpaRepository;
import br.com.connectdrive.domain.entities.Usuario;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCpf (Cpf cpf);
    Optional<Usuario> findByEmail (String email);

    // Validação Cpf e Email
    boolean existsByCpf(Cpf cpf);
    boolean existsByEmail(String email);
}
