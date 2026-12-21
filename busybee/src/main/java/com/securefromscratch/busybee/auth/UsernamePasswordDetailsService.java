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
        // TODO: Fetch user from storage, map details to Spring Security's user

        // Map User entity to Spring Security's UserDetails
        return org.springframework.security.core.userdetails.User
                .withUsername(username)
                .password(m_usersStorage.findByUsername(username).get().getHashedPassword())
                .roles("USER")
                .build();
    }

    public void createUser(String username, String password) {
        m_usersStorage.createUser(username, password);
    }
}
