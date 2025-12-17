package br.com.livros.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "assunto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Assunto {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "assunto_seq")
    @SequenceGenerator(name = "assunto_seq", sequenceName = "assunto_codas_seq", allocationSize = 1)
    @Column(name = "codas")
    @EqualsAndHashCode.Include
    private Integer id;

    @Column(name = "descricao", nullable = false, length = 20)
    private String descricao;

    // Relação ManyToMany com Livro (através da tabela intermediária)
    @ManyToMany(mappedBy = "assuntos")
    @Builder.Default
    private Set<Livro> livros = new HashSet<>();
}
