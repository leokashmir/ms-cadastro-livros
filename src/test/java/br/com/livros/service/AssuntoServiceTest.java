package br.com.livros.service;

import br.com.livros.dto.AssuntoDTO;
import br.com.livros.exceptions.DuplicateSubjectException;
import br.com.livros.mapper.AssuntoMapper;
import br.com.livros.model.Assunto;
import br.com.livros.repository.AssuntoRepository;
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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssuntoServiceTest {

    @Mock
    private AssuntoRepository assuntoRepository;

    @Mock
    private AssuntoMapper assuntoMapper;

    @InjectMocks
    private AssuntoService assuntoService;

    private Assunto assunto;
    private AssuntoDTO assuntoDTO;

    @BeforeEach
    void setUp() {
        assunto = Assunto.builder()
                .id(1)
                .descricao("Ficção Científica")
                .build();

        assuntoDTO = new AssuntoDTO();
        assuntoDTO.setId(1);
        assuntoDTO.setDescricao("Ficção Científica");
    }

    @Test
    void findAll_DeveRetornarListaDeAssuntos() {
        // Arrange
        Assunto assunto2 = Assunto.builder()
                .id(2)
                .descricao("Romance")
                .build();

        AssuntoDTO assuntoDTO2 = new AssuntoDTO();
        assuntoDTO2.setId(2);
        assuntoDTO2.setDescricao("Romance");

        when(assuntoRepository.findAll()).thenReturn(Arrays.asList(assunto, assunto2));
        when(assuntoMapper.toDto(assunto)).thenReturn(assuntoDTO);
        when(assuntoMapper.toDto(assunto2)).thenReturn(assuntoDTO2);

        // Act
        List<AssuntoDTO> result = assuntoService.findAll();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Ficção Científica", result.get(0).getDescricao());
        assertEquals("Romance", result.get(1).getDescricao());
        verify(assuntoRepository, times(1)).findAll();
    }

    @Test
    void findById_QuandoAssuntoExiste_DeveRetornarAssuntoDTO() {
        // Arrange
        when(assuntoRepository.findById(1)).thenReturn(Optional.of(assunto));
        when(assuntoMapper.toDto(assunto)).thenReturn(assuntoDTO);

        // Act
        AssuntoDTO result = assuntoService.findById(1);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Ficção Científica", result.getDescricao());
        verify(assuntoRepository, times(1)).findById(1);
    }

    @Test
    void findById_QuandoAssuntoNaoExiste_DeveRetornarNull() {
        // Arrange
        when(assuntoRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        AssuntoDTO result = assuntoService.findById(999);

        // Assert
        assertNull(result);
        verify(assuntoRepository, times(1)).findById(999);
    }

    @Test
    void create_QuandoAssuntoNaoExiste_DeveCriarAssunto() {
        // Arrange
        AssuntoDTO novoAssuntoDTO = new AssuntoDTO();
        novoAssuntoDTO.setDescricao("Terror");

        Assunto novoAssunto = Assunto.builder()
                .descricao("Terror")
                .build();

        Assunto assuntoSalvo = Assunto.builder()
                .id(3)
                .descricao("Terror")
                .build();

        AssuntoDTO assuntoSalvoDTO = new AssuntoDTO();
        assuntoSalvoDTO.setId(3);
        assuntoSalvoDTO.setDescricao("Terror");

        when(assuntoRepository.existsByDescricao("Terror")).thenReturn(false);
        when(assuntoRepository.save(any(Assunto.class))).thenReturn(assuntoSalvo);
        when(assuntoMapper.toDto(assuntoSalvo)).thenReturn(assuntoSalvoDTO);

        // Act
        AssuntoDTO result = assuntoService.create(novoAssuntoDTO);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.getId());
        assertEquals("Terror", result.getDescricao());
        verify(assuntoRepository, times(1)).existsByDescricao("Terror");
        verify(assuntoRepository, times(1)).save(any(Assunto.class));
    }

    @Test
    void create_QuandoAssuntoJaExiste_DeveLancarDuplicateSubjectException() {
        // Arrange
        AssuntoDTO novoAssuntoDTO = new AssuntoDTO();
        novoAssuntoDTO.setDescricao("Ficção Científica");

        when(assuntoRepository.existsByDescricao("Ficção Científica")).thenReturn(true);

        // Act & Assert
        assertThrows(DuplicateSubjectException.class, () -> {
            assuntoService.create(novoAssuntoDTO);
        });

        verify(assuntoRepository, times(1)).existsByDescricao("Ficção Científica");
        verify(assuntoRepository, never()).save(any(Assunto.class));
    }

    @Test
    void partialUpdate_QuandoAssuntoExiste_DeveAtualizarAssunto() {
        // Arrange
        AssuntoDTO updateDTO = new AssuntoDTO();
        updateDTO.setDescricao("Ficção Científica Moderna");

        Assunto assuntoAtualizado = Assunto.builder()
                .id(1)
                .descricao("Ficção Científica Moderna")
                .build();

        AssuntoDTO assuntoAtualizadoDTO = new AssuntoDTO();
        assuntoAtualizadoDTO.setId(1);
        assuntoAtualizadoDTO.setDescricao("Ficção Científica Moderna");

        when(assuntoRepository.findById(1)).thenReturn(Optional.of(assunto));
        when(assuntoRepository.save(assunto)).thenReturn(assuntoAtualizado);
        when(assuntoMapper.toDto(assuntoAtualizado)).thenReturn(assuntoAtualizadoDTO);

        // Act
        AssuntoDTO result = assuntoService.partialUpdate(1, updateDTO);

        // Assert
        assertNotNull(result);
        assertEquals("Ficção Científica Moderna", result.getDescricao());
        verify(assuntoRepository, times(1)).findById(1);
        verify(assuntoRepository, times(1)).save(assunto);
    }

    @Test
    void partialUpdate_QuandoAssuntoNaoExiste_DeveRetornarNull() {
        // Arrange
        AssuntoDTO updateDTO = new AssuntoDTO();
        updateDTO.setDescricao("Nova Descrição");

        when(assuntoRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        AssuntoDTO result = assuntoService.partialUpdate(999, updateDTO);

        // Assert
        assertNull(result);
        verify(assuntoRepository, times(1)).findById(999);
        verify(assuntoRepository, never()).save(any(Assunto.class));
    }

    @Test
    void delete_QuandoAssuntoExiste_DeveRetornarTrue() {
        // Arrange
        when(assuntoRepository.findById(1)).thenReturn(Optional.of(assunto));
        doNothing().when(assuntoRepository).delete(assunto);

        // Act
        boolean result = assuntoService.delete(1);

        // Assert
        assertTrue(result);
        verify(assuntoRepository, times(1)).findById(1);
        verify(assuntoRepository, times(1)).delete(assunto);
    }

    @Test
    void delete_QuandoAssuntoNaoExiste_DeveRetornarFalse() {
        // Arrange
        when(assuntoRepository.findById(999)).thenReturn(Optional.empty());

        // Act
        boolean result = assuntoService.delete(999);

        // Assert
        assertFalse(result);
        verify(assuntoRepository, times(1)).findById(999);
        verify(assuntoRepository, never()).delete(any(Assunto.class));
    }

    @Test
    void exists_QuandoAssuntoExiste_DeveRetornarTrue() {
        // Arrange
        when(assuntoRepository.existsById(1)).thenReturn(true);

        // Act
        boolean result = assuntoService.exists(1);

        // Assert
        assertTrue(result);
        verify(assuntoRepository, times(1)).existsById(1);
    }

    @Test
    void exists_QuandoAssuntoNaoExiste_DeveRetornarFalse() {
        // Arrange
        when(assuntoRepository.existsById(999)).thenReturn(false);

        // Act
        boolean result = assuntoService.exists(999);

        // Assert
        assertFalse(result);
        verify(assuntoRepository, times(1)).existsById(999);
    }

    @Test
    void findByDescricao_DeveRetornarListaDeAssuntos() {
        // Arrange
        Assunto assunto2 = Assunto.builder()
                .id(2)
                .descricao("Ficção")
                .build();

        AssuntoDTO assuntoDTO2 = new AssuntoDTO();
        assuntoDTO2.setId(2);
        assuntoDTO2.setDescricao("Ficção");

        when(assuntoRepository.findByDescricaoContaining("Ficção"))
                .thenReturn(Arrays.asList(assunto, assunto2));
        when(assuntoMapper.toDto(assunto)).thenReturn(assuntoDTO);
        when(assuntoMapper.toDto(assunto2)).thenReturn(assuntoDTO2);

        // Act
        List<AssuntoDTO> result = assuntoService.findByDescricao("Ficção");

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(assuntoRepository, times(1)).findByDescricaoContaining("Ficção");
    }
}
