package cl.challenge.globallogic.entity;

import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "phones")
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class Phone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long number;
    private int citycode;
    private String countrycode;
}

