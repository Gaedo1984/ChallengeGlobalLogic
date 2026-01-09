package cl.challenge.globallogic.dto.request;

import lombok.*;

@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PhoneRequest {

    private long number;
    private int citycode;
    private String countrycode;

}

