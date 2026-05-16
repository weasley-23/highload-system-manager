package com.example.wardrobeservice.controller;

import com.example.wardrobeservice.dto.WardrobeItemDto;
import com.example.wardrobeservice.entity.enums.ItemType;
import com.example.wardrobeservice.entity.enums.Season;
import com.example.wardrobeservice.service.PagedResult;
import com.example.wardrobeservice.service.WardrobeItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WardrobeItemControllerTest {

    @Mock
    private WardrobeItemService itemService;

    private WardrobeItemController controller;
    private WardrobeItemDto itemDto;

    @BeforeEach
    void setUp() {
        controller = new WardrobeItemController(itemService);
        itemDto = new WardrobeItemDto(
                1L, ItemType.SHIRT, "Nike", "Blue", Season.SUMMER, "image.jpg", 7L
        );
    }

    @Test
    void getPagedWithCount_shouldReturnItemsAndTotalHeader() {
        when(itemService.getItemsUpTo50(0, 10))
                .thenReturn(Mono.just(new PagedResult<>(List.of(itemDto), 42L)));

        StepVerifier.create(controller.getPagedWithCount(0, 10))
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getHeaders().getFirst("X-Total-Count")).isEqualTo("42");
                    assertThat(response.getBody()).containsExactly(itemDto);
                })
                .verifyComplete();

        verify(itemService).getItemsUpTo50(0, 10);
    }

    @Test
    void getInfiniteScroll_shouldReturnItems() {
        when(itemService.getInfiniteScroll(20, 5)).thenReturn(Flux.just(itemDto));

        StepVerifier.create(controller.getInfiniteScroll(20, 5))
                .expectNext(itemDto)
                .verifyComplete();

        verify(itemService).getInfiniteScroll(20, 5);
    }

    @Test
    void getById_shouldReturnItem() {
        when(itemService.getById(1L)).thenReturn(Mono.just(itemDto));

        StepVerifier.create(controller.getById(1L))
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isEqualTo(itemDto);
                })
                .verifyComplete();

        verify(itemService).getById(1L);
    }

    @Test
    void getById_shouldReturnNotFound_whenServiceReturnsEmpty() {
        when(itemService.getById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(controller.getById(99L))
                .assertNext(response -> assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND))
                .verifyComplete();

        verify(itemService).getById(99L);
    }

    @Test
    void create_shouldReturnCreatedItem() {
        when(itemService.create(itemDto)).thenReturn(Mono.just(itemDto));

        StepVerifier.create(controller.create(itemDto))
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
                    assertThat(response.getBody()).isEqualTo(itemDto);
                })
                .verifyComplete();

        verify(itemService).create(itemDto);
    }

    @Test
    void update_shouldReturnUpdatedItem() {
        when(itemService.update(1L, itemDto)).thenReturn(Mono.just(itemDto));

        StepVerifier.create(controller.update(1L, itemDto))
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                    assertThat(response.getBody()).isEqualTo(itemDto);
                })
                .verifyComplete();

        verify(itemService).update(1L, itemDto);
    }

    @Test
    void delete_shouldReturnNoContent() {
        when(itemService.delete(1L)).thenReturn(Mono.empty());

        StepVerifier.create(controller.delete(1L))
                .assertNext(response -> {
                    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
                    assertThat(response.getBody()).isNull();
                })
                .verifyComplete();

        verify(itemService).delete(1L);
    }
}
