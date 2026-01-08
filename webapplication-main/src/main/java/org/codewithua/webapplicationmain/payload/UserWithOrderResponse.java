package org.codewithua.webapplicationmain.payload;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.codewithua.webapplicationmain.payload.projections.UserWithOrderProjections;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserWithOrderResponse {
    private String name;
    private String email;
    private String role;
    private Double total_spent;
    private Integer total_orders;

    public static UserWithOrderResponse from(UserWithOrderProjections userWithOrderProjections) {
        return UserWithOrderResponse
                .builder()
                .name(userWithOrderProjections.getName())
                .email(userWithOrderProjections.getEmail())
                .role(userWithOrderProjections.getRole())
                .total_spent(userWithOrderProjections.getTotal_spent())
                .total_orders(userWithOrderProjections.getTotal_orders())
                .build();
    }
}
