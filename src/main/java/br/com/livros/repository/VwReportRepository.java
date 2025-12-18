package br.com.livros.repository;

import br.com.livros.model.VwReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VwReportRepository extends JpaRepository<VwReport, Integer> {

    @Query(value = "SELECT * FROM vw_report v WHERE " +
            "(:titulo IS NULL OR LOWER(CAST(v.titulo_livro AS TEXT)) LIKE LOWER(CONCAT('%', :titulo, '%'))) AND " +
            "(:autor IS NULL OR LOWER(CAST(v.nomes_autores AS TEXT)) LIKE LOWER(CONCAT('%', :autor, '%'))) AND " +
            "(:assunto IS NULL OR LOWER(CAST(v.descricoes_assuntos AS TEXT)) LIKE LOWER(CONCAT('%', :assunto, '%'))) AND " +
            "(:valorMin IS NULL OR v.valor_livro >= :valorMin) AND " +
            "(:valorMax IS NULL OR v.valor_livro <= :valorMax)",
            nativeQuery = true)
    List<VwReport> findByFiltros(
            @Param("titulo") String titulo,
            @Param("autor") String autor,
            @Param("assunto") String assunto,
            @Param("valorMin") Double valorMin,
            @Param("valorMax") Double valorMax
    );
}
