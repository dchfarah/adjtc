package br.com.fiap.adjtc.domain.model;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@ToString
public class UserType {
    private Long id;
    private String name;
}
