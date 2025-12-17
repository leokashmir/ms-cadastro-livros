package br.com.livros.repository.impl;


import br.com.livros.model.Livro;
import br.com.livros.repository.LivroRepositoryCustom;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Repository
public class LivroRepositoryCustomImpl implements LivroRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public List<Livro> findLivrosByFiltrosDinamicos(
            String titulo,
            String editora,
            String anoInicio,
            String anoFim,
            BigDecimal valorMin,
            BigDecimal valorMax,
            List<Integer> autoresIds,
            List<Integer> assuntosIds) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Livro> query = cb.createQuery(Livro.class);
        Root<Livro> livro = query.from(Livro.class);

        List<Predicate> predicates = new ArrayList<>();

        // Filtro por título
        if (titulo != null && !titulo.trim().isEmpty()) {
            predicates.add(cb.like(cb.lower(livro.get("titulo")),
                    "%" + titulo.toLowerCase() + "%"));
        }

        // Filtro por editora
        if (editora != null && !editora.trim().isEmpty()) {
            predicates.add(cb.like(cb.lower(livro.get("editora")),
                    "%" + editora.toLowerCase() + "%"));
        }

        // Filtro por ano
        if (anoInicio != null && !anoInicio.trim().isEmpty()) {
            predicates.add(cb.greaterThanOrEqualTo(livro.get("anoPublicacao"), anoInicio));
        }

        if (anoFim != null && !anoFim.trim().isEmpty()) {
            predicates.add(cb.lessThanOrEqualTo(livro.get("anoPublicacao"), anoFim));
        }

        // Filtro por valor
        if (valorMin != null) {
            predicates.add(cb.greaterThanOrEqualTo(livro.get("valor"), valorMin));
        }

        if (valorMax != null) {
            predicates.add(cb.lessThanOrEqualTo(livro.get("valor"), valorMax));
        }

        // Filtro por autores (se houver lista de IDs)
        if (autoresIds != null && !autoresIds.isEmpty()) {
            Join<Object, Object> autoresJoin = livro.join("autores", JoinType.INNER);
            predicates.add(autoresJoin.get("id").in(autoresIds));
        }

        // Filtro por assuntos (se houver lista de IDs)
        if (assuntosIds != null && !assuntosIds.isEmpty()) {
            Join<Object, Object> assuntosJoin = livro.join("assuntos", JoinType.INNER);
            predicates.add(assuntosJoin.get("id").in(assuntosIds));
        }

        query.where(predicates.toArray(new Predicate[0]));
        query.distinct(true);

        return entityManager.createQuery(query).getResultList();
    }

    @Override
    public List<Object[]> findLivrosComEstatisticas() {
        String jpql = """
            SELECT 
                l.id,
                l.titulo,
                l.editora,
                l.valor,
                COUNT(DISTINCT a.id) as totalAutores,
                COUNT(DISTINCT ass.id) as totalAssuntos,
                AVG(la.relevancia) as mediaRelevancia
            FROM Livro l
            LEFT JOIN l.autores a
            LEFT JOIN l.assuntos ass
            LEFT JOIN LivroAssunto la ON la.livro.id = l.id AND la.assunto.id = ass.id
            GROUP BY l.id, l.titulo, l.editora, l.valor
            ORDER BY l.titulo
            """;

        return entityManager.createQuery(jpql, Object[].class).getResultList();
    }

    @Override
    @Transactional
    public int atualizarValoresEmLote(BigDecimal percentualAumento) {
        String jpql = """
            UPDATE Livro l 
            SET l.valor = l.valor + (l.valor * :percentual / 100)
            WHERE l.valor > 0
            """;

        return entityManager.createQuery(jpql)
                .setParameter("percentual", percentualAumento)
                .executeUpdate();
    }

    @Override
    public List<Livro> findLivrosSimilares(Integer livroId, int limite) {
        String jpql = """
            SELECT DISTINCT l2 
            FROM Livro l1
            JOIN l1.assuntos a1
            JOIN Livro l2 ON l2.id != l1.id
            JOIN l2.assuntos a2 ON a2.id = a1.id
            WHERE l1.id = :livroId
            ORDER BY (
                SELECT COUNT(*) 
                FROM LivroAssunto la1 
                WHERE la1.livro.id = l1.id AND la1.assunto.id IN (
                    SELECT la2.assunto.id 
                    FROM LivroAssunto la2 
                    WHERE la2.livro.id = l2.id
                )
            ) DESC
            """;

        return entityManager.createQuery(jpql, Livro.class)
                .setParameter("livroId", livroId)
                .setMaxResults(limite)
                .getResultList();
    }

    @Override
    public List<Livro> findLivrosRecomendadosPorAutor(Integer autorId, int limite) {
        String jpql = """
            SELECT DISTINCT l 
            FROM Livro l
            WHERE l.id NOT IN (
                SELECT l2.id 
                FROM Livro l2 
                JOIN l2.autores a 
                WHERE a.id = :autorId
            )
            AND EXISTS (
                SELECT 1 
                FROM Livro l3 
                JOIN l3.autores a3 
                WHERE a3.id = :autorId 
                AND l3.id IN (
                    SELECT l4.id 
                    FROM Livro l4 
                    JOIN l4.assuntos ass 
                    WHERE ass.id IN (
                        SELECT ass2.id 
                        FROM Livro l5 
                        JOIN l5.assuntos ass2 
                        WHERE l5.id = l.id
                    )
                )
            )
            ORDER BY l.valor DESC
            """;

        return entityManager.createQuery(jpql, Livro.class)
                .setParameter("autorId", autorId)
                .setMaxResults(limite)
                .getResultList();
    }

    @Override
    public boolean existsByTitulo(String titulo) {
        if (titulo == null || titulo.trim().isEmpty()) {
            return false;
        }

        String jpql = """
            SELECT COUNT(l)
            FROM Livro l
            WHERE LOWER(TRIM(l.titulo)) = LOWER(TRIM(:titulo))
            """;

        Long count = entityManager.createQuery(jpql, Long.class)
                .setParameter("titulo", titulo)
                .getSingleResult();

        return count > 0;
    }
}