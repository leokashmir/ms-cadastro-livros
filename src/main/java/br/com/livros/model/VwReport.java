package br.com.livros.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;


@Entity
@Table(name = "vw_report")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VwReport {

    @Id
    @Column(name = "id")
    private Integer livroId;

    @Column(name = "titulo_livro")
    private String tituloLivro;

    @Column(name = "nomes_autores")
    private String nomesAutores;

    @Column(name = "descricoes_assuntos")
    private String descricoesAssuntos;

    @Column(name = "valor_livro")
    private Double valorLivro;


}