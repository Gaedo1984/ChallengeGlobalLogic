package cl.challenge.globallogic.service.impl;

import cl.challenge.globallogic.dto.request.UserRequest;
import cl.challenge.globallogic.dto.response.LoginUserResponse;
import cl.challenge.globallogic.dto.response.SignUpResponse;
import cl.challenge.globallogic.entity.User;
import cl.challenge.globallogic.exception.*;
import cl.challenge.globallogic.mapper.UserMapper;
import cl.challenge.globallogic.repository.UserRepository;
import cl.challenge.globallogic.service.UserService;
import cl.challenge.globallogic.service.JwtService;

import cl.challenge.globallogic.validation.UserValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository repository;
    private final JwtService jwtService;
    private final UserValidator validator;
    private final UserMapper userMapper;

    @Override
    public SignUpResponse create(UserRequest request) {
        validator.validate(request);
        User user = userMapper.toEntity(request);
        repository.save(user);

        return userMapper.mapToSignUpResponse(user);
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
        return userMapper.mapToLoginUserResponse(updatedUser);
    }
}
