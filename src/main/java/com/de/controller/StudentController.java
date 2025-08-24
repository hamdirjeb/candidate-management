package com.de.controller;

import com.de.services.StudentService;
import com.de.dto.StudentDto;
import com.de.utils.ApplicationConstants;
import groovy.util.logging.Slf4j;
import io.swagger.annotations.Api;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping(ApplicationConstants.APP_ROOT + "student")
@Api("student")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping("/")
    public ResponseEntity<StudentDto> save(@RequestBody StudentDto studentDto) {
        return ResponseEntity.ok(service.save(studentDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDto> getById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/")
    public ResponseEntity<List<StudentDto>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable("id") Integer id) throws IOException {
        service.delete(id);
        return ResponseEntity.ok("Student Code deleted");
    }

    @PostMapping("/assigntosession/{sessionId}")
    public ResponseEntity<String> assignStudents(@PathVariable("sessionId") Integer sessionId, @RequestParam List<Integer> studentIds) {
        service.assignStudents(sessionId,studentIds);
        return ResponseEntity.ok("Students Assigned");
    }

    @GetMapping("/byassignedsession/{sessionId}")
    public ResponseEntity<List<StudentDto>> getByAssignedSessionCode(@PathVariable("sessionId") Integer sessionId) {
        return ResponseEntity.ok(service.getByAssignedSessionCode(sessionId));
    }

}
