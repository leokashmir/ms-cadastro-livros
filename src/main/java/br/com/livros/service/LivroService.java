package br.com.livros.service;

import br.com.livros.dto.LivroDTO;
import br.com.livros.exceptions.DuplicateBookException;
import br.com.livros.mapper.LivroMapper;
import br.com.livros.model.Livro;
import br.com.livros.repository.LivroRepository;
import br.com.livros.repository.LivroRepositoryCustom;
import br.com.livros.repository.impl.LivroRepositoryCustomImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LivroService {

    private final LivroRepository livroRepository;
    private final LivroMapper livroMapper;


    @Transactional(readOnly = true)
    public List<LivroDTO> findAll() {
        List<Livro> livros = livroRepository.findAll();
        return livros.stream().map(livroMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Optional<LivroDTO> findById(Integer id) {
        return livroRepository.findById(id).map(livroMapper::toDto);
    }


    @Transactional
    public LivroDTO saveNewBook(LivroDTO livro) {
        if (livroRepository.existsByTitulo(livro.getTitulo())) {
            throw new DuplicateBookException("Livro com título já existente");
        }
        var livroSalvo = livroRepository.save(livroMapper.toEntity(livro));
        return livroMapper.toDto(livroSalvo);
    }


    @Transactional
    public Optional<LivroDTO> update(Integer id, LivroDTO livro) {
        return livroRepository.findById(id)
                .map(livroExistente -> {
                    if (livro.getTitulo() != null) {
                        livroExistente.setTitulo(livro.getTitulo());
                    }
                    if (livro.getEditora() != null) {
                        livroExistente.setEditora(livro.getEditora());
                    }
                    if (livro.getEdicao() != null) {
                        livroExistente.setEdicao(livro.getEdicao());
                    }
                    if (livro.getAnoPublicacao() != null) {
                        livroExistente.setAnoPublicacao(livro.getAnoPublicacao());
                    }
                    if (livro.getValor() != null) {
                        livroExistente.setValor(livro.getValor());
                    }
                    if (livro.getAutores() != null && !livro.getAutores().isEmpty()) {
                        Livro livroComAutores = livroMapper.toEntity(livro);
                        livroExistente.setAutores(livroComAutores.getAutores());
                    }
                    if (livro.getAssuntos() != null && !livro.getAssuntos().isEmpty()) {
                        Livro livroComAssuntos = livroMapper.toEntity(livro);
                        livroExistente.setAssuntos(livroComAssuntos.getAssuntos());
                    }
                    Livro livroSalvo = livroRepository.save(livroExistente);
                    return livroMapper.toDto(livroSalvo);
                });
    }

    @Transactional
    public boolean delete(Integer id) {
        return livroRepository.findById(id)
                .map(livro -> {
                    livroRepository.delete(livro);
                    return true;
                })
                .orElse(false);
    }

}
