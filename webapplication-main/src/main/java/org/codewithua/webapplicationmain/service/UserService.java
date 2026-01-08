package org.codewithua.webapplicationmain.service;


import org.codewithua.webapplicationmain.payload.*;

import java.util.List;

public interface UserService {
    ApiResult<JwtResponse> save(UserRequestDto userRequestDto);

    ApiResult<JwtResponse> login(UserLoginRequest userLoginRequest);

    ApiResult<UserResponse> getCurrentUser(String email);

    ApiResult<List<UserResponse>> getAll(Integer per_page, Integer page);

    ApiResult<JwtResponse> refreshAccessToken(String refreshToken);

    ApiResult<List<UserWithOrderResponse>> getAllWithOrders(Integer perPage, Integer page);
}
