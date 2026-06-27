package com.payroll.EmployeePayrollSystem.config;

import com.payroll.EmployeePayrollSystem.entity.User;
import com.payroll.EmployeePayrollSystem.repository.UserRepository;
import com.payroll.EmployeePayrollSystem.service.CustomUserDetailsService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/employees/addEmployee",
                                "/employees/saveEmployee",
                                "/employees/updateEmployee/**",
                                "/employees/deleteEmployee/**",
                                "/employees/export/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                "/employees/**"
                        ).hasAnyRole("ADMIN", "USER")

                        .requestMatchers(
                                "/login",
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()

                        .anyRequest().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/employees", true)
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )

                .exceptionHandling(exception -> exception
                        .accessDeniedPage("/access-denied")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    @Bean
    CommandLineRunner createUsers(
            UserRepository repository,
            PasswordEncoder encoder) {

        return args -> {

            if (repository.findByUsername("admin").isEmpty()) {
                repository.save(
                        new User(
                                "admin",
                                encoder.encode("admin123"),
                                "ADMIN"
                        )
                );
            }

            if (repository.findByUsername("user").isEmpty()) {
                repository.save(
                        new User(
                                "user",
                                encoder.encode("user123"),
                                "USER"
                        )
                );
            }
        };
    }
}