package org.codewithua.webapplicationmain.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import org.codewithua.webapplicationmain.entity.User;

public interface JwtService {

    String generateAccessToken(User user);

    Jws<Claims> extractJwtToken(String token);

    String generateRefreshToken(User user);

    Jws<Claims> extractRefreshToken(String token);
}
