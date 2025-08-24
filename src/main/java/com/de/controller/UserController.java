package com.de.controller;

import com.de.services.UserService;
import com.de.dto.UserDto;
import com.de.utils.ApplicationConstants;
import io.swagger.annotations.Api;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping(ApplicationConstants.APP_ROOT + "users")
@Api("user")
public class UserController {

    private UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping("/")
    public ResponseEntity<UserDto> save(@RequestBody UserDto userDto) {
        return ResponseEntity.ok(service.save(userDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> get(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/")
    public ResponseEntity<List<UserDto>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @DeleteMapping("/{id}/{connectedUser}")
    public ResponseEntity<String> delete(@PathVariable("id") Integer id, @PathVariable("connectedUser") String connectedUser) {
        service.delete(id,connectedUser);
        return ResponseEntity.ok("User deleted");
    }

    @GetMapping("/byLogin/{login}")
    public ResponseEntity<UserDto> getByLogin(@PathVariable("login") String login) {
        return ResponseEntity.ok(service.findByEmailOrLogin(null, login));
    }

    @PatchMapping("/change-password")
    public ResponseEntity<UserDto> changePassword(@RequestBody ChangeUserPasswordDto changeUserPasswordDto) {
        return ResponseEntity.ok(service.changePassword(changeUserPasswordDto));
    }

    @GetMapping("/consultants")
    public ResponseEntity<List<UserDto>> getConsultants() {
        return ResponseEntity.ok(service.getConsultants());
    }

}
