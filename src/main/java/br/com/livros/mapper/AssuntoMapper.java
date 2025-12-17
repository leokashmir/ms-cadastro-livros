package br.com.livros.mapper;

import br.com.livros.dto.AssuntoDTO;
import br.com.livros.model.Assunto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AssuntoMapper {

    AssuntoDTO toDto(Assunto assunto);
    Assunto toEntity(AssuntoDTO assuntoDTO);
}
