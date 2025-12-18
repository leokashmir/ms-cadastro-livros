package br.com.livros.repository;

import br.com.livros.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AutorRepository extends JpaRepository<Autor, Integer> {

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Autor a WHERE LOWER(TRIM(a.nome)) = LOWER(TRIM(:nome))")
    boolean existsByNome(@Param("nome") String nome);

    @Query("SELECT a FROM Autor a WHERE LOWER(a.nome) LIKE LOWER(CONCAT('%', :nome, '%'))")
    List<Autor> findByNomeContaining(@Param("nome") String nome);
}
