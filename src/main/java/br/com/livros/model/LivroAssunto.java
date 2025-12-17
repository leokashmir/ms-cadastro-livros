package br.com.livros.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "livro_assunto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@IdClass(LivroAssuntoId.class)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class LivroAssunto {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livro_codi", nullable = false)
    private Livro livro;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assunto_codas", nullable = false)
    private Assunto assunto;


    @Column(name = "data_classificacao")
    @Builder.Default
    private LocalDateTime dataClassificacao = LocalDateTime.now();

    @Column(name = "relevancia")
    private Integer relevancia;

    @PrePersist
    protected void onCreate() {
        if (dataClassificacao == null) {
            dataClassificacao = LocalDateTime.now();
        }
    }
}
