package com.fit.userservice.configuration;

import com.fit.userservice.constant.PredefinedRole;
import com.fit.userservice.entity.Role;
import com.fit.userservice.entity.User;
import com.fit.userservice.repository.RoleRepository;
import com.fit.userservice.repository.UserReponsitory;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.HashSet;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ApplicationInitConfig {
    PasswordEncoder passwordEncoder;

    @NonFinal
    static final String ADMIN_USER_NAME = "admin";

    @NonFinal
    static final String ADMIN_PASSWORD = "admin";

    @NonFinal
    static final String ADMIN_EMAIL = "admin@learningeng.vn";




    @Bean
    @ConditionalOnProperty(prefix = "spring", value = "datasource.driverClassName", havingValue = "org.postgresql.Driver")
    ApplicationRunner applicationRunner(UserReponsitory userRepository, RoleRepository roleRepository) {
        log.info("Initializing application.....");
        return args -> {
            if (userRepository.findByUsername(ADMIN_USER_NAME).isEmpty()) {
                log.info("Creating default roles...");
                
                // Tạo role LEARNER
                Role learnerRole = roleRepository.save(Role.builder()
                        .name(PredefinedRole.LEARNER_ROLE)
                        .description("Learner role")
                        .build());
                
                // Tạo role ADMIN
                Role adminRole = roleRepository.save(Role.builder()
                        .name(PredefinedRole.ADMIN_ROLE)
                        .description("Admin role")
                        .build());
               
                // Tạo role TEACHER
                Role teacherRole = roleRepository.save(Role.builder()
                        .name(PredefinedRole.TEACHER_ROLE)
                        .description("Teacher role")
                        .build());
                
                        
                // Tạo admin user
                var roles = new HashSet<Role>();
                roles.add(adminRole);

                User user = User.builder()
                        .username(ADMIN_USER_NAME)
                        .password(passwordEncoder.encode(ADMIN_PASSWORD))
                        .email(ADMIN_EMAIL)
                        .fullname("Administrator")
                        .dob(LocalDate.of(2000, 1, 1))
                        .roles(roles)
                        .build();

                userRepository.save(user);
                log.warn("admin user has been created with default password: admin, please change it");
            } else {
                log.info("Admin user already exists, skipping initialization");
            }
            log.info("Application initialization completed .....");
        };
    }
}
