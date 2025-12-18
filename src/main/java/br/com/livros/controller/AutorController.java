package br.com.livros.controller;

import br.com.livros.dto.AutorDTO;
import br.com.livros.model.Autor;
import br.com.livros.service.AutorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/autores")
@RequiredArgsConstructor
public class AutorController {

    private final AutorService autorService;

    @GetMapping
    public ResponseEntity<List<AutorDTO>> findAll() {
        List<AutorDTO> autores = autorService.findAll();
        return ResponseEntity.ok(autores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AutorDTO> findById(@PathVariable Integer id) {
        return autorService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<AutorDTO>> findByNome(@RequestParam String nome) {
        List<AutorDTO> autores = autorService.findByNome(nome);
        return ResponseEntity.ok(autores);
    }

    @PostMapping
    public ResponseEntity<AutorDTO> create(@Valid @RequestBody AutorDTO autor) {
        AutorDTO autorCreated = autorService.create(autor);
        return ResponseEntity.status(HttpStatus.CREATED).body(autorCreated);
    }


    @PatchMapping("/{id}")
    public ResponseEntity<AutorDTO> partialUpdate(@PathVariable Integer id, @RequestBody AutorDTO autor) {
        return  ResponseEntity.ok(autorService.partialUpdate(id, autor));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        if (autorService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }


}
