package br.com.livros.repository;

import br.com.livros.model.Livro;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;


public interface LivroRepositoryCustom {

    List<Livro> findLivrosByFiltrosDinamicos(
            String titulo,
            String editora,
            String anoInicio,
            String anoFim,
            BigDecimal valorMin,
            BigDecimal valorMax,
            List<Integer> autoresIds,
            List<Integer> assuntosIds);

    List<Object[]> findLivrosComEstatisticas();

    int atualizarValoresEmLote(BigDecimal percentualAumento);

    List<Livro> findLivrosSimilares(Integer livroId, int limite);

    List<Livro> findLivrosRecomendadosPorAutor(Integer autorId, int limite);

    boolean existsByTitulo(String titulo);
}
