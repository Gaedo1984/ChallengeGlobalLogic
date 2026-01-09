package cl.challenge.globallogic.service.impl

import spock.lang.Specification

class JwtServiceImplSpec extends Specification {

    def jwtService = new JwtServiceImpl("Clave_challenge_GL")

    def "debe generar y extraer el email correctamente"() {
        given: "Un correo de prueba"
        def email = "test@globallogic.cl"

        when: "Generamos el token"
        def token = jwtService.generateToken(email)

        then: "Al extraer el email del token debe ser igual al original"
        jwtService.extractEmail(token) == email
    }

    def "debe fallar si el token es invalido"() {
        when: "Tratamos de leer un token que es cualquier cosa"
        jwtService.extractEmail("token.invalido.aqui")

        then: "Lanza excepcion"
        thrown(Exception)
    }
}
