package br.com.livros.controller;

import br.com.livros.dto.ReportDTO;
import br.com.livros.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    public ResponseEntity<List<ReportDTO>> getReport() {
        List<ReportDTO> report = reportService.getReport();
        return ResponseEntity.ok(report);
    }

    @GetMapping("/{livroId}")
    public ResponseEntity<ReportDTO> getReportByLivroId(@PathVariable Integer livroId) {
        ReportDTO report = reportService.getReportByLivroId(livroId);
        if (report == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(report);
    }

    @GetMapping("/pdf")
    public ResponseEntity<byte[]> getReportPdf() {
        byte[] pdfBytes = reportService.generateReportPdf();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "relatorio-livros.pdf");
        headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdfBytes);
    }
}
