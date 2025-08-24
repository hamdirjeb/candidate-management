package com.de.controller;

import com.de.dto.ArbeitgeberDto;
import com.de.services.ArbeitgeberService;
import com.de.utils.ApplicationConstants;
import groovy.util.logging.Slf4j;
import io.swagger.annotations.Api;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping(ApplicationConstants.APP_ROOT + "arbeitgeber")
@Api("arbeitgeber")
@CrossOrigin
public class ArbeitgeberController {

    private final ArbeitgeberService service;

    public ArbeitgeberController(ArbeitgeberService service) {
        this.service = service;
    }

    @PostMapping("/")
    public ResponseEntity<ArbeitgeberDto> save(@RequestBody ArbeitgeberDto arbeitgeber) {
        return ResponseEntity.ok(service.save(arbeitgeber));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArbeitgeberDto> get(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/")
    public ResponseEntity<List<ArbeitgeberDto>> getAll() {
        return ResponseEntity.ok(service.findAll(null));
    }

    @DeleteMapping("/{id}/{connectedUser}")
    public ResponseEntity<String> delete(@PathVariable("id") Integer id,@PathVariable("connectedUser") String connectedUser) throws IOException {
        service.delete(id,connectedUser);
        return ResponseEntity.ok("Arbeitgeber deleted");
    }
}
