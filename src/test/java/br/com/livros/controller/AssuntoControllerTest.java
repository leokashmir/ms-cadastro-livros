package br.com.livros.controller;

import br.com.livros.dto.AssuntoDTO;
import br.com.livros.service.AssuntoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssuntoControllerTest {

    @Mock
    private AssuntoService assuntoService;

    @InjectMocks
    private AssuntoController assuntoController;

    private AssuntoDTO assuntoDTO;

    @BeforeEach
    void setUp() {
        assuntoDTO = new AssuntoDTO();
        assuntoDTO.setId(1);
        assuntoDTO.setDescricao("Ficção Científica");
    }

    @Test
    void findAll_DeveRetornarListaDeAssuntos() {
        // Arrange
        AssuntoDTO assunto2 = new AssuntoDTO();
        assunto2.setId(2);
        assunto2.setDescricao("Romance");

        List<AssuntoDTO> assuntos = Arrays.asList(assuntoDTO, assunto2);
        when(assuntoService.findAll()).thenReturn(assuntos);

        // Act
        ResponseEntity<List<AssuntoDTO>> response = assuntoController.findAll();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals("Ficção Científica", response.getBody().get(0).getDescricao());
        assertEquals("Romance", response.getBody().get(1).getDescricao());
        verify(assuntoService, times(1)).findAll();
    }

    @Test
    void findAll_QuandoListaVazia_DeveRetornarListaVazia() {
        // Arrange
        when(assuntoService.findAll()).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<List<AssuntoDTO>> response = assuntoController.findAll();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(assuntoService, times(1)).findAll();
    }

    @Test
    void findById_QuandoAssuntoExiste_DeveRetornarAssunto() {
        // Arrange
        when(assuntoService.findById(1)).thenReturn(assuntoDTO);

        // Act
        ResponseEntity<AssuntoDTO> response = assuntoController.findById(1);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getId());
        assertEquals("Ficção Científica", response.getBody().getDescricao());
        verify(assuntoService, times(1)).findById(1);
    }

    @Test
    void findById_QuandoAssuntoNaoExiste_DeveRetornarNotFound() {
        // Arrange
        when(assuntoService.findById(999)).thenReturn(null);

        // Act
        ResponseEntity<AssuntoDTO> response = assuntoController.findById(999);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(assuntoService, times(1)).findById(999);
    }

    @Test
    void findByDescricao_DeveRetornarListaDeAssuntos() {
        // Arrange
        AssuntoDTO assunto2 = new AssuntoDTO();
        assunto2.setId(2);
        assunto2.setDescricao("Ficção");

        List<AssuntoDTO> assuntos = Arrays.asList(assuntoDTO, assunto2);
        when(assuntoService.findByDescricao("Ficção")).thenReturn(assuntos);

        // Act
        ResponseEntity<List<AssuntoDTO>> response = assuntoController.findByDescricao("Ficção");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertTrue(response.getBody().get(0).getDescricao().contains("Ficção"));
        assertTrue(response.getBody().get(1).getDescricao().contains("Ficção"));
        verify(assuntoService, times(1)).findByDescricao("Ficção");
    }

    @Test
    void findByDescricao_QuandoNenhumAssuntoEncontrado_DeveRetornarListaVazia() {
        // Arrange
        when(assuntoService.findByDescricao("Inexistente")).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<List<AssuntoDTO>> response = assuntoController.findByDescricao("Inexistente");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(assuntoService, times(1)).findByDescricao("Inexistente");
    }

    @Test
    void create_DeveRetornarAssuntoCriado() {
        // Arrange
        AssuntoDTO novoAssuntoDTO = new AssuntoDTO();
        novoAssuntoDTO.setDescricao("Terror");

        AssuntoDTO assuntoCriado = new AssuntoDTO();
        assuntoCriado.setId(3);
        assuntoCriado.setDescricao("Terror");

        when(assuntoService.create(any(AssuntoDTO.class))).thenReturn(assuntoCriado);

        // Act
        ResponseEntity<AssuntoDTO> response = assuntoController.create(novoAssuntoDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().getId());
        assertEquals("Terror", response.getBody().getDescricao());
        verify(assuntoService, times(1)).create(any(AssuntoDTO.class));
    }

    @Test
    void partialUpdate_QuandoAssuntoExiste_DeveRetornarAssuntoAtualizado() {
        // Arrange
        AssuntoDTO updateDTO = new AssuntoDTO();
        updateDTO.setDescricao("Ficção Científica Moderna");

        AssuntoDTO assuntoAtualizado = new AssuntoDTO();
        assuntoAtualizado.setId(1);
        assuntoAtualizado.setDescricao("Ficção Científica Moderna");

        when(assuntoService.partialUpdate(eq(1), any(AssuntoDTO.class))).thenReturn(assuntoAtualizado);

        // Act
        ResponseEntity<AssuntoDTO> response = assuntoController.partialUpdate(1, updateDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getId());
        assertEquals("Ficção Científica Moderna", response.getBody().getDescricao());
        verify(assuntoService, times(1)).partialUpdate(eq(1), any(AssuntoDTO.class));
    }

    @Test
    void partialUpdate_QuandoAssuntoNaoExiste_DeveRetornarNotFound() {
        // Arrange
        AssuntoDTO updateDTO = new AssuntoDTO();
        updateDTO.setDescricao("Nova Descrição");

        when(assuntoService.partialUpdate(eq(999), any(AssuntoDTO.class))).thenReturn(null);

        // Act
        ResponseEntity<AssuntoDTO> response = assuntoController.partialUpdate(999, updateDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(assuntoService, times(1)).partialUpdate(eq(999), any(AssuntoDTO.class));
    }

    @Test
    void delete_QuandoAssuntoExiste_DeveRetornarNoContent() {
        // Arrange
        when(assuntoService.delete(1)).thenReturn(true);

        // Act
        ResponseEntity<Void> response = assuntoController.delete(1);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(assuntoService, times(1)).delete(1);
    }

    @Test
    void delete_QuandoAssuntoNaoExiste_DeveRetornarNotFound() {
        // Arrange
        when(assuntoService.delete(999)).thenReturn(false);

        // Act
        ResponseEntity<Void> response = assuntoController.delete(999);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(assuntoService, times(1)).delete(999);
    }
}
