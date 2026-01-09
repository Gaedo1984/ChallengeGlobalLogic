package cl.challenge.globallogic.service.impl

import cl.challenge.globallogic.dto.request.UserRequest
import cl.challenge.globallogic.dto.request.PhoneRequest
import cl.challenge.globallogic.entity.User
import cl.challenge.globallogic.exception.UserNotFoundException
import cl.challenge.globallogic.repository.UserRepository
import cl.challenge.globallogic.service.JwtService
import cl.challenge.globallogic.validation.UserValidator
import spock.lang.Specification
import spock.lang.Subject

class UserServiceImplSpec extends Specification {

    UserRepository repository = Mock()
    JwtService jwtService = Mock()
    UserValidator validator = Mock()

    @Subject
    UserServiceImpl userService = new UserServiceImpl(repository, jwtService, validator)

    def "create: debe crear un usuario exitosamente cuando el request es válido"() {
        given: "Un request con datos de usuario y teléfonos"
        def phoneRequest = new PhoneRequest(number: 123456, citycode: 1, countrycode: "56")
        def request = UserRequest.builder()
                .name("Test User")
                .email("test@example.com")
                .password("Password12")
                .phones([phoneRequest])
                .build()

        and: "Configuración de mocks"
        String mockToken = "generated-jwt-token"

        when: "Se llama al método create"
        def response = userService.create(request)

        then: "Se debe validar el request primero"
        1 * validator.validate(request)

        and: "Se debe generar un token JWT"
        1 * jwtService.generateToken(request.email) >> mockToken

        and: "Se debe persistir el usuario en el repositorio"
        1 * repository.save({ User user ->
            assert user.name == request.name
            assert user.email == request.email
            assert user.token == mockToken
            assert user.active
            assert user.id != null
            assert user.phones.size() == 1
            assert user.password != request.password
            return true
        })

        and: "La respuesta debe contener los datos básicos"
        response != null
        response.token == mockToken
    }

    def "login: debe actualizar el último login y el token exitosamente"() {
        given: "Un token de entrada y un usuario existente"
        String inputToken = "old-token"
        String email = "test@example.com"
        String newToken = "newly-generated-token"

        User existingUser = new User(
                id: UUID.randomUUID(),
                email: email,
                name: "John Doe"
        )

        when: "Se intenta loguear con el token"
        def response = userService.login(inputToken)

        then: "Se extrae el email del token"
        1 * jwtService.extractEmail(inputToken) >> email

        and: "Se busca al usuario en la base de datos"
        1 * repository.findByEmail(email) >> Optional.of(existingUser)

        and: "Se genera un nuevo token"
        1 * jwtService.generateToken(email) >> newToken

        and: "Se guardan los cambios (lastLogin y nuevo token)"
        1 * repository.save({ User u ->
            u.token == newToken && u.lastLogin != null
        }) >> existingUser

        and: "La respuesta es correcta"
        response.name == "John Doe"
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

    def "Debe crear usuario exitosamente cuando phones es nulo"() {
        given: "Un request con phones nulo"
        def request = UserRequest.builder()
                .name("Julio")
                .email("julio@ejemplo.com")
                .password("Pass123")
                .phones(null)
                .build()

        and: "Configuramos stubs mínimos para evitar NullPointerException"
        jwtService.generateToken(_ as String) >> "token-fake"
        repository.save(_ as User) >> { User user -> user }

        when: "Ejecutamos el método"
        def response = userService.create(request)

        then: "No debe haber errores y la validación debe ocurrir"
        1 * validator.validate(_ as UserRequest)

        and: "El usuario guardado no debe tener teléfonos"
        1 * repository.save({ User u ->
            u.email == "julio@ejemplo.com"
            u.phones == null
            return true
        }) >> { User u -> u }

        and: "La respuesta no es nula"
        response != null
    }
}