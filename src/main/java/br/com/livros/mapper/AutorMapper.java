package br.com.livros.mapper;
import br.com.livros.dto.AutorDTO;
import br.com.livros.model.Autor;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface AutorMapper {

    AutorDTO toDto(Autor autor);
    Autor toEntity(AutorDTO autorDTO);
}
