package com.de.services;

import com.de.repository.ArbeitgeberRepository;
import com.de.dto.ArbeitgeberDto;
import com.de.handlers.dto.ErrorCodes;
import com.de.handlers.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Service
@Transactional(rollbackOn = Exception.class)
public class ArbeitgeberService {

    private final ArbeitgeberRepository arbeitgeberRepository;
    private final HistoryService HistoryService;
    private final Mapper mapper;

    public ArbeitgeberDto save(ArbeitgeberDto arbeitgeber) {
        if (arbeitgeber == null) {
            throw BusinessException.builder()
                .errorCode(ErrorCodes.NULL_OBJECT_TO_SAVE)
                .httpCode(HttpStatus.BAD_REQUEST.value())
                .customMessage("Arbeitgeber is NULL")
                .build();
        }
        return mapper.toArbeitgeberDto(
            arbeitgeberRepository.saveAndFlush(
                mapper.toArbeitgeber(arbeitgeber)
            )
        );
    }

    public List<ArbeitgeberDto> findAll(String filter) {
        if (filter == null) {
            return arbeitgeberRepository.findAll()
                .stream()
                .map(mapper::toArbeitgeberDto)
                .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    public ArbeitgeberDto findById(Integer id) {
        return mapper.toArbeitgeberDto(arbeitgeberRepository.findById(id)
            .orElseThrow(EntityNotFoundException::new));
    }

    public void delete(Integer id, String connectedUser) throws IOException {
        arbeitgeberRepository.deleteById(id);
    }

}
