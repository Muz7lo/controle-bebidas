package br.com.senai.controle_bebidas.repository;


import br.com.senai.controle_bebidas.model.Insumo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InsumoRepository extends JpaRepository<Insumo, Long> {

    List<Insumo> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);

    List<Insumo> findByAtivoOrderByNomeAsc(Boolean ativo);

    List<Insumo> findAllByOrderByNomeAsc();

    boolean existsByFornecedorId(Long fornecedorId);

    boolean existsByFornecedorIdAndAtivoTrue(Long fornecedorId);

    // Consulta nativa: o MySQL/MariaDB nao aceita "FOR UPDATE OF alias",
    // que e o que o Hibernate gera ao usar @Lock(PESSIMISTIC_WRITE) em JPQL.
    @Query(value = "SELECT * FROM insumos WHERE id = :id FOR UPDATE", nativeQuery = true)
    Optional<Insumo> findByIdForUpdate(@Param("id") Long id);

    @Query("SELECT i FROM Insumo i " +
            "WHERE i.quantidadeAtual <= i.estoqueMinimo " +
            "AND i.ativo = true " +
            "ORDER BY i.nome ASC")
    List<Insumo> buscarInsumosComEstoqueCritico();
}

