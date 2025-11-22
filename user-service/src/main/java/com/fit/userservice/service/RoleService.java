package com.fit.userservice.service;


import com.fit.userservice.dto.request.RoleRequest;
import com.fit.userservice.dto.request.RoleUpdateRequest;
import com.fit.userservice.dto.response.RoleResponse;
import com.fit.userservice.mapper.RoleMapper;
import com.fit.userservice.repository.PermissionRepository;
import com.fit.userservice.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleService {

    RoleRepository roleRepository;
    PermissionRepository permissionRepository;
    RoleMapper roleMapper;

    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponse create(RoleRequest request){
        var role= roleMapper.toRole(request);
        var permission=permissionRepository.findAllById(request.getPermissions());
        role.setPermissions(new HashSet<>(permission));
        role =roleRepository.save(role);
        return roleMapper.toRoleResponse(role);
     }
    @PreAuthorize("hasRole('ADMIN')")
    public List<RoleResponse> getAll() {
             return roleRepository.findAll().stream().map(roleMapper::toRoleResponse).toList();
         }
    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponse getById(String roleName){
                var role= roleRepository.findById(roleName).orElseThrow(() -> new RuntimeException("Role not found"));
                return roleMapper.toRoleResponse(role);
         }
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String role){
                roleRepository.deleteById(role);
         }
    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponse update(String roleName, RoleUpdateRequest request) {
        var role = roleRepository.findById(roleName).orElseThrow(() -> new RuntimeException("Role not found"));
       

        roleMapper.updateRole(request, role);
              
        var permissions = permissionRepository.findAllById(request.getPermissions());
        role.setPermissions(new HashSet<>(permissions));
        roleRepository.save(role);
        return roleMapper.toRoleResponse(role);

}}
