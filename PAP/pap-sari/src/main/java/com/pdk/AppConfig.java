package com.pdk;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;

@Configuration
// @EnableWebMvc - commented out to avoid web configuration conflicts in tests
// @ComponentScan("com")
public class AppConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean(name = "userDetailsService")
    public JdbcUserDetailsManager userDetailsService(DataSource dataSource) {
        try {
            JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);
            // Upewnij się, że tabele w bazie istnieją (users i authorities)
            return manager;
        } catch (Exception e) {
            // Return a manager that may not have tables initialized yet
            return new JdbcUserDetailsManager(dataSource);
        }
    }

    
}

