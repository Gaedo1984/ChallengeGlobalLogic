package cl.challenge.globallogic.validation;

import cl.challenge.globallogic.dto.request.UserRequest;
import cl.challenge.globallogic.exception.UserAlreadyExistsException;
import cl.challenge.globallogic.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
public class UserValidator {
    private final UserRepository repository;

    public UserValidator(UserRepository repository) {
        this.repository = repository;
    }

    public void validate(UserRequest request) {

        if (repository.findByEmail(request.getEmail()).isPresent())
            throw new UserAlreadyExistsException("El usuario ya existe");


    }
}
