package br.com.senai.controle_bebidas.repository;


import br.com.senai.controle_bebidas.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByLogin(String login);

    boolean existsByLogin(String login);

    List<Usuario> findByAtivoOrderByIdAsc(Boolean ativo);

    List<Usuario> findAllByOrderByIdAsc();
}
