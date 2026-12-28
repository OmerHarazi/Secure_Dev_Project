package com.securefromscratch.busybee.auth;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsernamePasswordDetailsService implements UserDetailsService {
    private final UsersStorage m_usersStorage;

    public UsernamePasswordDetailsService(UsersStorage usersStorage) {
        this.m_usersStorage = usersStorage;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount userAccount = m_usersStorage.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        // Map User entity to Spring Security's UserDetails
        return org.springframework.security.core.userdetails.User
                .withUsername(userAccount.getUsername())
                .password(userAccount.getHashedPassword())
                .roles(userAccount.getRole())
                .build();
    }

    public void createUser(String username, String password, String role) {
        m_usersStorage.createUser(username, password, role);
    }
}
