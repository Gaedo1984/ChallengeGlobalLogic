package cl.challenge.globallogic.service;

public interface JwtService {
    String generateToken(String email);
    String extractEmail(String token);
}
