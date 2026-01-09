package cl.challenge.globallogic.controller;

import cl.challenge.globallogic.dto.request.UserRequest;
import cl.challenge.globallogic.dto.response.LoginUserResponse;
import cl.challenge.globallogic.dto.response.SignUpResponse;
import cl.challenge.globallogic.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestControllerAdvice
@RequestMapping("/api")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping("/sign-up")
    public ResponseEntity<SignUpResponse> signup(@RequestBody @Valid UserRequest request) {
        SignUpResponse user = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @GetMapping("/login")
    public ResponseEntity<LoginUserResponse> login(@RequestHeader("Authorization") String token) {
        LoginUserResponse user = service.login(token.replace("Bearer ", ""));
        return ResponseEntity.ok(user);
    }
}

