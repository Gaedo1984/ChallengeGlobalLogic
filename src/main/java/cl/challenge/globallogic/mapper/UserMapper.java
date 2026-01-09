package cl.challenge.globallogic.mapper;

import cl.challenge.globallogic.dto.request.UserRequest;
import cl.challenge.globallogic.dto.response.PhoneResponse;
import cl.challenge.globallogic.dto.response.LoginUserResponse;
import cl.challenge.globallogic.dto.response.SignUpResponse;
import cl.challenge.globallogic.entity.Phone;
import cl.challenge.globallogic.entity.User;
import cl.challenge.globallogic.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
@Component
@RequiredArgsConstructor
public class UserMapper {
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public User toEntity(UserRequest request) {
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
            user.setPhones(request.getPhones().stream()
                    .map(p -> new Phone(null, p.getNumber(), p.getCitycode(), p.getCountrycode()))
                    .collect(Collectors.toList()));
        }
        return user;
    }
    public LoginUserResponse mapToLoginUserResponse(User user) {

        List<PhoneResponse> phones = (user.getPhones() == null)
                ? Collections.emptyList()
                : user.getPhones().stream()
                .map(p -> new PhoneResponse(
                        p.getNumber(),
                        p.getCitycode(),
                        p.getCountrycode()
                ))
                .collect(Collectors.toList());

        return new LoginUserResponse(
                user.getId(),
                user.getCreated(),
                user.getLastLogin(),
                user.getToken(),
                user.getName(),
                user.getEmail(),
                user.getPassword(),
                phones
        );
    }

    public SignUpResponse mapToSignUpResponse(User user) {
        return new SignUpResponse(
                user.getId(),
                user.getCreated(),
                user.getLastLogin(),
                user.getToken(),
                user.isActive()
        );
    }
}
