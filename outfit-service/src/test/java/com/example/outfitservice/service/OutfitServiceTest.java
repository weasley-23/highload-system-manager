package com.example.outfitservice.service;

import com.example.outfitservice.dto.OutfitDto;
import com.example.outfitservice.dto.OutfitItemLinkDto;
import com.example.outfitservice.dto.UserDto;
import com.example.outfitservice.entity.Outfit;
import com.example.outfitservice.entity.OutfitRole;
import com.example.outfitservice.exception.NotFoundException;
import com.example.outfitservice.mapper.OutfitMapper;
import com.example.outfitservice.repository.OutfitRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutfitServiceTest {

    @Mock
    private OutfitRepository outfitRepository;

    @Mock
    private OutfitMapper outfitMapper;

    @Mock
    private UserServiceClientWrapper userServiceClientWrapper;

    @InjectMocks
    private OutfitService outfitService;

    private Outfit outfit;
    private OutfitDto outfitDto;
    private UserDto userDto;

    @BeforeEach
    void setUp() {
        outfit = new Outfit();
        outfit.setId(1L);
        outfit.setTitle("Office outfit");
        outfit.setUserId(7L);

        outfitDto = new OutfitDto(
                1L,
                "Office outfit",
                7L,
                List.of(new OutfitItemLinkDto(10L, OutfitRole.TOP))
        );
        userDto = new UserDto(7L, "user@example.com", "Test User");
    }

    @Test
    void getOutfitsUpTo50_shouldReturnPagedResult() {
        when(outfitRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(outfit)));
        when(outfitMapper.toDto(outfit)).thenReturn(outfitDto);

        PagedResult<OutfitDto> result = outfitService.getOutfitsUpTo50(2, 100);

        assertThat(result.items()).containsExactly(outfitDto);
        assertThat(result.totalCount()).isEqualTo(1L);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(outfitRepository).findAll(pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageNumber()).isEqualTo(2);
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(50);
    }

    @Test
    void getInfiniteScroll_shouldCalculatePageFromOffsetAndLimit() {
        when(outfitRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(outfit)));
        when(outfitMapper.toDto(outfit)).thenReturn(outfitDto);

        List<OutfitDto> result = outfitService.getInfiniteScroll(75, 100);

        assertThat(result).containsExactly(outfitDto);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(outfitRepository).findAll(pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageNumber()).isEqualTo(1);
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(50);
    }

    @Test
    void getById_shouldReturnOutfit_whenExists() {
        when(outfitRepository.findById(1L)).thenReturn(Optional.of(outfit));
        when(outfitMapper.toDto(outfit)).thenReturn(outfitDto);

        OutfitDto result = outfitService.getById(1L);

        assertThat(result).isEqualTo(outfitDto);
        verify(outfitRepository).findById(1L);
        verify(outfitMapper).toDto(outfit);
    }

    @Test
    void getById_shouldThrowNotFoundException_whenMissing() {
        when(outfitRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> outfitService.getById(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Outfit not found with id: 99");

        verify(outfitMapper, never()).toDto(any());
    }

    @Test
    void create_shouldValidateUserAndSaveOutfit() {
        OutfitDto createDto = new OutfitDto(null, "Office outfit", 7L, outfitDto.items());
        when(userServiceClientWrapper.getUserById(7L)).thenReturn(userDto);
        when(outfitMapper.toEntity(createDto)).thenReturn(outfit);
        when(outfitRepository.save(outfit)).thenReturn(outfit);
        when(outfitMapper.toDto(outfit)).thenReturn(outfitDto);

        OutfitDto result = outfitService.create(createDto);

        assertThat(result).isEqualTo(outfitDto);
        verify(userServiceClientWrapper).getUserById(7L);
        verify(outfitMapper).toEntity(createDto);
        verify(outfitRepository).save(outfit);
    }

    @Test
    void create_shouldNotSave_whenUserValidationFails() {
        OutfitDto createDto = new OutfitDto(null, "Office outfit", 7L, outfitDto.items());
        when(userServiceClientWrapper.getUserById(7L))
                .thenThrow(new IllegalArgumentException("User does not exist"));

        assertThatThrownBy(() -> outfitService.create(createDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User does not exist");

        verify(outfitMapper, never()).toEntity(any());
        verify(outfitRepository, never()).save(any());
    }

    @Test
    void update_shouldUpdateExistingOutfit() {
        OutfitDto updateDto = new OutfitDto(1L, "Updated outfit", 7L, outfitDto.items());
        OutfitDto updatedDto = new OutfitDto(1L, "Updated outfit", 7L, outfitDto.items());
        when(outfitRepository.findById(1L)).thenReturn(Optional.of(outfit));
        when(userServiceClientWrapper.getUserById(7L)).thenReturn(userDto);
        when(outfitRepository.save(outfit)).thenReturn(outfit);
        when(outfitMapper.toDto(outfit)).thenReturn(updatedDto);

        OutfitDto result = outfitService.update(1L, updateDto);

        assertThat(result).isEqualTo(updatedDto);
        verify(outfitRepository).findById(1L);
        verify(userServiceClientWrapper).getUserById(7L);
        verify(outfitMapper).updateEntityFromDto(updateDto, outfit);
        verify(outfitRepository).save(outfit);
    }

    @Test
    void update_shouldThrowNotFoundException_whenMissing() {
        when(outfitRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> outfitService.update(99L, outfitDto))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Outfit not found with id: 99");

        verify(userServiceClientWrapper, never()).getUserById(any());
        verify(outfitRepository, never()).save(any());
    }

    @Test
    void update_shouldNotSave_whenUserValidationFails() {
        when(outfitRepository.findById(1L)).thenReturn(Optional.of(outfit));
        when(userServiceClientWrapper.getUserById(7L))
                .thenThrow(new IllegalArgumentException("User does not exist"));

        assertThatThrownBy(() -> outfitService.update(1L, outfitDto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("User does not exist");

        verify(outfitMapper, never()).updateEntityFromDto(any(), any());
        verify(outfitRepository, never()).save(any());
    }

    @Test
    void delete_shouldDeleteExistingOutfit() {
        when(outfitRepository.existsById(1L)).thenReturn(true);

        outfitService.delete(1L);

        verify(outfitRepository).existsById(1L);
        verify(outfitRepository).deleteById(1L);
    }

    @Test
    void delete_shouldThrowNotFoundException_whenMissing() {
        when(outfitRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> outfitService.delete(99L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Outfit not found with id: 99");

        verify(outfitRepository, never()).deleteById(99L);
    }
}
