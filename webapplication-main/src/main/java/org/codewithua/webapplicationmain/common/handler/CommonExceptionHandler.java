package org.codewithua.webapplicationmain.common.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.jsonwebtoken.ExpiredJwtException;
import org.codewithua.webapplicationmain.common.AlreadyException;
import org.codewithua.webapplicationmain.common.AuthenticationException;
import org.codewithua.webapplicationmain.common.DataNotFoundException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;

@RestControllerAdvice
public class CommonExceptionHandler {

    @ExceptionHandler(AuthenticationException.class)
    public String authenticationFailure(AuthenticationException e) {
        return e.getMessage();
    }

    @ExceptionHandler(AlreadyException.class)
    public String alreadyException(AlreadyException e) {
        return e.getMessage();
    }

    @ExceptionHandler(DataNotFoundException.class)
    public String dataNotFound(DataNotFoundException e) {
        return e.getMessage();
    }

    @ExceptionHandler(JsonProcessingException.class)
    public String jsonProcessing(JsonProcessingException e) {
        return e.getMessage();
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String accessDenied(AccessDeniedException e) {
        return e.getMessage();
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public String expiredJwt(ExpiredJwtException e) {
        return e.getMessage();
    }

    @ExceptionHandler(RuntimeException.class)
    public String runtimeException(RuntimeException e) {
        return e.getMessage();
    }

}
