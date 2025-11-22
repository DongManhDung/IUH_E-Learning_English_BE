package com.fit.userservice.service;


import com.fit.userservice.dto.request.PermissionRequest;
import com.fit.userservice.dto.response.PermissionResponse;
import com.fit.userservice.entity.Permission;
import com.fit.userservice.mapper.PermissionMapper;
import com.fit.userservice.repository.PermissionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PermissionService {
    PermissionRepository permissionRepository;
    PermissionMapper permissionMapper;


    public PermissionResponse create(PermissionRequest request){
        Permission permission=permissionMapper.toPermission(request);
        permission=permissionRepository.save(permission);
        return permissionMapper.toPermissionResponse(permission);
    }
    @PreAuthorize("hasRole('ADMIN')")
    public List<PermissionResponse> getAll() {
        var permissions = permissionRepository.findAll();
        return permissions.stream().map(permissionMapper::toPermissionResponse).toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String permission) {
        permissionRepository.deleteById(permission);
    }
    public PermissionResponse update(String permissionName, PermissionRequest request) {
        var permission = permissionRepository.findById(permissionName).orElseThrow(() -> new RuntimeException("Permission not found"));
        permissionMapper.updatePermission(request, permission);
        permissionRepository.save(permission);
        return permissionMapper.toPermissionResponse(permission);
    }
    public
    @PreAuthorize("hasRole('ADMIN')")
    PermissionResponse getPermissionByName(String permissionName){
         var per=permissionRepository.findById(permissionName).orElseThrow(() -> new RuntimeException("Permission not found"));
    return permissionMapper.toPermissionResponse(per);
    }
}
