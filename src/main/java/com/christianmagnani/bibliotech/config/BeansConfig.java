package com.christianmagnani.bibliotech.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestClient;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

@Configuration
public class BeansConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(11);
    }

    @Bean
    public RestClient googleBooksClient(@Value("${google.books.url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }

    @Bean
    public RestClient openLibraryClient(@Value("${openlibrary.url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }


    @Bean
    public Cloudinary cloudinary(@Value("${cloudinary.name}") String cloudName,
                                 @Value("${cloudinary.key}") String apiKey,
                                 @Value("${cloudinary.secret}") String apiSecret) {
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true));          // URL https invece di http
    }
}
