package br.com.livros.mapper;

import br.com.livros.dto.LivroDTO;
import br.com.livros.model.Livro;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface LivroMapper {

    LivroDTO toDto(Livro livro);
    Livro toEntity(LivroDTO livroDTO);
}
