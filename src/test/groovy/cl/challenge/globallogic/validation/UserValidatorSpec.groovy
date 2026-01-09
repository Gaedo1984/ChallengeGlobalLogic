package cl.challenge.globallogic.validation

import cl.challenge.globallogic.dto.request.UserRequest
import cl.challenge.globallogic.entity.User
import cl.challenge.globallogic.exception.UserAlreadyExistsException
import cl.challenge.globallogic.repository.UserRepository
import spock.lang.Specification

class UserValidatorSpec extends Specification {

    def repository = Mock(UserRepository)
    def validator = new UserValidator(repository)

    def "debe pasar la validacion si el email no existe"() {
        given:
        def request = new UserRequest(email: "nuevo@test.com")

        and: "El repositorio no encuentra nada"
        repository.findByEmail("nuevo@test.com") >> Optional.empty()

        when:
        validator.validate(request)

        then: "No lanza ninguna excepcion"
        notThrown(UserAlreadyExistsException)
    }

    def "debe lanzar excepcion si el email ya esta registrado"() {
        given:
        def request = new UserRequest(email: "existe@test.com")

        and: "El repositorio encuentra un usuario"
        repository.findByEmail("existe@test.com") >> Optional.of(new User())

        when:
        validator.validate(request)

        then: "Lanza la excepcion de usuario ya existe"
        thrown(UserAlreadyExistsException)
    }
}
