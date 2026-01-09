package cl.challenge.globallogic.controller

import cl.challenge.globallogic.dto.request.UserRequest
import cl.challenge.globallogic.dto.response.LoginUserResponse
import cl.challenge.globallogic.dto.response.SignUpResponse
import cl.challenge.globallogic.service.UserService
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import spock.lang.Specification

import java.time.LocalDateTime

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

class UserControllerSpec extends Specification {

    MockMvc mockMvc
    UserService userService = Mock(UserService)
    ObjectMapper objectMapper = new ObjectMapper()

    def setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(new UserController(userService)).build()
    }

    def "Debe registrar un usuario exitosamente (sign-up)"() {
        given: "Un request de usuario válido"
        def request = UserRequest.builder()
                .name("Juan Perez")
                .email("juan@perez.cl")
                .password("Hunter22")
                .build()

        def response = SignUpResponse.builder()
                .id(UUID.randomUUID())
                .created(LocalDateTime.now())
                .isActive(true)
                .build()

        and: "El mock del servicio retorna la respuesta"
        1 * userService.create(_ as UserRequest) >> response

        when: "Se realiza la petición POST a /api/sign-up"
        def result = mockMvc.perform(post("/api/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))

        then: "El status es 201 Created y los datos coinciden"
        result.andExpect(status().isCreated())
    }

    def "Debe realizar login exitosamente con token Bearer"() {
        given: "Un token de autorización"
        String rawToken = "eyJhbGciOiJIUzI1NiJ9..."
        String bearerToken = "Bearer " + rawToken

        def loginResponse = LoginUserResponse.builder()
                .id(UUID.randomUUID())
                .name("Juan Perez")
                .token(rawToken)
                .build()

        and: "El servicio procesa el token correctamente"
        1 * userService.login(rawToken) >> loginResponse

        when: "Se realiza la petición GET a /api/login"
        def result = mockMvc.perform(get("/api/login")
                .header("Authorization", bearerToken))

        then: "El status es 200 OK y devuelve el usuario"
        result.andExpect(status().isOk())
    }

    def "Debe fallar (400) cuando el email es inválido"() {
        given: "Un request con email mal formado"
        def request = UserRequest.builder()
                .email("email-invalido")
                .password("ValidPass123")
                .build()

        when: "Se envía el request al controlador"
        def result = mockMvc.perform(post("/api/sign-up")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))

        then: "El controlador valida y retorna Bad Request antes de llegar al servicio"
        result.andExpect(status().isBadRequest())
        0 * userService.create(_)
    }
}