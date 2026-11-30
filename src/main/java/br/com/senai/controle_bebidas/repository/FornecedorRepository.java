package br.com.senai.controle_bebidas.repository;


import br.com.senai.controle_bebidas.model.Fornecedor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {

    boolean existsByCnpj(String cnpj);

    boolean existsByCnpjAndIdNot(String cnpj, Long id);

    List<Fornecedor> findByAtivoOrderByIdAsc(Boolean ativo);

    List<Fornecedor> findAllByOrderByIdAsc();

    boolean existsByIdAndAtivoTrue(Long id);
}
