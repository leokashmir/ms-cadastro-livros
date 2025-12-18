package br.com.livros.service;

import br.com.livros.dto.AutorDTO;
import br.com.livros.exceptions.DuplicateAutorException;
import br.com.livros.mapper.AutorMapper;
import br.com.livros.model.Autor;
import br.com.livros.repository.AutorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutorServiceTest {

    @Mock
    private AutorRepository autorRepository;

    @Mock
    private AutorMapper autorMapper;

    @InjectMocks
    private AutorService autorService;

    private Autor autor;
    private AutorDTO autorDTO;

    @BeforeEach
    void setUp() {
        autor = Autor.builder()
                .id(1)
                .nome("Isaac Asimov")
                .build();

        autorDTO = new AutorDTO();
        autorDTO.setId(1);
        autorDTO.setNome("Isaac Asimov");
    }

    @Test
    void findAll_DeveRetornarListaDeAutores() {
        // Arrange
        Autor autor2 = Autor.builder()
                .id(2)
                .nome("Arthur C. Clarke")
                .build();

        AutorDTO autorDTO2 = new AutorDTO();
        autorDTO2.setId(2);
        autorDTO2.setNome("Arthur C. Clarke");

        when(autorRepository.findAll()).thenReturn(Arrays.asList(autor, autor2));
        when(autorMapper.toDto(autor)).thenReturn(autorDTO);
        when(autorMapper.toDto(autor2)).thenReturn(autorDTO2);

        // Act
        List<AutorDTO> result = autorService.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Isaac Asimov", result.get(0).getNome());
        assertEquals("Arthur C. Clarke", result.get(1).getNome());
        verify(autorRepository, times(1)).findAll();
    }

    @Test
    void findById_QuandoAutorExiste_DeveRetornarAutorDTO() {
        // Arrange
        when(autorRepository.findById(1)).thenReturn(Optional.of(autor));
        when(autorMapper.toDto(autor)).thenReturn(autorDTO);

        // Act
        Optional<AutorDTO> result = autorService.findById(1);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(1, result.get().getId());
        assertEquals("Isaac Asimov", result.get().getNome());
        verify(autorRepository, times(1)).findById(1);
    }

    @Test
    void findById_QuandoAutorNaoExiste_DeveRetornarEmpty() {
        // Arrange
        when(autorRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        Optional<AutorDTO> result = autorService.findById(999);

        // Assert
        assertFalse(result.isPresent());
        verify(autorRepository, times(1)).findById(999);
    }

    @Test
    void create_QuandoAutorNaoExiste_DeveCriarAutor() {
        // Arrange
        AutorDTO novoAutorDTO = new AutorDTO();
        novoAutorDTO.setNome("Philip K. Dick");

        Autor novoAutor = Autor.builder()
                .nome("Philip K. Dick")
                .build();

        Autor autorSalvo = Autor.builder()
                .id(3)
                .nome("Philip K. Dick")
                .build();

        AutorDTO autorSalvoDTO = new AutorDTO();
        autorSalvoDTO.setId(3);
        autorSalvoDTO.setNome("Philip K. Dick");

        when(autorRepository.existsByNome("Philip K. Dick")).thenReturn(false);
        when(autorRepository.save(any(Autor.class))).thenReturn(autorSalvo);
        when(autorMapper.toDto(autorSalvo)).thenReturn(autorSalvoDTO);

        // Act
        AutorDTO result = autorService.create(novoAutorDTO);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.getId());
        assertEquals("Philip K. Dick", result.getNome());
        verify(autorRepository, times(1)).existsByNome("Philip K. Dick");
        verify(autorRepository, times(1)).save(any(Autor.class));
    }

    @Test
    void create_QuandoAutorJaExiste_DeveLancarDuplicateAutorException() {
        // Arrange
        AutorDTO novoAutorDTO = new AutorDTO();
        novoAutorDTO.setNome("Isaac Asimov");

        when(autorRepository.existsByNome("Isaac Asimov")).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateAutorException.class, () -> {
            autorService.create(novoAutorDTO);
        });

        verify(autorRepository, times(1)).existsByNome("Isaac Asimov");
        verify(autorRepository, never()).save(any(Autor.class));
    }

    @Test
    void partialUpdate_QuandoAutorExiste_DeveAtualizarAutor() {
        // Arrange
        AutorDTO updateDTO = new AutorDTO();
        updateDTO.setNome("Isaac Asimov Jr.");

        Autor autorAtualizado = Autor.builder()
                .id(1)
                .nome("Isaac Asimov Jr.")
                .build();

        AutorDTO autorAtualizadoDTO = new AutorDTO();
        autorAtualizadoDTO.setId(1);
        autorAtualizadoDTO.setNome("Isaac Asimov Jr.");

        when(autorRepository.findById(1)).thenReturn(Optional.of(autor));
        when(autorRepository.save(autor)).thenReturn(autorAtualizado);
        when(autorMapper.toDto(autorAtualizado)).thenReturn(autorAtualizadoDTO);

        // Act
        AutorDTO result = autorService.partialUpdate(1, updateDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Isaac Asimov Jr.", result.getNome());
        verify(autorRepository, times(1)).findById(1);
        verify(autorRepository, times(1)).save(autor);
    }

    @Test
    void partialUpdate_QuandoAutorNaoExiste_DeveRetornarNull() {
        // Arrange
        AutorDTO updateDTO = new AutorDTO();
        updateDTO.setNome("Novo Nome");

        when(autorRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        AutorDTO result = autorService.partialUpdate(999, updateDTO);

        // Assert
        assertNull(result);
        verify(autorRepository, times(1)).findById(999);
        verify(autorRepository, never()).save(any(Autor.class));
    }

    @Test
    void delete_QuandoAutorExiste_DeveRetornarTrue() {
        // Arrange
        when(autorRepository.findById(1)).thenReturn(Optional.of(autor));
        doNothing().when(autorRepository).delete(autor);

        // Act
        boolean result = autorService.delete(1);

        // Assert
        assertTrue(result);
        verify(autorRepository, times(1)).findById(1);
        verify(autorRepository, times(1)).delete(autor);
    }

    @Test
    void delete_QuandoAutorNaoExiste_DeveRetornarFalse() {
        // Arrange
        when(autorRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        boolean result = autorService.delete(999);

        // Assert
        assertFalse(result);
        verify(autorRepository, times(1)).findById(999);
        verify(autorRepository, never()).delete(any(Autor.class));
    }

    @Test
    void exists_QuandoAutorExiste_DeveRetornarTrue() {
        // Arrange
        when(autorRepository.existsById(1)).thenReturn(true);

        // Act
        boolean result = autorService.exists(1);

        // Assert
        assertTrue(result);
        verify(autorRepository, times(1)).existsById(1);
    }

    @Test
    void exists_QuandoAutorNaoExiste_DeveRetornarFalse() {
        // Arrange
        when(autorRepository.existsById(999)).thenReturn(false);

        // Act
        boolean result = autorService.exists(999);

        // Assert
        assertFalse(result);
        verify(autorRepository, times(1)).existsById(999);
    }

    @Test
    void findByNome_DeveRetornarListaDeAutores() {
        // Arrange
        Autor autor2 = Autor.builder()
                .id(2)
                .nome("Isaac Newton")
                .build();

        AutorDTO autorDTO2 = new AutorDTO();
        autorDTO2.setId(2);
        autorDTO2.setNome("Isaac Newton");

        when(autorRepository.findByNomeContaining("Isaac"))
                .thenReturn(Arrays.asList(autor, autor2));
        when(autorMapper.toDto(autor)).thenReturn(autorDTO);
        when(autorMapper.toDto(autor2)).thenReturn(autorDTO2);

        // Act
        List<AutorDTO> result = autorService.findByNome("Isaac");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.get(0).getNome().contains("Isaac"));
        assertTrue(result.get(1).getNome().contains("Isaac"));
        verify(autorRepository, times(1)).findByNomeContaining("Isaac");
    }

    @Test
    void findByNome_QuandoNenhumAutorEncontrado_DeveRetornarListaVazia() {
        // Arrange
        when(autorRepository.findByNomeContaining("Inexistente"))
                .thenReturn(Arrays.asList());

        // Act
        List<AutorDTO> result = autorService.findByNome("Inexistente");

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(autorRepository, times(1)).findByNomeContaining("Inexistente");
    }
}
