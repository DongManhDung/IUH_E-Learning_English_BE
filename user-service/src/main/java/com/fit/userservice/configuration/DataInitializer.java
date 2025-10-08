package com.fit.userservice.configuration;

import com.fit.userservice.entity.Role;
import com.fit.userservice.entity.Permission;
import com.fit.userservice.repository.RoleRepository;
import com.fit.userservice.repository.PermissionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    
    @Override
    public void run(String... args) throws Exception {
        log.info("Starting data initialization...");
        initializePermissions();
        initializeRoles();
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
        if (!roleRepository.existsById("LEARNER")) {
            Set<Permission> learnerPermissions = new HashSet<>();
            addPermissionIfExists(learnerPermissions, "VIEW_PROGRESS");
            addPermissionIfExists(learnerPermissions, "CREATE_POST");
            
            Role learner = Role.builder()
                .name("LEARNER")
                .description("Role for learners with limited permissions")
                .permissions(learnerPermissions)
                .build();
            roleRepository.save(learner);
            log.info("Created role: LEARNER with {} permissions", learnerPermissions.size());
        }
        
        // Create TEACHER role
        if (!roleRepository.existsById("TEACHER")) {
            Set<Permission> teacherPermissions = new HashSet<>();
            addPermissionIfExists(teacherPermissions, "MANAGE_COURSES");
            addPermissionIfExists(teacherPermissions, "VIEW_PROGRESS");
            addPermissionIfExists(teacherPermissions, "GRADE_ASSIGNMENTS");
            addPermissionIfExists(teacherPermissions, "READ_USER");
            addPermissionIfExists(teacherPermissions, "CREATE_POST");
            addPermissionIfExists(teacherPermissions, "EDIT_POST");
            
            Role teacher = Role.builder()
                .name("TEACHER")
                .description("Role for teachers with course management permissions")
                .permissions(teacherPermissions)
                .build();
            roleRepository.save(teacher);
            log.info("Created role: TEACHER with {} permissions", teacherPermissions.size());
        }
        
        // Create ADMIN role
        if (!roleRepository.existsById("ADMIN")) {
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
                .name("ADMIN")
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
}