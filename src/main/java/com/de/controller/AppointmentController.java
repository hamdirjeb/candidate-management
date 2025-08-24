package com.de.controller;

import com.de.dto.AppointmentDto;
import com.de.services.AppointmentService;
import com.de.utils.ApplicationConstants;
import groovy.util.logging.Slf4j;
import io.swagger.annotations.Api;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping(ApplicationConstants.APP_ROOT + "appointment")
@Api("appointment")
public class AppointmentController {

    private final AppointmentService service;

    public AppointmentController(AppointmentService service) {
        this.service = service;
    }

    @PostMapping("/")
    public ResponseEntity<AppointmentDto> save(@RequestBody AppointmentDto appointmentDto) {
        return ResponseEntity.ok(service.save(appointmentDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentDto> getById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/confirm/{id}")
    public ModelAndView confirmAppointment(@PathVariable("id") Integer id) {
        ModelAndView modelAndView = new ModelAndView();
        service.confirmAppointment(id);
        modelAndView.setViewName("confirm-email");
        return modelAndView;
    }

    @GetMapping("/{id}/{to}")
    public ResponseEntity<List<AppointmentDto>> getAll(@PathVariable String id, @PathVariable String to) {
        return ResponseEntity.ok(service.findAll(id, to));
    }

    @GetMapping("/")
    public ResponseEntity<List<AppointmentDto>> getAllAvailable() {
        return ResponseEntity.ok(service.getAllAvailable());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable("id") Integer id) throws IOException {
        service.delete(id);
        return ResponseEntity.ok("Appointment deleted");
    }


}
