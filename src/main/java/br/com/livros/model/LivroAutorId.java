package br.com.livros.model;

import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LivroAutorId implements Serializable {
    private Integer livro;
    private Integer autor;
}