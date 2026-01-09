package cl.challenge.globallogic.service;

import cl.challenge.globallogic.dto.request.UserRequest;
import cl.challenge.globallogic.dto.response.LoginUserResponse;
import cl.challenge.globallogic.dto.response.SignUpResponse;

public interface UserService {

    SignUpResponse create(UserRequest request);

    LoginUserResponse login(String token);
}
