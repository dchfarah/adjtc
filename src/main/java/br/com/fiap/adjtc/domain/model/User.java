package br.com.fiap.adjtc.domain.model;

import lombok.*;

import java.sql.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@ToString
public class User {
    private Long id;
    private String name;
    private String email;
    private String login;
    private String password;
    private Date lastModificationDate;
    private String address;
    private UserRole userRole;
}
