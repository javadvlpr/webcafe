package org.codewithua.webapplicationmain.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public interface AuthService {
    UserDetails loadUserByEmail(String username) throws UsernameNotFoundException;
}
