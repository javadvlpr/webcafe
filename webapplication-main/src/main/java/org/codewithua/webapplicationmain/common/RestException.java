package org.codewithua.webapplicationmain.common;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.codewithua.webapplicationmain.payload.ErrorData;
import org.springframework.http.HttpStatus;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class RestException extends RuntimeException {

    private String userMsg;
    private HttpStatus status;
    private List<ErrorData> errors;
    private String error;

    private String resourceName;
    private String fieldName;
    private Object fieldValue;

    public RestException(String error){
        this.error = error;
        this.status = HttpStatus.NOT_ACCEPTABLE;
    }

    public RestException(String userMsg, HttpStatus status) {
        super(userMsg);
        this.userMsg = userMsg;
        this.status = status;
    }

    private RestException(HttpStatus status, List<ErrorData> errors) {
        this.status = status;
        this.errors = errors;
    }

    public static RestException restThrow(String userMsg, HttpStatus httpStatus) {
        return new RestException(userMsg, httpStatus);
    }

    public static RestException restThrow(String userMsg) {
        return new RestException(userMsg, HttpStatus.BAD_REQUEST);
    }

    public static RestException restThrowMsg(String userMsg) {
        return new RestException(userMsg);
    }

    public static RestException restThrow(List<ErrorData> errors, HttpStatus status) {
        return new RestException(status, errors);
    }
}
