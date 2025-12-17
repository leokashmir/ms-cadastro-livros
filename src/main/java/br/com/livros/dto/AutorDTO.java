package br.com.livros.dto;

import br.com.livros.model.Autor;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AutorDTO {

    private Integer id;

    @NotBlank(message = "Nome do autor é obrigatório")
    @Size(max = 40, message = "Nome do autor deve ter no máximo 40 caracteres")
    private String nome;


}
