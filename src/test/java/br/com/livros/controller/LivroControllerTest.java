package br.com.livros.controller;

import br.com.livros.dto.AutorDTO;
import br.com.livros.dto.AssuntoDTO;
import br.com.livros.dto.LivroDTO;
import br.com.livros.service.LivroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LivroControllerTest {

    @Mock
    private LivroService livroService;

    @InjectMocks
    private LivroController livroController;

    private LivroDTO livroDTO;
    private AutorDTO autorDTO;
    private AssuntoDTO assuntoDTO;

    @BeforeEach
    void setUp() {
        // Setup Autor
        autorDTO = new AutorDTO();
        autorDTO.setId(1);
        autorDTO.setNome("Isaac Asimov");

        // Setup Assunto
        assuntoDTO = new AssuntoDTO();
        assuntoDTO.setId(1);
        assuntoDTO.setDescricao("Ficção Científica");

        // Setup Livro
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
        LivroDTO livro2 = new LivroDTO();
        livro2.setId(2);
        livro2.setTitulo("Eu, Robô");
        livro2.setEditora("Aleph");
        livro2.setValor(new BigDecimal("39.90"));

        List<LivroDTO> livros = Arrays.asList(livroDTO, livro2);
        when(livroService.findAll()).thenReturn(livros);

        // Act
        ResponseEntity<List<LivroDTO>> response = livroController.findAll();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals("Fundação", response.getBody().get(0).getTitulo());
        assertEquals("Eu, Robô", response.getBody().get(1).getTitulo());
        verify(livroService, times(1)).findAll();
    }

    @Test
    void findAll_QuandoListaVazia_DeveRetornarListaVazia() {
        // Arrange
        when(livroService.findAll()).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<List<LivroDTO>> response = livroController.findAll();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(livroService, times(1)).findAll();
    }

    @Test
    void findById_QuandoLivroExiste_DeveRetornarLivro() {
        // Arrange
        when(livroService.findById(1)).thenReturn(Optional.of(livroDTO));

        // Act
        ResponseEntity<LivroDTO> response = livroController.findById(1);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getId());
        assertEquals("Fundação", response.getBody().getTitulo());
        assertEquals("Aleph", response.getBody().getEditora());
        assertEquals(1, response.getBody().getEdicao());
        assertEquals("1951", response.getBody().getAnoPublicacao());
        assertEquals(new BigDecimal("45.90"), response.getBody().getValor());
        verify(livroService, times(1)).findById(1);
    }

    @Test
    void findById_QuandoLivroNaoExiste_DeveRetornarNotFound() {
        // Arrange
        when(livroService.findById(999)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<LivroDTO> response = livroController.findById(999);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(livroService, times(1)).findById(999);
    }

    @Test
    void save_DeveRetornarLivroCriado() {
        // Arrange
        LivroDTO novoLivroDTO = new LivroDTO();
        novoLivroDTO.setTitulo("Eu, Robô");
        novoLivroDTO.setEditora("Aleph");
        novoLivroDTO.setEdicao(1);
        novoLivroDTO.setAnoPublicacao("1950");
        novoLivroDTO.setValor(new BigDecimal("39.90"));

        LivroDTO livroCriado = new LivroDTO();
        livroCriado.setId(2);
        livroCriado.setTitulo("Eu, Robô");
        livroCriado.setEditora("Aleph");
        livroCriado.setEdicao(1);
        livroCriado.setAnoPublicacao("1950");
        livroCriado.setValor(new BigDecimal("39.90"));

        when(livroService.saveNewBook(any(LivroDTO.class))).thenReturn(livroCriado);

        // Act
        ResponseEntity<LivroDTO> response = livroController.save(novoLivroDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().getId());
        assertEquals("Eu, Robô", response.getBody().getTitulo());
        assertEquals("Aleph", response.getBody().getEditora());
        assertEquals(new BigDecimal("39.90"), response.getBody().getValor());
        verify(livroService, times(1)).saveNewBook(any(LivroDTO.class));
    }

    @Test
    void save_ComAutoresEAssuntos_DeveRetornarLivroCriado() {
        // Arrange
        LivroDTO novoLivroDTO = new LivroDTO();
        novoLivroDTO.setTitulo("Fundação e Império");
        novoLivroDTO.setEditora("Aleph");
        novoLivroDTO.setEdicao(1);
        novoLivroDTO.setAnoPublicacao("1952");
        novoLivroDTO.setValor(new BigDecimal("49.90"));
        novoLivroDTO.setAutores(new HashSet<>(Arrays.asList(autorDTO)));
        novoLivroDTO.setAssuntos(new HashSet<>(Arrays.asList(assuntoDTO)));

        LivroDTO livroCriado = new LivroDTO();
        livroCriado.setId(3);
        livroCriado.setTitulo("Fundação e Império");
        livroCriado.setEditora("Aleph");
        livroCriado.setEdicao(1);
        livroCriado.setAnoPublicacao("1952");
        livroCriado.setValor(new BigDecimal("49.90"));
        livroCriado.setAutores(new HashSet<>(Arrays.asList(autorDTO)));
        livroCriado.setAssuntos(new HashSet<>(Arrays.asList(assuntoDTO)));

        when(livroService.saveNewBook(any(LivroDTO.class))).thenReturn(livroCriado);

        // Act
        ResponseEntity<LivroDTO> response = livroController.save(novoLivroDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().getId());
        assertEquals("Fundação e Império", response.getBody().getTitulo());
        assertNotNull(response.getBody().getAutores());
        assertEquals(1, response.getBody().getAutores().size());
        assertNotNull(response.getBody().getAssuntos());
        assertEquals(1, response.getBody().getAssuntos().size());
        verify(livroService, times(1)).saveNewBook(any(LivroDTO.class));
    }

    @Test
    void partialUpdate_QuandoLivroExiste_DeveRetornarLivroAtualizado() {
        // Arrange
        LivroDTO updateDTO = new LivroDTO();
        updateDTO.setTitulo("Fundação - Edição Revisada");
        updateDTO.setEdicao(2);
        updateDTO.setValor(new BigDecimal("49.90"));

        LivroDTO livroAtualizado = new LivroDTO();
        livroAtualizado.setId(1);
        livroAtualizado.setTitulo("Fundação - Edição Revisada");
        livroAtualizado.setEditora("Aleph");
        livroAtualizado.setEdicao(2);
        livroAtualizado.setAnoPublicacao("1951");
        livroAtualizado.setValor(new BigDecimal("49.90"));

        when(livroService.update(eq(1), any(LivroDTO.class))).thenReturn(Optional.of(livroAtualizado));

        // Act
        ResponseEntity<LivroDTO> response = livroController.partialUpdate(1, updateDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getId());
        assertEquals("Fundação - Edição Revisada", response.getBody().getTitulo());
        assertEquals(2, response.getBody().getEdicao());
        assertEquals(new BigDecimal("49.90"), response.getBody().getValor());
        verify(livroService, times(1)).update(eq(1), any(LivroDTO.class));
    }

    @Test
    void partialUpdate_QuandoLivroNaoExiste_DeveRetornarNotFound() {
        // Arrange
        LivroDTO updateDTO = new LivroDTO();
        updateDTO.setTitulo("Novo Título");

        when(livroService.update(eq(999), any(LivroDTO.class))).thenReturn(Optional.empty());

        // Act
        ResponseEntity<LivroDTO> response = livroController.partialUpdate(999, updateDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(livroService, times(1)).update(eq(999), any(LivroDTO.class));
    }

    @Test
    void partialUpdate_AtualizandoApenasTitulo_DeveRetornarLivroAtualizado() {
        // Arrange
        LivroDTO updateDTO = new LivroDTO();
        updateDTO.setTitulo("Novo Título");

        LivroDTO livroAtualizado = new LivroDTO();
        livroAtualizado.setId(1);
        livroAtualizado.setTitulo("Novo Título");
        livroAtualizado.setEditora("Aleph");
        livroAtualizado.setEdicao(1);
        livroAtualizado.setAnoPublicacao("1951");
        livroAtualizado.setValor(new BigDecimal("45.90"));

        when(livroService.update(eq(1), any(LivroDTO.class))).thenReturn(Optional.of(livroAtualizado));

        // Act
        ResponseEntity<LivroDTO> response = livroController.partialUpdate(1, updateDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Novo Título", response.getBody().getTitulo());
        verify(livroService, times(1)).update(eq(1), any(LivroDTO.class));
    }

    @Test
    void delete_QuandoLivroExiste_DeveRetornarNoContent() {
        // Arrange
        when(livroService.delete(1)).thenReturn(true);

        // Act
        ResponseEntity<Void> response = livroController.delete(1);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(livroService, times(1)).delete(1);
    }

    @Test
    void delete_QuandoLivroNaoExiste_DeveRetornarNotFound() {
        // Arrange
        when(livroService.delete(999)).thenReturn(false);

        // Act
        ResponseEntity<Void> response = livroController.delete(999);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(livroService, times(1)).delete(999);
    }
}
