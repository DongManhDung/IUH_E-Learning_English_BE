package com.fit.userservice.mapper;


import com.fit.userservice.dto.request.PermissionRequest;
import com.fit.userservice.dto.response.PermissionResponse;
import com.fit.userservice.entity.Permission;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel="Spring")
public interface PermissionMapper {

    Permission toPermission(PermissionRequest request);

    PermissionResponse toPermissionResponse(Permission permission);

    void updatePermission(PermissionRequest request, @MappingTarget Permission permission);
}
