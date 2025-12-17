package br.com.livros.repository;

import br.com.livros.model.LivroAutor;
import br.com.livros.model.LivroAutorId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LivroAutorRepository extends JpaRepository<LivroAutor, LivroAutorId> {

}
