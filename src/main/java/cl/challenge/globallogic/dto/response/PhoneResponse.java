package cl.challenge.globallogic.dto.response;

import lombok.*;

@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PhoneResponse {

    private long number;
    private int citycode;
    private String countrycode;
}

