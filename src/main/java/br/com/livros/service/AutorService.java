package br.com.livros.service;

import br.com.livros.dto.AutorDTO;
import br.com.livros.exceptions.DuplicateAutorException;
import br.com.livros.mapper.AutorMapper;
import br.com.livros.model.Autor;
import br.com.livros.repository.AutorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AutorService {

    private final AutorRepository autorRepository;
    private final AutorMapper autorMapper;

    @Transactional(readOnly = true)
    public List<AutorDTO> findAll() {
        return autorRepository.findAll().stream().map(autorMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Optional<AutorDTO> findById(Integer id) {
        return autorRepository.findById(id).map(autorMapper::toDto);
    }

    @Transactional
    public AutorDTO create(AutorDTO autor) {
        if (autorRepository.existsByNome(autor.getNome())) {
            throw new DuplicateAutorException("Autor com nome já existente");
        }
        var autorEntity = autorRepository.save(Autor.builder().nome(autor.getNome()).build());
        return autorMapper.toDto(autorEntity);
    }

    @Transactional
    public AutorDTO partialUpdate(Integer id, AutorDTO autor) {
        return autorRepository.findById(id)
                .map(autorExistente -> {
                    if (autor.getNome() != null) {
                        autorExistente.setNome(autor.getNome());
                    }
                    return autorMapper.toDto(autorRepository.save(autorExistente));
                })
                .orElse(null);
    }

    @Transactional
    public boolean delete(Integer id) {
        return autorRepository.findById(id)
                .map(autor -> {
                    autorRepository.delete(autor);
                    return true;
                })
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public boolean exists(Integer id) {
        return autorRepository.existsById(id);
    }

    @Transactional(readOnly = true)
    public List<AutorDTO> findByNome(String nome) {
        return autorRepository.findByNomeContaining(nome)
                .stream()
                .map(autorMapper::toDto)
                .toList();
    }

}
