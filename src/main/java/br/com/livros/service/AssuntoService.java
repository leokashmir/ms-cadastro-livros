package br.com.livros.service;

import br.com.livros.dto.AssuntoDTO;
import br.com.livros.exceptions.DuplicateSubjectException;
import br.com.livros.mapper.AssuntoMapper;
import br.com.livros.model.Assunto;
import br.com.livros.repository.AssuntoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AssuntoService {

    private final AssuntoRepository assuntoRepository;
    private final AssuntoMapper assuntoMapper;

    @Transactional(readOnly = true)
    public List<AssuntoDTO> findAll() {
        return assuntoRepository.findAll().stream().map(assuntoMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public AssuntoDTO findById(Integer id) {
        return assuntoRepository.findById(id).map(assuntoMapper::toDto).orElse(null);
    }

    @Transactional
    public AssuntoDTO create(AssuntoDTO assunto) {
        if (assuntoRepository.existsByDescricao(assunto.getDescricao())) {
            throw new DuplicateSubjectException("Assunto já existente");
        }
        var assuntoCreated = assuntoRepository.save(Assunto.builder().descricao(assunto.getDescricao()).build());
        return assuntoMapper.toDto(assuntoCreated);
    }


    @Transactional
    public AssuntoDTO partialUpdate(Integer id, AssuntoDTO assunto) {
        return assuntoRepository.findById(id)
                .map(assuntoExistente -> {
                    if (assunto.getDescricao() != null) {
                        assuntoExistente.setDescricao(assunto.getDescricao());
                    }
                    return assuntoMapper.toDto(assuntoRepository.save(assuntoExistente));
                })
                .orElse(null);
    }

    @Transactional
    public boolean delete(Integer id) {
        return assuntoRepository.findById(id)
                .map(assunto -> {
                    assuntoRepository.delete(assunto);
                    return true;
                })
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public boolean exists(Integer id) {
        return assuntoRepository.existsById(id);
    }

    @Transactional(readOnly = true)
    public List<AssuntoDTO> findByDescricao(String descricao) {
        return assuntoRepository.findByDescricaoContaining(descricao)
                .stream()
                .map(assuntoMapper::toDto)
                .toList();
    }

}
