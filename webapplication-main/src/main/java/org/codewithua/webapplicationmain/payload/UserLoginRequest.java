package org.codewithua.webapplicationmain.payload;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class UserLoginRequest {
    private String email;
    private String password;
}
