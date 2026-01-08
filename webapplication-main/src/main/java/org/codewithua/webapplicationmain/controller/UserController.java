package org.codewithua.webapplicationmain.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.payload.ApiResult;
import org.codewithua.webapplicationmain.payload.UserResponse;
import org.codewithua.webapplicationmain.payload.UserWithOrderResponse;
import org.codewithua.webapplicationmain.service.UserService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User")
public class UserController {
    private final UserService userService;

    @Operation(description = "Get all users")
    @GetMapping("/get-all")
    public ApiResult<List<UserResponse>> getAll(@RequestParam Integer per_page, @RequestParam Integer page) {
        return userService.getAll(per_page, page);
    }

    @Operation(description = "Get all users with orders")
    @GetMapping("/get-all-with-orders")
    public ApiResult<List<UserWithOrderResponse>> getAllWithOrders(@RequestParam Integer per_page, @RequestParam Integer page) {
        return userService.getAllWithOrders(per_page, page);
    }


}
