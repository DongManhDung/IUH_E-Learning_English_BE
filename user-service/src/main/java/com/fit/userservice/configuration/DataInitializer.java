package com.fit.userservice.configuration;

import com.fit.userservice.constant.PredefinedRole;
import com.fit.userservice.entity.Role;
import com.fit.userservice.entity.User;
import com.fit.userservice.entity.Permission;
import com.fit.userservice.repository.RoleRepository;
import com.fit.userservice.repository.UserReponsitory;
import com.fit.userservice.repository.PermissionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    RoleRepository roleRepository;
    UserReponsitory userRepository;
    PermissionRepository permissionRepository;
    PasswordEncoder passwordEncoder;

    @NonFinal
    static final String ADMIN_USER_NAME = "admin";

    @NonFinal
    static final String ADMIN_PASSWORD = "Admin12345@";

    @NonFinal
    static final String ADMIN_EMAIL = "admin@learningeng.vn";

    @NonFinal
    static final String TEACHER_USER_NAME = "teacher";

    @NonFinal
    static final String TEACHER_PASSWORD = "teacher12@";

    @NonFinal
    static final String TEACHER_EMAIL = "teacher@learningeng.vn";

    @Override
    public void run(String... args) throws Exception {
        log.info("Starting data initialization...");
        initializePermissions();
        initializeRoles();
        initializeAdminUser();
        initializeTeacherUser();
        log.info("Data initialization completed!");
    }
    
    private void initializePermissions() {
        log.info("Initializing permissions...");
        
        String[][] permissionsData = {
            {"READ_USER", "Permission to read user data"},
            {"WRITE_USER", "Permission to write user data"},
            {"DELETE_USER", "Permission to delete user data"},
            {"MANAGE_COURSES", "Permission to manage courses"},
            {"VIEW_PROGRESS", "Permission to view progress"},
            {"GRADE_ASSIGNMENTS", "Permission to grade assignments"},
            {"ADMIN_PRIVILEGES", "Permission for admin-level operations"},
            {"CREATE_POST", "Permission to create posts"},
            {"EDIT_POST", "Permission to edit posts"},
            {"DELETE_POST", "Permission to delete posts"}
        };
        
        for (String[] permData : permissionsData) {
            String permName = permData[0];
            String description = permData[1];
            
            if (!permissionRepository.existsById(permName)) {
                Permission permission = Permission.builder()
                    .name(permName)
                    .description(description)
                    .build();
                permissionRepository.save(permission);
                log.info("Created permission: {}", permName);
            } else {
                log.debug("Permission already exists: {}", permName);
            }
        }
    }
    
    private void initializeRoles() {
        log.info("Initializing roles...");
        
        // Create LEARNER role
        if (!roleRepository.existsById(PredefinedRole.LEARNER_ROLE)) {
            Set<Permission> learnerPermissions = new HashSet<>();
            addPermissionIfExists(learnerPermissions, "VIEW_PROGRESS");
            addPermissionIfExists(learnerPermissions, "CREATE_POST");
            
            Role learner = Role.builder()
                .name(PredefinedRole.LEARNER_ROLE)
                .description("Role for learners with limited permissions")
                .permissions(learnerPermissions)
                .build();
            roleRepository.save(learner);
            log.info("Created role: LEARNER with {} permissions", learnerPermissions.size());
        }
        
        // Create TEACHER role
        if (!roleRepository.existsById(PredefinedRole.TEACHER_ROLE)) {
            Set<Permission> teacherPermissions = new HashSet<>();
            addPermissionIfExists(teacherPermissions, "MANAGE_COURSES");
            addPermissionIfExists(teacherPermissions, "VIEW_PROGRESS");
            addPermissionIfExists(teacherPermissions, "GRADE_ASSIGNMENTS");
            addPermissionIfExists(teacherPermissions, "READ_USER");
            addPermissionIfExists(teacherPermissions, "CREATE_POST");
            addPermissionIfExists(teacherPermissions, "EDIT_POST");
            
            Role teacher = Role.builder()
                .name(PredefinedRole.TEACHER_ROLE)
                .description("Role for teachers with course management permissions")
                .permissions(teacherPermissions)
                .build();
            roleRepository.save(teacher);
            log.info("Created role: TEACHER with {} permissions", teacherPermissions.size());
        }
        
        // Create ADMIN role
        if (!roleRepository.existsById(PredefinedRole.ADMIN_ROLE)) {
            Set<Permission> adminPermissions = new HashSet<>();
            // Add all permissions for admin
            String[] allPermissions = {
                "READ_USER", "WRITE_USER", "DELETE_USER",
                "MANAGE_COURSES", "VIEW_PROGRESS", "GRADE_ASSIGNMENTS",
                "ADMIN_PRIVILEGES", "CREATE_POST", "EDIT_POST", "DELETE_POST"
            };
            
            for (String permName : allPermissions) {
                addPermissionIfExists(adminPermissions, permName);
            }
            
            Role admin = Role.builder()
                .name(PredefinedRole.ADMIN_ROLE)
                .description("Role for administrators with full permissions")
                .permissions(adminPermissions)
                .build();
            roleRepository.save(admin);
            log.info("Created role: ADMIN with {} permissions", adminPermissions.size());
        }
        
        log.info("Roles initialization completed");
    }
    
    private void addPermissionIfExists(Set<Permission> permissions, String permissionName) {
        permissionRepository.findById(permissionName)
            .ifPresent(permissions::add);
    }
    
    private void initializeAdminUser() {
        log.info("Initializing admin user...");
        
        if (userRepository.findByUsername(ADMIN_USER_NAME).isEmpty()) {
            log.info("Creating admin user...");
            
            // Lấy admin role đã tạo
            Role adminRole = roleRepository.findById(PredefinedRole.ADMIN_ROLE)
                .orElseThrow(() -> new RuntimeException("Admin role not found"));
            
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
    }
    
    private void initializeTeacherUser() {
        log.info("Initializing teacher user...");
        
        if (userRepository.findByUsername(TEACHER_USER_NAME).isEmpty()) {
            log.info("Creating teacher user...");
            
            // Lấy teacher role đã tạo
            Role teacherRole = roleRepository.findById(PredefinedRole.TEACHER_ROLE)
                .orElseThrow(() -> new RuntimeException("Teacher role not found"));
            
            // Tạo teacher user
            var roles = new HashSet<Role>();
            roles.add(teacherRole);

            User user = User.builder()
                    .username(TEACHER_USER_NAME)
                    .password(passwordEncoder.encode(TEACHER_PASSWORD))
                    .email(TEACHER_EMAIL)
                    .fullname("Default Teacher")
                    .dob(LocalDate.of(1990, 1, 1))
                    .roles(roles)
                    .build();

            userRepository.save(user);
            log.warn("teacher user has been created with default password: teacher, please change it");
        } else {
            log.info("Teacher user already exists, skipping initialization");
        }
    }
}