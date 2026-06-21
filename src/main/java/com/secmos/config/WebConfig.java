package com.secmos.config;

import com.secmos.util.InitialsGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Bean
    public InitialsGenerator initialsGenerator() {
        return new InitialsGenerator();
    }
}