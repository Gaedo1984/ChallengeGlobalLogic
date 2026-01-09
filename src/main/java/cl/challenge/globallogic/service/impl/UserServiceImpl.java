package cl.challenge.globallogic.service.impl;

import cl.challenge.globallogic.dto.request.UserRequest;
import cl.challenge.globallogic.dto.response.LoginUserResponse;
import cl.challenge.globallogic.dto.response.SignUpResponse;
import cl.challenge.globallogic.entity.Phone;
import cl.challenge.globallogic.entity.User;
import cl.challenge.globallogic.exception.*;
import cl.challenge.globallogic.repository.UserRepository;
import cl.challenge.globallogic.service.UserService;
import cl.challenge.globallogic.service.JwtService;

import cl.challenge.globallogic.validation.UserValidator;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static cl.challenge.globallogic.mapper.Mapper.mapToLoginUserResponse;
import static cl.challenge.globallogic.mapper.Mapper.mapToSignUpResponse;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository repository;
    private final JwtService jwtService;
    private final UserValidator validator;

    public UserServiceImpl(UserRepository repository, JwtService jwtService, UserValidator validator) {
        this.repository = repository;
        this.jwtService = jwtService;
        this.validator = validator;
    }

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    @Override
    public SignUpResponse create(UserRequest request) {
        validator.validate(request);

        User user = User.builder()
                .id(UUID.randomUUID())
                .name(request.getName())
                .email(request.getEmail())
                .password(encoder.encode(request.getPassword()))
                .created(LocalDateTime.now())
                .lastLogin(LocalDateTime.now())
                .token(jwtService.generateToken(request.getEmail()))
                .isActive(true)
                .build();

        if (request.getPhones() != null) {
            List<Phone> phones = request.getPhones().stream()
                    .map(p -> new Phone(null, p.getNumber(), p.getCitycode(), p.getCountrycode()))
                    .collect(Collectors.toList());
            user.setPhones(phones);
        }
        repository.save(user);

        return mapToSignUpResponse(user);
    }

    @Override
    public LoginUserResponse login(String token) {
        String email = jwtService.extractEmail(token);

        User user = repository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));

        // Actualiza datos del login
        user.setLastLogin(LocalDateTime.now());
        user.setToken(jwtService.generateToken(email));

        // Persistir cambios
        User updatedUser = repository.save(user);

        // Retornar respuesta mapeada
        return mapToLoginUserResponse(updatedUser);
    }
}
