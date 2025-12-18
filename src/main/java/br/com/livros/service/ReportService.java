package br.com.livros.service;

import br.com.livros.dto.ReportDTO;
import br.com.livros.mapper.VwReportMapper;
import br.com.livros.model.VwReport;
import br.com.livros.repository.VwReportRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final VwReportRepository vwReportRepository;
    private final VwReportMapper vwReportMapper;

    @Transactional(readOnly = true)
    public List<ReportDTO> getReport() {
        List<VwReport> reports = vwReportRepository.findAll();

        return reports.stream()
                .map(vwReportMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ReportDTO getReportByLivroId(Integer livroId) {
        Optional<VwReport> report = vwReportRepository.findById(livroId);

        return report.map(vwReportMapper::toDto).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<ReportDTO> getReportWithFilters(String titulo, String autor, String assunto, Double valorMin, Double valorMax) {
        List<VwReport> reports = vwReportRepository.findByFiltros(titulo, autor, assunto, valorMin, valorMax);

        return reports.stream()
                .map(vwReportMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public byte[] generateReportPdf(String titulo, String autor, String assunto, Double valorMin, Double valorMax) {

        List<ReportDTO> reports;
        if(titulo == null && autor == null && assunto == null && valorMin == null && valorMax == null) {
            reports = getReport();
        }else{
            reports = getReportWithFilters(titulo, autor, assunto, valorMin, valorMax);
        }


        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4.rotate());
            PdfWriter.getInstance(document, baos);
            document.open();

            // Título do relatório
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.DARK_GRAY);
            Paragraph title = new Paragraph("Relatório de Livros", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // Data de geração
            Font dateFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.GRAY);
            String dataGeracao = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
            Paragraph dateParagraph = new Paragraph("Gerado em: " + dataGeracao, dateFont);
            dateParagraph.setAlignment(Element.ALIGN_RIGHT);
            dateParagraph.setSpacingAfter(20);
            document.add(dateParagraph);

            // Tabela
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{ 2.5f, 2f, 2f, 1f});

            // Cabeçalho da tabela
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, BaseColor.WHITE);
            BaseColor headerColor = new BaseColor(63, 81, 181);

            addTableHeader(table, "Título", headerFont, headerColor);
            addTableHeader(table, "Autores", headerFont, headerColor);
            addTableHeader(table, "Assuntos", headerFont, headerColor);
            addTableHeader(table, "Valor (R$)", headerFont, headerColor);

            // Dados da tabela
            Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 9);
            for (ReportDTO report : reports) {
                addTableCell(table, report.getTituloLivro(), cellFont);
                addTableCell(table, report.getNomesAutores() != null ? report.getNomesAutores() : "-", cellFont);
                addTableCell(table, report.getDescricoesAssuntos() != null ? report.getDescricoesAssuntos() : "-", cellFont);
                addTableCell(table, report.getValorLivro() != null ? String.format("%.2f", report.getValorLivro()) : "-", cellFont);
            }

            document.add(table);

            // Rodapé
            Font footerFont = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, BaseColor.GRAY);
            Paragraph footer = new Paragraph("\nTotal de livros: " + reports.size(), footerFont);
            footer.setSpacingBefore(20);
            document.add(footer);

            document.close();
            return baos.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar PDF do relatório", e);
        }
    }

    private void addTableHeader(PdfPTable table, String text, Font font, BaseColor backgroundColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(backgroundColor);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(8);
        table.addCell(cell);
    }

    private void addTableCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        table.addCell(cell);
    }
}
