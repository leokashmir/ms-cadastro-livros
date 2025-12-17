package br.com.livros.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LivroAssuntoDTO {

    @NotNull(message = "ID do livro é obrigatório")
    private Integer livroId;

    @NotNull(message = "ID do assunto é obrigatório")
    private Integer assuntoId;

    private String livroTitulo;

    private String assuntoDescricao;

    private LocalDateTime dataClassificacao;

    @Min(value = 1, message = "Relevância deve ser no mínimo 1")
    @Max(value = 10, message = "Relevância deve ser no máximo 10")
    private Integer relevancia;
}
