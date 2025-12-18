package br.com.livros.controller;

import br.com.livros.dto.AssuntoDTO;
import br.com.livros.dto.LivroDTO;
import br.com.livros.model.Assunto;
import br.com.livros.service.AssuntoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assuntos")
@RequiredArgsConstructor
public class AssuntoController {

    private final AssuntoService assuntoService;

    @GetMapping
    public ResponseEntity<List<AssuntoDTO>> findAll() {
        List<AssuntoDTO> assuntos = assuntoService.findAll();
        return ResponseEntity.ok(assuntos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssuntoDTO> findById(@PathVariable Integer id) {
        AssuntoDTO assunto = assuntoService.findById(id);
        return assunto != null ? ResponseEntity.ok(assunto) : ResponseEntity.notFound().build();

    }

    @GetMapping("/search")
    public ResponseEntity<List<AssuntoDTO>> findByDescricao(@RequestParam String descricao) {
        List<AssuntoDTO> assuntos = assuntoService.findByDescricao(descricao);
        return ResponseEntity.ok(assuntos);
    }

    @PostMapping
    public ResponseEntity<AssuntoDTO> create(@Valid @RequestBody AssuntoDTO assunto) {
        AssuntoDTO assuntoCreated = assuntoService.create(assunto);
        return ResponseEntity.status(HttpStatus.CREATED).body(assuntoCreated);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<AssuntoDTO> partialUpdate(@PathVariable Integer id, @RequestBody AssuntoDTO assunto) {
        AssuntoDTO assuntoUpdated = assuntoService.partialUpdate(id, assunto);
        return assuntoUpdated != null ? ResponseEntity.ok(assuntoUpdated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (assuntoService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

}
