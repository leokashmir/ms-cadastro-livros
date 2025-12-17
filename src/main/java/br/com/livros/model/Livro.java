package br.com.livros.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "livro")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "livro_seq")
    @SequenceGenerator(name = "livro_seq", sequenceName = "livro_codi_seq", allocationSize = 1)
    @Column(name = "codi")
    private Integer id;

    @NotBlank(message = "Título é obrigatório")
    @Size(max = 40, message = "Título deve ter no máximo 40 caracteres")
    @Column(name = "titulo", nullable = false, length = 40)
    private String titulo;

    @NotBlank(message = "Editora é obrigatória")
    @Size(max = 40, message = "Editora deve ter no máximo 40 caracteres")
    @Column(name = "editora", nullable = false, length = 40)
    private String editora;

    @Min(value = 1, message = "Edição deve ser maior que zero")
    @Column(name = "edicao", nullable = false)
    private Integer edicao;

    @Pattern(regexp = "\\d{4}", message = "Ano de publicação deve ter 4 dígitos")
    @Column(name = "anopublicacao", nullable = false, length = 4)
    private String anoPublicacao;

    @DecimalMin(value = "0.00", message = "Valor não pode ser negativo")
    @Digits(integer = 10, fraction = 2, message = "Valor deve ter no máximo 10 inteiros e 2 decimais")
    @Column(name = "valor", nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;


    @ManyToMany
    @JoinTable(
            name = "livro_autor",
            joinColumns = @JoinColumn(name = "livro_codi"),
            inverseJoinColumns = @JoinColumn(name = "autor_codau")
    )
    @Builder.Default
    private Set<Autor> autores = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "livro_assunto",
            joinColumns = @JoinColumn(name = "livro_codi"),
            inverseJoinColumns = @JoinColumn(name = "assunto_codas")
    )
    @Builder.Default
    private Set<Assunto> assuntos = new HashSet<>();
}
