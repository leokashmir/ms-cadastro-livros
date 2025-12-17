package br.com.livros.dto;

import br.com.livros.model.Assunto;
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
public class AssuntoDTO {

    private Integer id;

    @NotBlank(message = "Descrição do assunto é obrigatória")
    @Size(max = 20, message = "Descrição do assunto deve ter no máximo 20 caracteres")
    private String descricao;

}
