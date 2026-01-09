package cl.challenge.globallogic.mapper;

import cl.challenge.globallogic.dto.response.PhoneResponse;
import cl.challenge.globallogic.dto.response.LoginUserResponse;
import cl.challenge.globallogic.dto.response.SignUpResponse;
import cl.challenge.globallogic.entity.User;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Mapper {
    private Mapper(){}

    public static LoginUserResponse mapToLoginUserResponse(User user) {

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

    public static SignUpResponse mapToSignUpResponse(User user) {
        return new SignUpResponse(
                user.getId(),
                user.getCreated(),
                user.getLastLogin(),
                user.getToken(),
                user.isActive()
        );
    }
}
