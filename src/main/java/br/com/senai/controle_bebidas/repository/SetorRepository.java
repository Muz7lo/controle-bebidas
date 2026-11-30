package br.com.senai.controle_bebidas.repository;


import br.com.senai.controle_bebidas.model.Setor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SetorRepository extends JpaRepository<Setor, Long> {

    boolean existsByNomeAndAtivoTrue(String nome);

    boolean existsByNomeAndAtivoTrueAndIdNot(String nome, Long id);

    List<Setor> findByAtivoOrderByIdAsc(Boolean ativo);

    List<Setor> findAllByOrderByIdAsc();

    boolean existsByIdAndAtivoTrue(Long id);
}
