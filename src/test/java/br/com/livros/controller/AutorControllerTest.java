package br.com.livros.controller;

import br.com.livros.dto.AutorDTO;
import br.com.livros.service.AutorService;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutorControllerTest {

    @Mock
    private AutorService autorService;

    @InjectMocks
    private AutorController autorController;

    private AutorDTO autorDTO;

    @BeforeEach
    void setUp() {
        autorDTO = new AutorDTO();
        autorDTO.setId(1);
        autorDTO.setNome("Isaac Asimov");
    }

    @Test
    void findAll_DeveRetornarListaDeAutores() {
        // Arrange
        AutorDTO autor2 = new AutorDTO();
        autor2.setId(2);
        autor2.setNome("Arthur C. Clarke");

        List<AutorDTO> autores = Arrays.asList(autorDTO, autor2);
        when(autorService.findAll()).thenReturn(autores);

        // Act
        ResponseEntity<List<AutorDTO>> response = autorController.findAll();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals("Isaac Asimov", response.getBody().get(0).getNome());
        assertEquals("Arthur C. Clarke", response.getBody().get(1).getNome());
        verify(autorService, times(1)).findAll();
    }

    @Test
    void findAll_QuandoListaVazia_DeveRetornarListaVazia() {
        // Arrange
        when(autorService.findAll()).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<List<AutorDTO>> response = autorController.findAll();

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(autorService, times(1)).findAll();
    }

    @Test
    void findById_QuandoAutorExiste_DeveRetornarAutor() {
        // Arrange
        when(autorService.findById(1)).thenReturn(Optional.of(autorDTO));

        // Act
        ResponseEntity<AutorDTO> response = autorController.findById(1);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getId());
        assertEquals("Isaac Asimov", response.getBody().getNome());
        verify(autorService, times(1)).findById(1);
    }

    @Test
    void findById_QuandoAutorNaoExiste_DeveRetornarNotFound() {
        // Arrange
        when(autorService.findById(999)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<AutorDTO> response = autorController.findById(999);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(autorService, times(1)).findById(999);
    }

    @Test
    void findByNome_DeveRetornarListaDeAutores() {
        // Arrange
        AutorDTO autor2 = new AutorDTO();
        autor2.setId(2);
        autor2.setNome("Isaac Newton");

        List<AutorDTO> autores = Arrays.asList(autorDTO, autor2);
        when(autorService.findByNome("Isaac")).thenReturn(autores);

        // Act
        ResponseEntity<List<AutorDTO>> response = autorController.findByNome("Isaac");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertTrue(response.getBody().get(0).getNome().contains("Isaac"));
        assertTrue(response.getBody().get(1).getNome().contains("Isaac"));
        verify(autorService, times(1)).findByNome("Isaac");
    }

    @Test
    void findByNome_QuandoNenhumAutorEncontrado_DeveRetornarListaVazia() {
        // Arrange
        when(autorService.findByNome("Inexistente")).thenReturn(Collections.emptyList());

        // Act
        ResponseEntity<List<AutorDTO>> response = autorController.findByNome("Inexistente");

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());
        verify(autorService, times(1)).findByNome("Inexistente");
    }

    @Test
    void create_DeveRetornarAutorCriado() {
        // Arrange
        AutorDTO novoAutorDTO = new AutorDTO();
        novoAutorDTO.setNome("Philip K. Dick");

        AutorDTO autorCriado = new AutorDTO();
        autorCriado.setId(3);
        autorCriado.setNome("Philip K. Dick");

        when(autorService.create(any(AutorDTO.class))).thenReturn(autorCriado);

        // Act
        ResponseEntity<AutorDTO> response = autorController.create(novoAutorDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(3, response.getBody().getId());
        assertEquals("Philip K. Dick", response.getBody().getNome());
        verify(autorService, times(1)).create(any(AutorDTO.class));
    }

    @Test
    void partialUpdate_QuandoAutorExiste_DeveRetornarAutorAtualizado() {
        // Arrange
        AutorDTO updateDTO = new AutorDTO();
        updateDTO.setNome("Isaac Asimov Jr.");

        AutorDTO autorAtualizado = new AutorDTO();
        autorAtualizado.setId(1);
        autorAtualizado.setNome("Isaac Asimov Jr.");

        when(autorService.partialUpdate(eq(1), any(AutorDTO.class))).thenReturn(autorAtualizado);

        // Act
        ResponseEntity<AutorDTO> response = autorController.partialUpdate(1, updateDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().getId());
        assertEquals("Isaac Asimov Jr.", response.getBody().getNome());
        verify(autorService, times(1)).partialUpdate(eq(1), any(AutorDTO.class));
    }

    @Test
    void partialUpdate_QuandoAutorNaoExiste_DeveRetornarNull() {
        // Arrange
        AutorDTO updateDTO = new AutorDTO();
        updateDTO.setNome("Novo Nome");

        when(autorService.partialUpdate(eq(999), any(AutorDTO.class))).thenReturn(null);

        // Act
        ResponseEntity<AutorDTO> response = autorController.partialUpdate(999, updateDTO);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNull(response.getBody());
        verify(autorService, times(1)).partialUpdate(eq(999), any(AutorDTO.class));
    }

    @Test
    void delete_QuandoAutorExiste_DeveRetornarNoContent() {
        // Arrange
        when(autorService.delete(1)).thenReturn(true);

        // Act
        ResponseEntity<Void> response = autorController.delete(1);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
        verify(autorService, times(1)).delete(1);
    }

    @Test
    void delete_QuandoAutorNaoExiste_DeveRetornarNotFound() {
        // Arrange
        when(autorService.delete(999)).thenReturn(false);

        // Act
        ResponseEntity<Void> response = autorController.delete(999);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(autorService, times(1)).delete(999);
    }
}
