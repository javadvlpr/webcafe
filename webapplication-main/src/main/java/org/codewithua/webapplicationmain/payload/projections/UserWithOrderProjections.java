package org.codewithua.webapplicationmain.payload.projections;

public interface UserWithOrderProjections {
    String getCreated_at();

    String getName();

    String getEmail();

    String getRole();

    Integer getTotal_orders();

    Double getTotal_spent();
}
