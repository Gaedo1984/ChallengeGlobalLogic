package cl.challenge.globallogic.service.impl

import cl.challenge.globallogic.dto.request.UserRequest
import cl.challenge.globallogic.dto.response.SignUpResponse
import cl.challenge.globallogic.dto.response.LoginUserResponse
import cl.challenge.globallogic.entity.User
import cl.challenge.globallogic.exception.UserNotFoundException
import cl.challenge.globallogic.mapper.UserMapper
import cl.challenge.globallogic.repository.UserRepository
import cl.challenge.globallogic.service.JwtService
import cl.challenge.globallogic.validation.UserValidator
import spock.lang.Specification
import spock.lang.Subject

import java.time.LocalDateTime

class UserServiceImplSpec extends Specification {

    // Definición de Mocks para las 4 dependencias del constructor
    UserRepository repository = Mock()
    JwtService jwtService = Mock()
    UserValidator validator = Mock()
    UserMapper mapper = Mock()

    @Subject
    UserServiceImpl userService = new UserServiceImpl(repository, jwtService, validator, mapper)

    def "create: debe crear un usuario exitosamente orquestando con el mapper"() {
        given: "Un request de usuario"
        def request = UserRequest.builder()
                .name("Test User")
                .email("test@example.com")
                .password("Password12")
                .build()

        and: "Preparación de los retornos de los mocks"
        def userEntity = User.builder()
                .id(UUID.randomUUID())
                .name("Test User")
                .email("test@example.com")
                .token("generated-jwt-token")
                .build()

        def mockResponse = new SignUpResponse(userEntity.id, LocalDateTime.now(), LocalDateTime.now(), "generated-jwt-token", true)

        when: "Se llama al método create del servicio"
        def response = userService.create(request)

        then: "Se verifica la interacción con el validador"
        1 * validator.validate(request)

        and: "Se delega la creación de la entidad al mapper"
        1 * mapper.toEntity(request) >> userEntity

        and: "Se persiste en el repositorio"
        1 * repository.save(userEntity) >> userEntity

        and: "Se delega la creación de la respuesta al mapper"
        1 * mapper.mapToSignUpResponse(userEntity) >> mockResponse

        and: "La respuesta final coincide con lo esperado"
        response != null
        response.token == "generated-jwt-token"
        response.id == userEntity.id
    }

    def "login: debe actualizar el último login y el token exitosamente"() {
        given: "Un token de entrada y un usuario existente"
        String inputToken = "old-token"
        String email = "test@example.com"
        String newToken = "newly-generated-token"
        User existingUser = User.builder()
                .id(UUID.randomUUID())
                .email(email)
                .name("John Doe")
                .build()

        def loginResponse = new LoginUserResponse(existingUser.id, null, null, newToken, "John Doe", email, "****", [])

        when: "Se intenta loguear con el token"
        def response = userService.login(inputToken)

        then: "Se extrae el email del token"
        1 * jwtService.extractEmail(inputToken) >> email

        and: "Se busca al usuario en la base de datos"
        1 * repository.findByEmail(email) >> Optional.of(existingUser)

        and: "Se genera un nuevo token"
        1 * jwtService.generateToken(email) >> newToken

        and: "Se guardan los cambios"
        1 * repository.save({ User u -> u.token == newToken }) >> existingUser

        and: "Se mapea la respuesta final"
        1 * mapper.mapToLoginUserResponse(_ as User) >> loginResponse

        and: "La respuesta es correcta"
        response.name == "John Doe"
        response.token == newToken
    }

    def "login: debe lanzar UserNotFoundException si el email no existe"() {
        given: "Un token cuyo email no está registrado"
        String token = "invalid-user-token"
        jwtService.extractEmail(token) >> "unknown@example.com"
        repository.findByEmail(_) >> Optional.empty()

        when: "Se ejecuta el login"
        userService.login(token)

        then: "Se lanza la excepción esperada"
        thrown(UserNotFoundException)
    }

    def "create: debe funcionar correctamente cuando el request no trae teléfonos"() {
        given: "Un request sin teléfonos"
        def request = UserRequest.builder().email("julio@ejemplo.com").phones(null).build()
        def userEntity = User.builder().email("julio@ejemplo.com").phones(null).build()
        def mockResponse = new SignUpResponse(UUID.randomUUID(), null, null, "token-fake", true)

        when: "Ejecutamos el método"
        def response = userService.create(request)

        then: "El flujo sigue siendo el mismo"
        1 * validator.validate(request)
        1 * mapper.toEntity(request) >> userEntity
        1 * repository.save(userEntity) >> userEntity
        1 * mapper.mapToSignUpResponse(userEntity) >> mockResponse

        and: "La respuesta no es nula"
        response != null
    }
}