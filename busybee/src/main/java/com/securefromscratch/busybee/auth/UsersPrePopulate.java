package com.securefromscratch.busybee.auth;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

@Component
public class UsersPrePopulate {
    @Bean
    CommandLineRunner createUser(UsersStorage usersStorage, PasswordEncoder passwordEncoder) {
        return args -> {
            createUser("Omer","1234", "CREATOR", usersStorage, passwordEncoder);
            createUser("Or","1234", "ADMIN", usersStorage, passwordEncoder);
            createUser("Eyal", "1234", "TRIAL", usersStorage, passwordEncoder);
        };
    }

    private void createUser(String username, String plainPassword, String role, UsersStorage usersStorage, PasswordEncoder passwordEncoder) {
        String encodedPassword = passwordEncoder.encode(plainPassword);

        UserAccount newAccount = usersStorage.createUser(username, encodedPassword, role);


            System.out.print("User created: ");
            System.out.println(newAccount.getUsername());
            System.out.println("******** Password: ");
            System.out.println(plainPassword);
            System.out.println("Hashed Password: ");
            System.out.println(newAccount.getHashedPassword());
            System.out.println("Role: ");
            System.out.println(newAccount.getRole());
        };
    }
