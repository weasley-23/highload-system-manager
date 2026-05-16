package com.example.outfitservice.controller;

import com.example.outfitservice.dto.OutfitDto;
import com.example.outfitservice.dto.OutfitItemLinkDto;
import com.example.outfitservice.entity.OutfitRole;
import com.example.outfitservice.service.OutfitService;
import com.example.outfitservice.service.PagedResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OutfitControllerTest {

    @Mock
    private OutfitService outfitService;

    private OutfitController controller;
    private OutfitDto outfitDto;

    @BeforeEach
    void setUp() {
        controller = new OutfitController(outfitService);
        outfitDto = new OutfitDto(
                1L,
                "Office outfit",
                7L,
                List.of(new OutfitItemLinkDto(10L, OutfitRole.TOP))
        );
    }

    @Test
    void getById_shouldReturnOutfit() {
        when(outfitService.getById(1L)).thenReturn(outfitDto);

        var response = controller.getById(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(outfitDto);
        verify(outfitService).getById(1L);
    }

    @Test
    void create_shouldReturnCreatedOutfit() {
        OutfitDto createDto = new OutfitDto(null, "Office outfit", 7L, outfitDto.items());
        when(outfitService.create(createDto)).thenReturn(outfitDto);

        var response = controller.create(createDto);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isEqualTo(outfitDto);
        verify(outfitService).create(createDto);
    }

    @Test
    void update_shouldReturnUpdatedOutfit() {
        when(outfitService.update(1L, outfitDto)).thenReturn(outfitDto);

        var response = controller.update(1L, outfitDto);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEqualTo(outfitDto);
        verify(outfitService).update(1L, outfitDto);
    }

    @Test
    void getPaged_shouldReturnItemsAndTotalCountHeader() {
        when(outfitService.getOutfitsUpTo50(0, 10))
                .thenReturn(new PagedResult<>(List.of(outfitDto), 42L));

        var response = controller.getPaged(0, 10);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getFirst("X-Total-Count")).isEqualTo("42");
        assertThat(response.getBody()).containsExactly(outfitDto);
        verify(outfitService).getOutfitsUpTo50(0, 10);
    }

    @Test
    void getInfiniteScroll_shouldReturnItems() {
        when(outfitService.getInfiniteScroll(20, 5)).thenReturn(List.of(outfitDto));

        var response = controller.getInfiniteScroll(20, 5);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsExactly(outfitDto);
        verify(outfitService).getInfiniteScroll(20, 5);
    }

    @Test
    void delete_shouldReturnNoContent() {
        var response = controller.delete(1L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(response.getBody()).isNull();
        verify(outfitService).delete(1L);
    }
}
