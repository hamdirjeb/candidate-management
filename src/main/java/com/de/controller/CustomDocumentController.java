package com.de.controller;

import groovy.util.logging.Slf4j;
import io.swagger.annotations.Api;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

import static com.de.utils.ApplicationConstants.APP_ROOT;

@Slf4j
@RestController
@RequestMapping(APP_ROOT + "customDocuments")
@Api("customDocument")
public class CustomDocumentController {

    private final CustomDocumentService service;

    public CustomDocumentController(CustomDocumentService service) {
        this.service = service;
    }

    @PostMapping("/")
    public ResponseEntity<CustomDocumentDto> save(@RequestBody CustomDocumentDto document) {
        return ResponseEntity.ok(service.save(document));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomDocumentDto> get(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/candidate/{id}")
    public ResponseEntity<List<CustomDocumentDto>> getAllByCandidate(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(service.findByCandidate(id));
    }

    @GetMapping("/candidate/{id}/{type}")
    public ResponseEntity<List<CustomDocumentDto>> getAllByCandidateAndType(@PathVariable("id") Integer id,@PathVariable("type") String type) {
        return ResponseEntity.ok(service.findByCandidateAndType(id,type));
    }

    @DeleteMapping("/{id}/{connectedUser}")
    public ResponseEntity<String> delete(@PathVariable("id") Integer id, @PathVariable("connectedUser") String connectedUser) throws IOException {
        service.delete(id,connectedUser);
        return ResponseEntity.ok("Object deleted");
    }

    @DeleteMapping("/bulkdelete/{connectedUser}")
    public ResponseEntity<String> bulkDelete(@RequestParam List<Integer> ids, @PathVariable("connectedUser") String connectedUser) throws IOException {
        service.bulkDelete(ids,connectedUser);
        return ResponseEntity.ok("Object deleted");
    }

}
