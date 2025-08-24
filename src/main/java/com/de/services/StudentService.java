package com.de.services;

import com.de.dto.StudentDto;
import com.de.handlers.dto.ErrorCodes;
import com.de.handlers.exception.BusinessException;
import com.de.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.persistence.EntityNotFoundException;
import javax.transaction.Transactional;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Service
@Transactional(rollbackOn = Exception.class)
public class StudentService {

    private final StudentRepository repository;
    private final SessionCodeService sessionCodeService;
    private final Mapper mapper;

    public StudentDto save(StudentDto studentDto) {
        if (studentDto == null) {
            throw BusinessException.builder()
                .errorCode(ErrorCodes.NULL_OBJECT_TO_SAVE)
                .httpCode(HttpStatus.BAD_REQUEST.value())
                .customMessage("Student is NULL")
                .build();
        }

        return mapper.toStudentDto(
            repository.saveAndFlush(
                mapper.toStudent(studentDto)
            )
        );
    }

    public StudentDto findById(Integer id) {
        return mapper.toStudentDto(repository.findById(id)
            .orElseThrow(EntityNotFoundException::new));
    }

    public List<StudentDto> findAll() {
        return repository.findAll()
            .stream()
            .map(mapper::toStudentDto)
            .collect(Collectors.toList());
    }

    public void delete(Integer id) throws IOException {
        repository.deleteById(id);
    }


    public void assignStudents(Integer sessionId, List<Integer> studentIds) {
        SessionCodeDto sessionCode = sessionCodeService.findById(sessionId);
        studentIds.forEach(id -> {
            StudentDto student = findById(id);
            List<SessionCodeDto> sessions = sessionCodeService.findByStudentId(id);
            sessions.add(sessionCode);
            student.setSessionCodes(sessions);
            save(student);
        });
    }

    public List<StudentDto> getByAssignedSessionCode(Integer sessionId) {
        return repository.findStudentsBySessionCodesId(sessionId)
            .stream()
            .map(mapper::toStudentDto)
            .collect(Collectors.toList());
    }
}
