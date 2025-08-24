package com.de.services;

import com.de.dto.AppointmentDto;
import com.de.model.Appointment;
import com.de.repository.AppointmentRepository;
import com.de.handlers.dto.ErrorCodes;
import com.de.handlers.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Service
@Transactional(rollbackOn = Exception.class)
public class AppointmentService {

    private final AppointmentRepository repository;
    private final Mapper mapper;
    static final String CONFIRMED = "CONFIRMED";
    static final String AFFECTED = "AFFECTED";

    public AppointmentDto save(AppointmentDto appointmentDto) {
        if (appointmentDto == null) {
            throw BusinessException.builder()
                .errorCode(ErrorCodes.NULL_OBJECT_TO_SAVE)
                .httpCode(HttpStatus.BAD_REQUEST.value())
                .customMessage("Appointment is NULL")
                .build();
        }
        return mapper.toAppointmentDto(
            repository.saveAndFlush(
                mapper.toAppointment(appointmentDto)
            )
        );
    }

    public AppointmentDto findById(Integer id) {
        return mapper.toAppointmentDto(repository.findById(id)
            .orElseThrow(EntityNotFoundException::new));
    }

    public void confirmAppointment(Integer id) {
        AppointmentDto app = findById(id);
        app.setStatus(CONFIRMED);
        save(app);
    }

    public List<AppointmentDto> findAll(String from, String to) {
        LocalDateTime dateFrom = LocalDateTime.parse(from);
        LocalDateTime dateTo = LocalDateTime.parse(to);
        List<Appointment> allList = repository.findAll().stream().filter(f -> !LocalDateTime.parse(f.getStartDate()).isBefore(dateFrom) && LocalDateTime.parse(f.getStartDate()).isBefore(dateTo)).collect(Collectors.toList());
        return allList.stream()
            .map(mapper::toAppointmentDto)
            .collect(Collectors.toList());
    }

    public List<AppointmentDto> getAllAvailable() {
        return repository.findAll()
            .stream()
            .filter(f -> Arrays.asList(AFFECTED, CONFIRMED).contains(f.getStatus()))
            .map(mapper::toAppointmentDto)
            .collect(Collectors.toList());
    }

    public void delete(Integer id) throws IOException {
        repository.deleteById(id);
    }
}
