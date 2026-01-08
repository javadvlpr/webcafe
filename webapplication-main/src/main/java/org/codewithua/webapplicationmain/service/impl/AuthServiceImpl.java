package org.codewithua.webapplicationmain.service.impl;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.common.DataNotFoundException;
import org.codewithua.webapplicationmain.repository.UserRepository;
import org.codewithua.webapplicationmain.service.AuthService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByEmail(String email) throws UsernameNotFoundException {
        return userRepository.findUserByEmail(email)
                .orElseThrow(() -> new DataNotFoundException("user not found"));
    }
}
