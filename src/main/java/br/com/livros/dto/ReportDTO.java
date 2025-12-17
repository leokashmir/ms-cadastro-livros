package br.com.livros.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReportDTO {

    private Integer livroId;
    private String tituloLivro;
    private String nomesAutores;
    private String descricoesAssuntos;
    private Double valorLivro;
}
