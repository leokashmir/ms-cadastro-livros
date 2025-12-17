package br.com.livros.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LivroDTO {

    private Integer id;

    @NotBlank(message = "Título é obrigatório")
    @Size(max = 40, message = "Título deve ter no máximo 40 caracteres")
    private String titulo;

    @NotBlank(message = "Editora é obrigatória")
    @Size(max = 40, message = "Editora deve ter no máximo 40 caracteres")
    private String editora;

    @NotNull(message = "Edição é obrigatória")
    @Min(value = 1, message = "Edição deve ser maior que zero")
    private Integer edicao;

    @NotBlank(message = "Ano de publicação é obrigatório")
    @Pattern(regexp = "\\d{4}", message = "Ano de publicação deve ter 4 dígitos")
    private String anoPublicacao;

    @NotNull(message = "Valor é obrigatório")
    @DecimalMin(value = "0.00", message = "Valor não pode ser negativo")
    @Digits(integer = 10, fraction = 2, message = "Valor deve ter no máximo 10 inteiros e 2 decimais")
    private BigDecimal valor;

    @Builder.Default
    private Set<AutorDTO> autores = new HashSet<>();

    @Builder.Default
    private Set<AssuntoDTO> assuntos = new HashSet<>();


}
