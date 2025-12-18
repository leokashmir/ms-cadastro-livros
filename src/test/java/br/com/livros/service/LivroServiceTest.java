package br.com.livros.service;

import br.com.livros.dto.AutorDTO;
import br.com.livros.dto.AssuntoDTO;
import br.com.livros.dto.LivroDTO;
import br.com.livros.exceptions.DuplicateBookException;
import br.com.livros.mapper.LivroMapper;
import br.com.livros.model.Autor;
import br.com.livros.model.Assunto;
import br.com.livros.model.Livro;
import br.com.livros.repository.LivroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LivroServiceTest {

    @Mock
    private LivroRepository livroRepository;

    @Mock
    private LivroMapper livroMapper;

    @InjectMocks
    private LivroService livroService;

    private Livro livro;
    private LivroDTO livroDTO;
    private Autor autor;
    private AutorDTO autorDTO;
    private Assunto assunto;
    private AssuntoDTO assuntoDTO;

    @BeforeEach
    void setUp() {
        // Setup Autor
        autor = Autor.builder()
                .id(1)
                .nome("Isaac Asimov")
                .build();

        autorDTO = new AutorDTO();
        autorDTO.setId(1);
        autorDTO.setNome("Isaac Asimov");

        // Setup Assunto
        assunto = Assunto.builder()
                .id(1)
                .descricao("Ficção Científica")
                .build();

        assuntoDTO = new AssuntoDTO();
        assuntoDTO.setId(1);
        assuntoDTO.setDescricao("Ficção Científica");

        // Setup Livro
        livro = Livro.builder()
                .id(1)
                .titulo("Fundação")
                .editora("Aleph")
                .edicao(1)
                .anoPublicacao("1951")
                .valor(new BigDecimal("45.90"))
                .autores(new HashSet<>(Arrays.asList(autor)))
                .assuntos(new HashSet<>(Arrays.asList(assunto)))
                .build();

        // Setup LivroDTO
        livroDTO = new LivroDTO();
        livroDTO.setId(1);
        livroDTO.setTitulo("Fundação");
        livroDTO.setEditora("Aleph");
        livroDTO.setEdicao(1);
        livroDTO.setAnoPublicacao("1951");
        livroDTO.setValor(new BigDecimal("45.90"));
        livroDTO.setAutores(new HashSet<>(Arrays.asList(autorDTO)));
        livroDTO.setAssuntos(new HashSet<>(Arrays.asList(assuntoDTO)));
    }

    @Test
    void findAll_DeveRetornarListaDeLivros() {
        // Arrange
        Livro livro2 = Livro.builder()
                .id(2)
                .titulo("Eu, Robô")
                .editora("Aleph")
                .edicao(1)
                .anoPublicacao("1950")
                .valor(new BigDecimal("39.90"))
                .build();

        LivroDTO livroDTO2 = new LivroDTO();
        livroDTO2.setId(2);
        livroDTO2.setTitulo("Eu, Robô");

        when(livroRepository.findAll()).thenReturn(Arrays.asList(livro, livro2));
        when(livroMapper.toDto(livro)).thenReturn(livroDTO);
        when(livroMapper.toDto(livro2)).thenReturn(livroDTO2);

        // Act
        List<LivroDTO> result = livroService.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Fundação", result.get(0).getTitulo());
        assertEquals("Eu, Robô", result.get(1).getTitulo());
        verify(livroRepository, times(1)).findAll();
    }

    @Test
    void findById_QuandoLivroExiste_DeveRetornarLivroDTO() {
        // Arrange
        when(livroRepository.findById(1)).thenReturn(Optional.of(livro));
        when(livroMapper.toDto(livro)).thenReturn(livroDTO);

        // Act
        Optional<LivroDTO> result = livroService.findById(1);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
        assertEquals("Fundação", result.get().getTitulo());
        assertEquals("Aleph", result.get().getEditora());
        verify(livroRepository, times(1)).findById(1);
    }

    @Test
    void findById_QuandoLivroNaoExiste_DeveRetornarEmpty() {
        // Arrange
        when(livroRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        Optional<LivroDTO> result = livroService.findById(999);

        // Assert
        assertFalse(result.isPresent());
        verify(livroRepository, times(1)).findById(999);
    }

    @Test
    void saveNewBook_QuandoLivroNaoExiste_DeveCriarLivro() {
        // Arrange
        LivroDTO novoLivroDTO = new LivroDTO();
        novoLivroDTO.setTitulo("Eu, Robô");
        novoLivroDTO.setEditora("Aleph");
        novoLivroDTO.setEdicao(1);
        novoLivroDTO.setAnoPublicacao("1950");
        novoLivroDTO.setValor(new BigDecimal("39.90"));

        Livro novoLivro = Livro.builder()
                .titulo("Eu, Robô")
                .editora("Aleph")
                .edicao(1)
                .anoPublicacao("1950")
                .valor(new BigDecimal("39.90"))
                .build();

        Livro livroSalvo = Livro.builder()
                .id(2)
                .titulo("Eu, Robô")
                .editora("Aleph")
                .edicao(1)
                .anoPublicacao("1950")
                .valor(new BigDecimal("39.90"))
                .build();

        LivroDTO livroSalvoDTO = new LivroDTO();
        livroSalvoDTO.setId(2);
        livroSalvoDTO.setTitulo("Eu, Robô");

        when(livroRepository.existsByTitulo("Eu, Robô")).thenReturn(false);
        when(livroMapper.toEntity(novoLivroDTO)).thenReturn(novoLivro);
        when(livroRepository.save(novoLivro)).thenReturn(livroSalvo);
        when(livroMapper.toDto(livroSalvo)).thenReturn(livroSalvoDTO);

        // Act
        LivroDTO result = livroService.saveNewBook(novoLivroDTO);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getId());
        assertEquals("Eu, Robô", result.getTitulo());
        verify(livroRepository, times(1)).existsByTitulo("Eu, Robô");
        verify(livroRepository, times(1)).save(novoLivro);
    }

    @Test
    void saveNewBook_QuandoLivroJaExiste_DeveLancarDuplicateBookException() {
        // Arrange
        LivroDTO novoLivroDTO = new LivroDTO();
        novoLivroDTO.setTitulo("Fundação");

        when(livroRepository.existsByTitulo("Fundação")).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateBookException.class, () -> {
            livroService.saveNewBook(novoLivroDTO);
        });

        verify(livroRepository, times(1)).existsByTitulo("Fundação");
        verify(livroRepository, never()).save(any(Livro.class));
    }

    @Test
    void update_QuandoLivroExiste_DeveAtualizarLivro() {
        // Arrange
        LivroDTO updateDTO = new LivroDTO();
        updateDTO.setTitulo("Fundação - Edição Revisada");
        updateDTO.setEditora("Aleph");
        updateDTO.setEdicao(2);
        updateDTO.setValor(new BigDecimal("49.90"));

        Livro livroAtualizado = Livro.builder()
                .id(1)
                .titulo("Fundação - Edição Revisada")
                .editora("Aleph")
                .edicao(2)
                .anoPublicacao("1951")
                .valor(new BigDecimal("49.90"))
                .build();

        LivroDTO livroAtualizadoDTO = new LivroDTO();
        livroAtualizadoDTO.setId(1);
        livroAtualizadoDTO.setTitulo("Fundação - Edição Revisada");
        livroAtualizadoDTO.setEdicao(2);
        livroAtualizadoDTO.setValor(new BigDecimal("49.90"));

        when(livroRepository.findById(1)).thenReturn(Optional.of(livro));
        when(livroRepository.save(livro)).thenReturn(livroAtualizado);
        when(livroMapper.toDto(livroAtualizado)).thenReturn(livroAtualizadoDTO);

        // Act
        Optional<LivroDTO> result = livroService.update(1, updateDTO);

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Fundação - Edição Revisada", result.get().getTitulo());
        assertEquals(2, result.get().getEdicao());
        assertEquals(new BigDecimal("49.90"), result.get().getValor());
        verify(livroRepository, times(1)).findById(1);
        verify(livroRepository, times(1)).save(livro);
    }

    @Test
    void update_QuandoLivroNaoExiste_DeveRetornarEmpty() {
        // Arrange
        LivroDTO updateDTO = new LivroDTO();
        updateDTO.setTitulo("Novo Título");

        when(livroRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        Optional<LivroDTO> result = livroService.update(999, updateDTO);

        // Assert
        assertFalse(result.isPresent());
        verify(livroRepository, times(1)).findById(999);
        verify(livroRepository, never()).save(any(Livro.class));
    }

    @Test
    void update_QuandoAtualizaAutores_DeveAtualizarAutores() {
        // Arrange
        AutorDTO novoAutorDTO = new AutorDTO();
        novoAutorDTO.setId(2);
        novoAutorDTO.setNome("Arthur C. Clarke");

        LivroDTO updateDTO = new LivroDTO();
        updateDTO.setAutores(new HashSet<>(Arrays.asList(novoAutorDTO)));

        Autor novoAutor = Autor.builder()
                .id(2)
                .nome("Arthur C. Clarke")
                .build();

        Livro livroComNovoAutor = Livro.builder()
                .autores(new HashSet<>(Arrays.asList(novoAutor)))
                .build();

        when(livroRepository.findById(1)).thenReturn(Optional.of(livro));
        when(livroMapper.toEntity(updateDTO)).thenReturn(livroComNovoAutor);
        when(livroRepository.save(livro)).thenReturn(livro);
        when(livroMapper.toDto(livro)).thenReturn(livroDTO);

        // Act
        Optional<LivroDTO> result = livroService.update(1, updateDTO);

        // Assert
        assertTrue(result.isPresent());
        verify(livroRepository, times(1)).findById(1);
        verify(livroMapper, times(1)).toEntity(updateDTO);
        verify(livroRepository, times(1)).save(livro);
    }

    @Test
    void update_QuandoAtualizaAssuntos_DeveAtualizarAssuntos() {
        // Arrange
        AssuntoDTO novoAssuntoDTO = new AssuntoDTO();
        novoAssuntoDTO.setId(2);
        novoAssuntoDTO.setDescricao("Aventura");

        LivroDTO updateDTO = new LivroDTO();
        updateDTO.setAssuntos(new HashSet<>(Arrays.asList(novoAssuntoDTO)));

        Assunto novoAssunto = Assunto.builder()
                .id(2)
                .descricao("Aventura")
                .build();

        Livro livroComNovoAssunto = Livro.builder()
                .assuntos(new HashSet<>(Arrays.asList(novoAssunto)))
                .build();

        when(livroRepository.findById(1)).thenReturn(Optional.of(livro));
        when(livroMapper.toEntity(updateDTO)).thenReturn(livroComNovoAssunto);
        when(livroRepository.save(livro)).thenReturn(livro);
        when(livroMapper.toDto(livro)).thenReturn(livroDTO);

        // Act
        Optional<LivroDTO> result = livroService.update(1, updateDTO);

        // Assert
        assertTrue(result.isPresent());
        verify(livroRepository, times(1)).findById(1);
        verify(livroMapper, times(1)).toEntity(updateDTO);
        verify(livroRepository, times(1)).save(livro);
    }

    @Test
    void delete_QuandoLivroExiste_DeveRetornarTrue() {
        // Arrange
        when(livroRepository.findById(1)).thenReturn(Optional.of(livro));
        doNothing().when(livroRepository).delete(livro);

        // Act
        boolean result = livroService.delete(1);

        // Assert
        assertTrue(result);
        verify(livroRepository, times(1)).findById(1);
        verify(livroRepository, times(1)).delete(livro);
    }

    @Test
    void delete_QuandoLivroNaoExiste_DeveRetornarFalse() {
        // Arrange
        when(livroRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        boolean result = livroService.delete(999);

        // Assert
        assertFalse(result);
        verify(livroRepository, times(1)).findById(999);
        verify(livroRepository, never()).delete(any(Livro.class));
    }

    @Test
    void update_QuandoApenasAtualizaTitulo_DeveAtualizarApenasOTitulo() {
        // Arrange
        LivroDTO updateDTO = new LivroDTO();
        updateDTO.setTitulo("Novo Título");

        when(livroRepository.findById(1)).thenReturn(Optional.of(livro));
        when(livroRepository.save(livro)).thenReturn(livro);
        when(livroMapper.toDto(livro)).thenReturn(livroDTO);

        // Act
        Optional<LivroDTO> result = livroService.update(1, updateDTO);

        // Assert
        assertTrue(result.isPresent());
        verify(livroRepository, times(1)).findById(1);
        verify(livroRepository, times(1)).save(livro);
    }

    @Test
    void update_QuandoApenasAtualizaEditora_DeveAtualizarApenasAEditora() {
        // Arrange
        LivroDTO updateDTO = new LivroDTO();
        updateDTO.setEditora("Nova Editora");

        when(livroRepository.findById(1)).thenReturn(Optional.of(livro));
        when(livroRepository.save(livro)).thenReturn(livro);
        when(livroMapper.toDto(livro)).thenReturn(livroDTO);

        // Act
        Optional<LivroDTO> result = livroService.update(1, updateDTO);

        // Assert
        assertTrue(result.isPresent());
        verify(livroRepository, times(1)).findById(1);
        verify(livroRepository, times(1)).save(livro);
    }

    @Test
    void update_QuandoApenasAtualizaAnoPublicacao_DeveAtualizarApenasOAno() {
        // Arrange
        LivroDTO updateDTO = new LivroDTO();
        updateDTO.setAnoPublicacao("2023");

        when(livroRepository.findById(1)).thenReturn(Optional.of(livro));
        when(livroRepository.save(livro)).thenReturn(livro);
        when(livroMapper.toDto(livro)).thenReturn(livroDTO);

        // Act
        Optional<LivroDTO> result = livroService.update(1, updateDTO);

        // Assert
        assertTrue(result.isPresent());
        verify(livroRepository, times(1)).findById(1);
        verify(livroRepository, times(1)).save(livro);
    }
}
