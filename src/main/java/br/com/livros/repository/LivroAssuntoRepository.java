package br.com.livros.repository;

import br.com.livros.model.LivroAssunto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LivroAssuntoRepository<LivroAssuntoId> extends JpaRepository<LivroAssunto, LivroAssuntoId> {
}
