package br.com.livros.repository;

import br.com.livros.model.Assunto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssuntoRepository extends JpaRepository<Assunto, Integer> {

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Assunto a WHERE LOWER(TRIM(a.descricao)) = LOWER(TRIM(:descricao))")
    boolean existsByDescricao(@Param("descricao") String descricao);

    @Query("SELECT a FROM Assunto a WHERE LOWER(a.descricao) LIKE LOWER(CONCAT('%', :descricao, '%'))")
    List<Assunto> findByDescricaoContaining(@Param("descricao") String descricao);
}
