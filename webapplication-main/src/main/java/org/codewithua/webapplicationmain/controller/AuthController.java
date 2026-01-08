package org.codewithua.webapplicationmain.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.payload.*;
import org.codewithua.webapplicationmain.service.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Auth")
public class AuthController {
    private final UserService userService;

    @Operation(description = "Registration")
    @PostMapping("/sign-up")
    public ApiResult<JwtResponse> register(@RequestBody UserRequestDto userRequestDto) {
        return userService.save(userRequestDto);
    }

    @Operation(description = "Login")
    @PostMapping("/sign-in")
    public ApiResult<JwtResponse> login(@RequestBody UserLoginRequest userLoginRequest) {
        return userService.login(userLoginRequest);
    }

    @Operation(description = "Refresh token")
    @PostMapping("/refresh-token")
    public ApiResult<JwtResponse> refreshToken(@RequestParam String refreshToken) {
        return userService.refreshAccessToken(refreshToken);
    }
}
