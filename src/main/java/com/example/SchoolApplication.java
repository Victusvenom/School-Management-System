package com.example;

import com.example.entity.Role;
import com.example.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
//@EnableJpaRepositories(basePackages = "com.example.repository.jpa") // JPA repos
//@EnableRedisRepositories(basePackages = "com.example.repository.redis") // Redis repos
@EnableScheduling
public class SchoolApplication {
    public static void main(String[] args) {
        SpringApplication.run(SchoolApplication.class, args);
    }
    @Bean
    public CommandLineRunner initRoles(RoleRepository roleRepository) {
        return args -> {
            if (roleRepository.findByName("ROLE_STUDENT").isEmpty()) {
                roleRepository.save(new Role("ROLE_STUDENT"));
            }
            if (roleRepository.findByName("ROLE_TEACHER").isEmpty()) {
                roleRepository.save(new Role("ROLE_TEACHER"));
            }
            if (roleRepository.findByName("ROLE_ADMIN").isEmpty()) {
                roleRepository.save(new Role("ROLE_ADMIN"));
            }
        };
    }
}