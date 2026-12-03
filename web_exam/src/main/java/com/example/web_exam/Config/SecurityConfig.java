package com.example.web_exam.config;

import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.*;
import com.example.web_exam.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import com.example.web_exam.entity.Admin;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean UserDetailsService users(AdminRepository repo) {
        return username -> repo.findByUsername(username)
            .map(a -> User.withUsername(a.getUsername()).password(a.getPassword()).roles(a.getRole()).build())
            .orElseThrow(() -> new UsernameNotFoundException(username));
    }
    @Bean CommandLineRunner seedAdmin(AdminRepository repo, PasswordEncoder encoder,
            @Value("${ADMIN_PASSWORD}") String password) {
        return args -> {
            if (repo.findByUsername("admin").isEmpty()) {
                if (password.length()<12) throw new IllegalArgumentException("ADMIN_PASSWORD must be at least 12 characters");
                Admin a=new Admin(); a.setUsername("admin"); a.setPassword(encoder.encode(password)); repo.save(a);
            }
        };
    }
    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.ignoringRequestMatchers("/api/inquiries"))
            .authorizeHttpRequests(auth -> auth.requestMatchers("/api/admin/**", "/admin/**").hasRole("ADMIN").anyRequest().permitAll())
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }
}
