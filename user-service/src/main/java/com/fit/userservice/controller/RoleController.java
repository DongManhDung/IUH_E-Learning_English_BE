package com.fit.userservice.controller;


import com.fit.userservice.dto.request.ApiResponse;
import com.fit.userservice.dto.request.RoleRequest;
import com.fit.userservice.dto.request.RoleUpdateRequest;
import com.fit.userservice.dto.response.RoleResponse;
import com.fit.userservice.service.RoleService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user-service/api/roles")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class RoleController {
    RoleService roleService;
    @PostMapping
    ApiResponse<RoleResponse> createRole(@RequestBody RoleRequest roleRequest) {
        return ApiResponse.<RoleResponse>builder()
                .result(roleService.create(roleRequest))
                .build();
    }
    @GetMapping
    ApiResponse<List<RoleResponse>> getAll() {
        return ApiResponse.<List<RoleResponse>>builder()
                .result(roleService.getAll())
                .build();
    }

    @DeleteMapping("/{role}")
    ApiResponse<Void> delete(@PathVariable String role) {
        roleService.delete(role);
        return ApiResponse.<Void>builder().build();
    }
    @PutMapping("/{roleName}")
    ApiResponse<RoleResponse> update(@PathVariable String roleName, @RequestBody RoleUpdateRequest request) {
        return ApiResponse.<RoleResponse>builder()
                .result(roleService.update(roleName, request))
                .build();
    }
    @GetMapping("/{roleName}")
    ApiResponse<RoleResponse> getById(@PathVariable String roleName) {
        return ApiResponse.<RoleResponse>builder()
                .result(roleService.getById(roleName))
                .build();
    }
}
