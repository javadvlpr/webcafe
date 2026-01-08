package org.codewithua.webapplicationmain.service.impl;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.common.DataNotFoundException;
import org.codewithua.webapplicationmain.common.RestException;
import org.codewithua.webapplicationmain.entity.User;
import org.codewithua.webapplicationmain.entity.enums.UserRole;
import org.codewithua.webapplicationmain.payload.*;
import org.codewithua.webapplicationmain.payload.projections.UserWithOrderProjections;
import org.codewithua.webapplicationmain.repository.UserRepository;
import org.codewithua.webapplicationmain.service.JwtService;
import org.codewithua.webapplicationmain.service.UserService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public ApiResult<JwtResponse> save(UserRequestDto userRequestDto) {
        User user = modelMapper.map(userRequestDto, User.class);

        Optional<User> userByEmail = userRepository.findUserByEmailAndRole(userRequestDto.getEmail(), UserRole.USER);
        if (userByEmail.isPresent())
            throw RestException.restThrow("User already exists!", HttpStatus.BAD_REQUEST);

        user.setIsActive(true);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(UserRole.USER);
        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);

        // Generate tokens for the new user
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return ApiResult.successResponse(JwtResponse.from(accessToken, refreshToken, UserResponse.from(user)));
    }

    @Override
    public ApiResult<JwtResponse> login(UserLoginRequest userLoginRequest) {
        log.info("Log: {}", userLoginRequest);

        User user = userRepository.findUserByEmail(userLoginRequest.getEmail()).orElseThrow(
                () -> RestException.restThrow("username or password incorrect", HttpStatus.CONFLICT));

        checkPassword(userLoginRequest.getPassword(), user.getPassword());

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return ApiResult.successResponse(JwtResponse.from(accessToken, refreshToken, UserResponse.from(user)));
    }

    @Override
    public ApiResult<UserResponse> getCurrentUser(String email) {
        User user = userRepository.findUserByEmail(email)
                .orElseThrow(() -> RestException.restThrow("User not found!", HttpStatus.NOT_FOUND));

        return ApiResult.successResponse(UserResponse.from(user));
    }

    @Override
    public ApiResult<List<UserResponse>> getAll(Integer per_page, Integer page) {
        int offset = (page - 1) * per_page;
        List<User> users = userRepository.findAllOrderByCreatedAtDesc(offset, per_page);

        return ApiResult.successResponse(users.stream().map(UserResponse::from).toList());
    }

    @Override
    public ApiResult<List<UserWithOrderResponse>> getAllWithOrders(Integer per_page, Integer page) {
        int offset = (page - 1) * per_page;
        List<UserWithOrderProjections> users = userRepository.findAllOrderByCreatedAtDescWithOrders(offset, per_page);

        return ApiResult.successResponse(users.stream().map(UserWithOrderResponse::from).toList());
    }

    @Override
    public ApiResult<JwtResponse> refreshAccessToken(String refreshToken) {
        Jws<Claims> claimsJws = jwtService.extractRefreshToken(refreshToken);
        String email = claimsJws.getBody().getSubject();

        User user = userRepository.findUserByEmail(email)
                .orElseThrow(() -> new DataNotFoundException("User not found"));

        return ApiResult.successResponse(JwtResponse.from(jwtService.generateAccessToken(user), refreshToken, UserResponse.from(user)));
    }

    private void checkPassword(String dtoPassword, String daoPassword) {
        if (!passwordEncoder.matches(dtoPassword, daoPassword))
            throw new DataNotFoundException("username or password incorrect");

    }

}
