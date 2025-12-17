package br.com.livros.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class LivroAssuntoId implements Serializable {
    private Integer livro;
    private Integer assunto;
}