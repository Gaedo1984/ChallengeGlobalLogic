package cl.challenge.globallogic.dto.request;

import lombok.*;

import javax.validation.constraints.*;
import java.util.List;

import static cl.challenge.globallogic.constant.Constants.*;

@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {
    private String name;
    @Email(message = EMAIL_ERRONEO)
    @NotBlank(message = EMAIL_VACIO)
    private String email;
    @Pattern(regexp = PASSWORD_REGEX, message = PASSWORD_ERRONEO)
    @NotBlank(message = PASSWORD_VACIO)
    private String password;
    private List<PhoneRequest> phones;
}

