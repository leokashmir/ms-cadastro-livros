package br.com.livros.repository;

import br.com.livros.model.VwReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VwReportRepository extends JpaRepository<VwReport, Integer> {
}
