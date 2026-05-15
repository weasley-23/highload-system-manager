package com.example.outfitservice.service;

import com.example.outfitservice.dto.OutfitDto;
import com.example.outfitservice.dto.UserDto;
import com.example.outfitservice.entity.Outfit;
import com.example.outfitservice.exception.NotFoundException;
import com.example.outfitservice.mapper.OutfitMapper;
import com.example.outfitservice.repository.OutfitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OutfitService {

    private final OutfitRepository outfitRepository;
    private final OutfitMapper outfitMapper;
    private final UserServiceClientWrapper userServiceClientWrapper;

    public PagedResult<OutfitDto> getOutfitsUpTo50(int page, int size) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 50));
        Page<Outfit> outfitsPage = outfitRepository.findAll(pageable);

        List<OutfitDto> content = outfitsPage.getContent().stream()
                .map(outfitMapper::toDto)
                .toList();

        return new PagedResult<>(content, outfitsPage.getTotalElements());
    }

    public List<OutfitDto> getInfiniteScroll(int offset, int limit) {
        Pageable pageable = PageRequest.of(offset / Math.min(limit, 50), Math.min(limit, 50));
        return outfitRepository.findAll(pageable)
                .getContent()
                .stream()
                .map(outfitMapper::toDto)
                .toList();
    }

    public OutfitDto getById(Long id) {
        Outfit outfit = outfitRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Outfit not found with id: " + id));
        return outfitMapper.toDto(outfit);
    }

    @Transactional
    public OutfitDto create(OutfitDto dto) {
        userServiceClientWrapper.getUserById(dto.userId());

        Outfit outfit = outfitMapper.toEntity(dto);
        return outfitMapper.toDto(outfitRepository.save(outfit));
    }

    @Transactional
    public OutfitDto update(Long id, OutfitDto dto) {
        Outfit outfit = outfitRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Outfit not found with id: " + id));

        userServiceClientWrapper.getUserById(dto.userId());

        outfitMapper.updateEntityFromDto(dto, outfit);
        return outfitMapper.toDto(outfitRepository.save(outfit));
    }

    @Transactional
    public void delete(Long id) {
        if (!outfitRepository.existsById(id)) {
            throw new NotFoundException("Outfit not found with id: " + id);
        }
        outfitRepository.deleteById(id);
    }
}
