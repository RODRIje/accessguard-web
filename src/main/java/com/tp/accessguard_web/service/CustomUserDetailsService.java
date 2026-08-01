package com.tp.accessguard_web.service;

import com.tp.accessguard_web.model.SecurityUser;
import com.tp.accessguard_web.repository.SecurityUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final SecurityUserRepository securityUserRepository;

    public CustomUserDetailsService(SecurityUserRepository securityUserRepository) {
        this.securityUserRepository = securityUserRepository;
    }


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        SecurityUser securityUser = securityUserRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Usuario no encontrado: " + username
                        )

                );

        return User.builder()
                .username(securityUser.getUsername())
                .password(securityUser.getPassword())
                .authorities(
                        securityUser.getRoles().stream()
                                .map(role -> new SimpleGrantedAuthority(
                                        role.getName().name()
                                ))
                                .collect(Collectors.toSet())
                )
                .disabled(!securityUser.isEnabled())
                .build();
    }
}
