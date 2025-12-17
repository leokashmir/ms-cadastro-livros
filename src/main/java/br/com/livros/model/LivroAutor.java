package br.com.livros.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "livro_autor")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@IdClass(LivroAutorId.class)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class LivroAutor {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livro_codi", nullable = false)
    @EqualsAndHashCode.Include
    private Livro livro;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "autor_codau", nullable = false)
    @EqualsAndHashCode.Include
    private Autor autor;

    // Atributos adicionais da relação (se necessário)
    @Column(name = "data_associacao")
    @Builder.Default
    private LocalDateTime dataAssociacao = LocalDateTime.now();

    @Column(name = "ordem_autoria")
    private Integer ordemAutoria;  // Para definir ordem dos autores

    @PrePersist
    protected void onCreate() {
        if (dataAssociacao == null) {
            dataAssociacao = LocalDateTime.now();
        }
    }

    @Override
    public String toString() {
        return "LivroAutor{" +
                "livroId=" + (livro != null ? livro.getId() : null) +
                ", autorId=" + (autor != null ? autor.getId() : null) +
                ", dataAssociacao=" + dataAssociacao +
                ", ordemAutoria=" + ordemAutoria +
                '}';
    }
}
