package br.com.fiap.adjtc.domain.model;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@ToString
public class MenuItem {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private boolean availableInRestaurantOnly;
    private String photo;
}
