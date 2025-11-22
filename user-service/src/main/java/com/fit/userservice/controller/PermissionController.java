package com.fit.userservice.controller;

import com.fit.userservice.dto.request.ApiResponse;
import com.fit.userservice.dto.request.PermissionRequest;
import com.fit.userservice.dto.response.PermissionResponse;
import com.fit.userservice.service.PermissionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user-service/api/permissions")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class PermissionController {
    PermissionService permissionService;

    @PostMapping
    ApiResponse<PermissionResponse> create(@RequestBody PermissionRequest request) {
        return ApiResponse.<PermissionResponse>builder()
                .result(permissionService.create(request))
                .build();
    }

    @GetMapping
    ApiResponse<List<PermissionResponse>> getAll() {
        return ApiResponse.<List<PermissionResponse>>builder()
                .result(permissionService.getAll())
                .build();
    }

    @DeleteMapping("/{permission}")
    ApiResponse<Void> delete(@PathVariable String permission) {
        permissionService.delete(permission);
        return ApiResponse.<Void>builder().build();
    }
    @PutMapping("/{permissionName}")
    ApiResponse<PermissionResponse> update(@PathVariable String permissionName, @RequestBody PermissionRequest request) {
        return ApiResponse.<PermissionResponse>builder()
                .result(permissionService.update(permissionName, request))
                .build();
    }
    @GetMapping("/{permissionName}")
    ApiResponse<PermissionResponse> getByName(@PathVariable String permissionName) {
        return ApiResponse.<PermissionResponse>builder()
                .result(permissionService.getPermissionByName(permissionName))
                .build();
    }
}
